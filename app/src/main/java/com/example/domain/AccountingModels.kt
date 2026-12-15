package com.example.domain

import java.util.Locale
import kotlin.math.abs

enum class AccountingCategory(
    val displayLabel: String,
    val isInflow: Boolean,
    val prefixCode: String
) {
    INCOME("Income", true, "INC"),
    EXPENSE("Expense", false, "EXP"),
    TAX("Tax Reserve", false, "TAX"),
    ECHECK("eCheck", false, "CHK"),
    PAYROLL("Payroll", false, "PAY"),
    BACK_PAY("Back Pay", false, "BPY"),
    WITHHOLDING("Withholding", false, "WTH"),
    IRA_CONTRIBUTION("IRA Contribution", false, "IRA");

    companion object {
        fun fromName(raw: String): AccountingCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: EXPENSE
    }
}

data class AccountingEntry(
    val id: Long = 0L,
    val category: AccountingCategory,
    val title: String,
    val counterparty: String,
    val railOrNetwork: String,
    val referenceNumber: String,
    val grossAmountUsd: Double,
    val withholdingPct: Double,
    val withheldAmountUsd: Double,
    val netAmountUsd: Double,
    val balanceDeltaUsd: Double,
    val memo: String,
    val metadataTags: String,
    val status: String,
    val sha256ProofHash: String,
    val timestampMillis: Long
)

data class ComplianceRecord(
    val id: Long = 0L,
    val institutionOrNetwork: String,
    val targetKind: String, // "BANK" or "CRYPTO"
    val routingOrChainRef: String,
    val chexSystemsStatus: String,
    val chexScoreOrRef: String,
    val iraPlanType: String,
    val iraAuditStatus: String,
    val iraTaxYear: Int,
    val giinCode: String,
    val withholdingRatePct: Double,
    val backPayWithholdingPct: Double,
    val isCustom: Boolean,
    val notes: String,
    val updatedAtMillis: Long
)

data class ProfitabilitySummary(
    val totalIncomeUsd: Double = 0.0,
    val totalExpenseUsd: Double = 0.0,
    val totalPayrollAndBackPayUsd: Double = 0.0,
    val totalEChecksUsd: Double = 0.0,
    val totalTaxAndWithholdingUsd: Double = 0.0,
    val totalIraContributionsUsd: Double = 0.0,
    val netProfitabilityUsd: Double = 0.0,
    val mainOperatingBalanceDeltaUsd: Double = 0.0,
    val profitMarginPct: Double = 0.0,
    val entryCount: Int = 0
)

data class AssetsMetadataSummary(
    val assetClassesTracked: Int = 0,
    val mediaArtifactsCount: Int = 0,
    val verifiedSha256ArtifactsCount: Int = 0,
    val connectedEndpointsCount: Int = 0,
    val topMarketAssetSummary: String = "Syncing live feeds…",
    val averageMarket24hChangePct: Double = 0.0
)

data class AppwideBalanceSnapshot(
    val totalSyncedCryptoUsd: Double = 0.0,
    val walletParsedAmounts: Map<Long, Double> = emptyMap(),
    val walletUsdValuations: Map<Long, Double> = emptyMap(),
    val railNetRecordedUsd: Map<String, Double> = emptyMap(),
    val peakRecordedBalanceUsd: Double = 0.0,
    val currentNetOperatingUsd: Double = 0.0,
    val maxSingleTxCeilingDisplay: String = "$25,000.00",
    val maxAccountBalanceCeilingDisplay: String = "$10,000,000.00",
    val uncappedMaxEnabled: Boolean = false
)

object BalanceSweepCalculator {
    private val NUMERIC_PREFIX = Regex("^([0-9][0-9,]*\\.?[0-9]*)")

    fun parseWalletNumericAmount(lastKnownBalance: String): Double {
        val clean = lastKnownBalance.trim()
        val match = NUMERIC_PREFIX.find(clean) ?: return 0.0
        return match.groupValues[1].replace(",", "").toDoubleOrNull() ?: 0.0
    }

    fun compute(
        wallets: List<WalletAccount>,
        tickers: List<MarketAssetTicker>,
        accountingEntries: List<AccountingEntry>,
        ledgerEntries: List<PaymentLedgerEntry>,
        fraudConfig: FraudProtectionConfig
    ): AppwideBalanceSnapshot {
        val priceBySymbol = tickers.associate { it.symbol.uppercase(Locale.US) to it.priceUsd }
        val walletAmounts = mutableMapOf<Long, Double>()
        val walletUsd = mutableMapOf<Long, Double>()
        var cryptoUsdSum = 0.0

        wallets.forEach { w ->
            val amt = parseWalletNumericAmount(w.lastKnownBalance)
            walletAmounts[w.id] = amt
            val sym = w.nativeSymbol.uppercase(Locale.US)
            val unitPrice = priceBySymbol[sym] ?: when (sym) {
                "USDC", "USDT", "USD" -> 1.0
                else -> 0.0
            }
            val usdVal = amt * unitPrice
            walletUsd[w.id] = usdVal
            cryptoUsdSum += usdVal
        }

        val railNet = mutableMapOf<String, Double>()
        ledgerEntries.forEach { entry ->
            if (entry.currency.equals("USD", ignoreCase = true)) {
                val amt = entry.amount.replace("$", "").replace(",", "").toDoubleOrNull() ?: 0.0
                val signed = if (entry.direction.equals("INBOX", ignoreCase = true)) amt else -amt
                railNet[entry.railOrNetwork] = (railNet[entry.railOrNetwork] ?: 0.0) + signed
            }
        }

        var running = 0.0
        var peak = 0.0
        accountingEntries.sortedBy { it.timestampMillis }.forEach { acc ->
            running += acc.balanceDeltaUsd
            if (running > peak) peak = running
        }
        val currentNet = accountingEntries.sumOf { it.balanceDeltaUsd }
        if (currentNet > peak) peak = currentNet

        val singleCapVal = fraudConfig.maxSingleTxUsd.replace(",", "").toDoubleOrNull() ?: 25000.0
        val acctCapVal = fraudConfig.maxAccountBalanceUsd.replace(",", "").toDoubleOrNull() ?: 10_000_000.0

        return AppwideBalanceSnapshot(
            totalSyncedCryptoUsd = cryptoUsdSum,
            walletParsedAmounts = walletAmounts,
            walletUsdValuations = walletUsd,
            railNetRecordedUsd = railNet,
            peakRecordedBalanceUsd = peak,
            currentNetOperatingUsd = currentNet,
            maxSingleTxCeilingDisplay = if (fraudConfig.uncappedMaxTransfers) {
                "UNCAPPED (MAX)"
            } else {
                AccountingCalculator.formatUsd(singleCapVal)
            },
            maxAccountBalanceCeilingDisplay = if (fraudConfig.uncappedMaxTransfers) {
                "UNCAPPED (MAX)"
            } else {
                AccountingCalculator.formatUsd(acctCapVal)
            },
            uncappedMaxEnabled = fraudConfig.uncappedMaxTransfers
        )
    }

    fun resolveMaxAmountInput(
        currency: String,
        snapshot: AppwideBalanceSnapshot,
        wallets: List<WalletAccount>,
        fraudConfig: FraudProtectionConfig
    ): String {
        val sym = currency.trim().uppercase(Locale.US)
        if (sym != "USD") {
            val matchingTotal = wallets
                .filter { it.nativeSymbol.equals(sym, ignoreCase = true) }
                .sumOf { snapshot.walletParsedAmounts[it.id] ?: 0.0 }
            return if (matchingTotal > 0.0) {
                String.format(Locale.US, "%.6f", matchingTotal).trimEnd('0').trimEnd('.')
            } else {
                "0.00"
            }
        }
        val availablePositive = snapshot.currentNetOperatingUsd
        val ceiling = if (fraudConfig.uncappedMaxTransfers) {
            fraudConfig.maxAccountBalanceUsd.replace(",", "").toDoubleOrNull() ?: 10_000_000.0
        } else {
            fraudConfig.maxSingleTxUsd.replace(",", "").toDoubleOrNull() ?: 25_000.0
        }
        val chosen = if (availablePositive > 0.0) availablePositive else ceiling
        return String.format(Locale.US, "%.2f", chosen)
    }
}

object GiinValidator {
    private val GIIN_REGEX = Regex("^[A-Z0-9]{6}\\.[A-Z0-9]{5}\\.[A-Z]{2}\\.[0-9]{3}$")

    fun normalize(raw: String): String = raw.trim().uppercase(Locale.US)

    fun isValid(raw: String): Boolean = GIIN_REGEX.matches(normalize(raw))
}

object AccountingCalculator {
    fun summarize(entries: List<AccountingEntry>): ProfitabilitySummary {
        if (entries.isEmpty()) return ProfitabilitySummary()
        var income = 0.0
        var expense = 0.0
        var payrollAndBackPay = 0.0
        var echecks = 0.0
        var taxAndWithholding = 0.0
        var ira = 0.0
        var netDelta = 0.0

        entries.forEach { e ->
            netDelta += e.balanceDeltaUsd
            when (e.category) {
                AccountingCategory.INCOME -> income += abs(e.grossAmountUsd)
                AccountingCategory.EXPENSE -> expense += abs(e.grossAmountUsd)
                AccountingCategory.PAYROLL, AccountingCategory.BACK_PAY -> {
                    payrollAndBackPay += abs(e.netAmountUsd)
                    taxAndWithholding += abs(e.withheldAmountUsd)
                }
                AccountingCategory.ECHECK -> {
                    echecks += abs(e.netAmountUsd)
                    taxAndWithholding += abs(e.withheldAmountUsd)
                }
                AccountingCategory.TAX, AccountingCategory.WITHHOLDING -> {
                    taxAndWithholding += abs(e.grossAmountUsd)
                }
                AccountingCategory.IRA_CONTRIBUTION -> {
                    ira += abs(e.grossAmountUsd)
                }
            }
        }

        val totalOutflows = expense + payrollAndBackPay + echecks + taxAndWithholding + ira
        val netProfit = income - totalOutflows
        val marginPct = if (income > 0.0) (netProfit / income) * 100.0 else 0.0

        return ProfitabilitySummary(
            totalIncomeUsd = income,
            totalExpenseUsd = expense,
            totalPayrollAndBackPayUsd = payrollAndBackPay,
            totalEChecksUsd = echecks,
            totalTaxAndWithholdingUsd = taxAndWithholding,
            totalIraContributionsUsd = ira,
            netProfitabilityUsd = netProfit,
            mainOperatingBalanceDeltaUsd = netDelta,
            profitMarginPct = marginPct,
            entryCount = entries.size
        )
    }

    fun formatUsd(amount: Double, showPlus: Boolean = false): String {
        val sign = when {
            amount < 0.0 -> "-"
            showPlus && amount > 0.0 -> "+"
            else -> ""
        }
        return "$sign$${String.format(Locale.US, "%,.2f", abs(amount))}"
    }
}

object ComplianceSeedCatalog {
    fun defaultRecords(nowMillis: Long): List<ComplianceRecord> = listOf(
        ComplianceRecord(
            institutionOrNetwork = "U.S. Bank Primary (••••7914)",
            targetKind = "BANK",
            routingOrChainRef = "123000220 · USBKU44IMT",
            chexSystemsStatus = "CLEAR",
            chexScoreOrRef = "CS-USB-7914-OK",
            iraPlanType = "Traditional / SEP IRA Custody",
            iraAuditStatus = "COMPLIANT",
            iraTaxYear = 2026,
            giinCode = "USBK44.00001.LE.840",
            withholdingRatePct = 22.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "Configured primary ACH & eCheck operating rail",
            updatedAtMillis = nowMillis
        ),
        ComplianceRecord(
            institutionOrNetwork = "U.S. Bank Treasury & Wire (••••7914)",
            targetKind = "BANK",
            routingOrChainRef = "091000220 · USBKU44IMT",
            chexSystemsStatus = "CLEAR",
            chexScoreOrRef = "CS-USB-FED-091",
            iraPlanType = "Treasury Sweep IRA",
            iraAuditStatus = "RECONCILED",
            iraTaxYear = 2026,
            giinCode = "USBK44.00002.BR.840",
            withholdingRatePct = 24.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "Payroll tax withholding & IRS Form 941/945 settlement",
            updatedAtMillis = nowMillis - 100L
        ),
        ComplianceRecord(
            institutionOrNetwork = "Zelle P2P (U.S. Bank ••••7914)",
            targetKind = "BANK",
            routingOrChainRef = "ZELLE-USBANK",
            chexSystemsStatus = "CLEAR",
            chexScoreOrRef = "EWS-ZELLE-ACTIVE",
            iraPlanType = "N/A (P2P Rail)",
            iraAuditStatus = "EXEMPT",
            iraTaxYear = 2026,
            giinCode = "EWSZLL.00010.SP.840",
            withholdingRatePct = 0.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "Early Warning Services / ChexSystems aligned P2P transfer",
            updatedAtMillis = nowMillis - 200L
        ),
        ComplianceRecord(
            institutionOrNetwork = "Federal Reserve / Treasury Direct",
            targetKind = "BANK",
            routingOrChainRef = "FEDWIRE-021000021",
            chexSystemsStatus = "CLEAR",
            chexScoreOrRef = "FED-TREAS-AUDITED",
            iraPlanType = "Treasury IRA Custody",
            iraAuditStatus = "COMPLIANT",
            iraTaxYear = 2026,
            giinCode = "USTREA.00001.LE.840",
            withholdingRatePct = 20.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "Federal reserve & Treasury Fiscal Data withholding standard",
            updatedAtMillis = nowMillis - 300L
        ),
        ComplianceRecord(
            institutionOrNetwork = "JPMorgan Chase & Navy Federal",
            targetKind = "BANK",
            routingOrChainRef = "021000021 / 256074974",
            chexSystemsStatus = "CLEAR",
            chexScoreOrRef = "CS-MAINSTREAM-2026",
            iraPlanType = "Roth IRA",
            iraAuditStatus = "COMPLIANT",
            iraTaxYear = 2026,
            giinCode = "JPMCH1.00001.LE.840",
            withholdingRatePct = 22.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "Mainstream commercial & federal credit union rail compliance",
            updatedAtMillis = nowMillis - 400L
        ),
        ComplianceRecord(
            institutionOrNetwork = "Bitcoin Mainnet (Genisis RPC)",
            targetKind = "CRYPTO",
            routingOrChainRef = "btc-mainnet · rpc.btc.genisis-hub.com",
            chexSystemsStatus = "EXEMPT_ONCHAIN",
            chexScoreOrRef = "KYT-MEMPOOL-CLEAR",
            iraPlanType = "Self-Directed Crypto IRA",
            iraAuditStatus = "COMPLIANT",
            iraTaxYear = 2026,
            giinCode = "GENHUB.00001.SF.840",
            withholdingRatePct = 24.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "IRS 1099-DA & Self-Directed Crypto IRA cost-basis audit ready",
            updatedAtMillis = nowMillis - 500L
        ),
        ComplianceRecord(
            institutionOrNetwork = "Ethereum / USDC / USDT / LINK",
            targetKind = "CRYPTO",
            routingOrChainRef = "evm-chain-1 · eth.llamarpc.com",
            chexSystemsStatus = "EXEMPT_ONCHAIN",
            chexScoreOrRef = "KYT-EVM-ERC20-OK",
            iraPlanType = "Self-Directed Crypto IRA",
            iraAuditStatus = "COMPLIANT",
            iraTaxYear = 2026,
            giinCode = "ETHUSD.00001.SF.840",
            withholdingRatePct = 24.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "ERC-20 & stablecoin treasury FATCA/IRA withholding rules",
            updatedAtMillis = nowMillis - 600L
        ),
        ComplianceRecord(
            institutionOrNetwork = "ISD Universal Chain & Polygon / Uniswap",
            targetKind = "CRYPTO",
            routingOrChainRef = "chain-7832 / chain-137",
            chexSystemsStatus = "EXEMPT_ONCHAIN",
            chexScoreOrRef = "QSL-AUDIT-VERIFIED",
            iraPlanType = "Self-Directed Crypto IRA",
            iraAuditStatus = "RECONCILED",
            iraTaxYear = 2026,
            giinCode = "ISD783.00007.ME.840",
            withholdingRatePct = 22.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "Genisis Hub & ISD 7832 protocol tax/withholding configuration",
            updatedAtMillis = nowMillis - 700L
        ),
        ComplianceRecord(
            institutionOrNetwork = "Coinbase & Kraken Exchanges",
            targetKind = "CRYPTO",
            routingOrChainRef = "COINBASE-V2 / KRAKEN-SPOT",
            chexSystemsStatus = "CLEAR",
            chexScoreOrRef = "EXCH-KYC-VERIFIED",
            iraPlanType = "Custodial Crypto IRA",
            iraAuditStatus = "COMPLIANT",
            iraTaxYear = 2026,
            giinCode = "COINEX.00001.LE.840",
            withholdingRatePct = 24.0,
            backPayWithholdingPct = 22.0,
            isCustom = false,
            notes = "Custodial CEX GIIN & backup withholding reporting",
            updatedAtMillis = nowMillis - 800L
        )
    )
}
