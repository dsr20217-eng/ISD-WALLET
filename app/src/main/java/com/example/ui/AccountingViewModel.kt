package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountingEntryEntity
import com.example.data.AppDatabase
import com.example.data.ComplianceRecordEntity
import com.example.data.DraftMemoryStore
import com.example.data.PaymentLedgerEntity
import com.example.domain.AccountingCalculator
import com.example.domain.AccountingCategory
import com.example.domain.AccountingEntry
import com.example.domain.AppwideBalanceSnapshot
import com.example.domain.AssetsMetadataSummary
import com.example.domain.BalanceSweepCalculator
import com.example.domain.ComplianceRecord
import com.example.domain.ComplianceSeedCatalog
import com.example.domain.FraudProtectionConfig
import com.example.domain.GiinValidator
import com.example.domain.MarketAssetTicker
import com.example.domain.PaymentLedgerEntry
import com.example.domain.ProfitabilitySummary
import com.example.domain.ProofOfReceiptHasher
import com.example.domain.WalletAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class AccountingEntryFormState(
    val isOpen: Boolean = false,
    val category: AccountingCategory = AccountingCategory.INCOME,
    val title: String = "",
    val counterparty: String = "",
    val railOrNetwork: String = "U.S. Bank ••••7914 (123000220)",
    val grossAmountText: String = "500.00",
    val withholdingPctText: String = "0.0",
    val memo: String = "",
    val metadataTags: String = "QuickBooks-Diamond, Production",
    val errorText: String? = null
)

data class ECheckFormState(
    val isOpen: Boolean = false,
    val checkNumber: String = "CHK-1042",
    val payee: String = "",
    val amountText: String = "250.00",
    val bankOrCryptoRail: String = "U.S. Bank ••••7914 (123000220)",
    val withholdingPctText: String = "0.0",
    val memo: String = "Vendor Settlement eCheck",
    val errorText: String? = null
)

data class PayrollFormState(
    val isOpen: Boolean = false,
    val recipient: String = "",
    val grossPayText: String = "2500.00",
    val taxWithholdingPctText: String = "22.0",
    val isBackPayAdjustment: Boolean = false,
    val backPayAmountText: String = "0.00",
    val iraDeductionPctText: String = "5.0",
    val railOrNetwork: String = "U.S. Bank Treasury (091000220)",
    val memo: String = "Bi-weekly Payroll Run",
    val errorText: String? = null
)

data class ComplianceFormState(
    val isOpen: Boolean = false,
    val editingId: Long = 0L,
    val institutionOrNetwork: String = "",
    val targetKind: String = "BANK",
    val routingOrChainRef: String = "",
    val chexSystemsStatus: String = "CLEAR",
    val chexScoreOrRef: String = "CS-VERIFIED-2026",
    val iraPlanType: String = "Traditional / SEP IRA Custody",
    val iraAuditStatus: String = "COMPLIANT",
    val iraTaxYearText: String = "2026",
    val giinCode: String = "USBK44.00001.LE.840",
    val withholdingRatePctText: String = "22.0",
    val backPayWithholdingPctText: String = "22.0",
    val notes: String = "",
    val errorText: String? = null
)

data class AccountingUiState(
    val isAdvancedMode: Boolean = false,
    val entries: List<AccountingEntry> = emptyList(),
    val selectedCategoryFilter: AccountingCategory? = null,
    val profitability: ProfitabilitySummary = ProfitabilitySummary(),
    val appwideBalances: AppwideBalanceSnapshot = AppwideBalanceSnapshot(),
    val complianceRecords: List<ComplianceRecord> = emptyList(),
    val complianceKindFilter: String = "ALL",
    val assetsMetadataSummary: AssetsMetadataSummary = AssetsMetadataSummary(),
    val entryForm: AccountingEntryFormState = AccountingEntryFormState(),
    val eCheckForm: ECheckFormState = ECheckFormState(),
    val payrollForm: PayrollFormState = PayrollFormState(),
    val complianceForm: ComplianceFormState = ComplianceFormState(),
    val statusMessage: String? = null
) {
    val filteredEntries: List<AccountingEntry>
        get() = if (selectedCategoryFilter == null) {
            entries
        } else {
            entries.filter { it.category == selectedCategoryFilter }
        }

    val filteredComplianceRecords: List<ComplianceRecord>
        get() = when (complianceKindFilter) {
            "BANK", "CRYPTO" -> complianceRecords.filter { it.targetKind == complianceKindFilter }
            else -> complianceRecords
        }
}

private data class LocalAccountingState(
    val selectedCategoryFilter: AccountingCategory? = null,
    val complianceKindFilter: String = "ALL",
    val assetsMetadataSummary: AssetsMetadataSummary = AssetsMetadataSummary(),
    val externalWallets: List<WalletAccount> = emptyList(),
    val externalTickers: List<MarketAssetTicker> = emptyList(),
    val externalLedger: List<PaymentLedgerEntry> = emptyList(),
    val externalFraudConfig: FraudProtectionConfig = FraudProtectionConfig(),
    val entryForm: AccountingEntryFormState = AccountingEntryFormState(),
    val eCheckForm: ECheckFormState = ECheckFormState(),
    val payrollForm: PayrollFormState = PayrollFormState(),
    val complianceForm: ComplianceFormState = ComplianceFormState(),
    val statusMessage: String? = null
)

class AccountingViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val accountingDao = db.accountingEntryDao()
    private val complianceDao = db.complianceRecordDao()
    private val ledgerDao = db.paymentLedgerDao()
    private val mediaDao = db.mediaAssetDao()
    private val serviceDao = db.usdServiceDao()
    private val draftStore = DraftMemoryStore(application)
    private val localState = MutableStateFlow(LocalAccountingState())

    val uiState: StateFlow<AccountingUiState>

    init {
        val baseFlow = combine(
            accountingDao.observeAll(),
            complianceDao.observeAll(),
            draftStore.snapshotFlow,
            localState
        ) { entryEntities, complianceEntities, snapshot, local ->
            val entries = entryEntities.map { it.toDomain() }
            val compliance = complianceEntities.map { it.toDomain() }
            AccountingUiState(
                isAdvancedMode = snapshot.workspaceAdvancedMode,
                entries = entries,
                selectedCategoryFilter = local.selectedCategoryFilter,
                profitability = AccountingCalculator.summarize(entries),
                appwideBalances = BalanceSweepCalculator.compute(
                    wallets = local.externalWallets,
                    tickers = local.externalTickers,
                    accountingEntries = entries,
                    ledgerEntries = local.externalLedger,
                    fraudConfig = local.externalFraudConfig
                ),
                complianceRecords = compliance,
                complianceKindFilter = local.complianceKindFilter,
                assetsMetadataSummary = local.assetsMetadataSummary,
                entryForm = local.entryForm,
                eCheckForm = local.eCheckForm,
                payrollForm = local.payrollForm,
                complianceForm = local.complianceForm,
                statusMessage = local.statusMessage
            )
        }

        uiState = combine(
            baseFlow,
            mediaDao.observeAll(),
            serviceDao.observeAll()
        ) { state, mediaRows, serviceRows ->
            val mediaItems = mediaRows.map { it.toDomain() }
            val currentSummary = state.assetsMetadataSummary
            state.copy(
                assetsMetadataSummary = currentSummary.copy(
                    mediaArtifactsCount = mediaItems.size,
                    verifiedSha256ArtifactsCount = mediaItems.count { it.sha256Digest.isNotBlank() },
                    connectedEndpointsCount = serviceRows.size
                )
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AccountingUiState()
        )

        viewModelScope.launch {
            if (complianceDao.count() == 0) {
                val now = System.currentTimeMillis()
                complianceDao.insertAll(
                    ComplianceSeedCatalog.defaultRecords(now).map { rec ->
                        ComplianceRecordEntity(
                            institutionOrNetwork = rec.institutionOrNetwork,
                            targetKind = rec.targetKind,
                            routingOrChainRef = rec.routingOrChainRef,
                            chexSystemsStatus = rec.chexSystemsStatus,
                            chexScoreOrRef = rec.chexScoreOrRef,
                            iraPlanType = rec.iraPlanType,
                            iraAuditStatus = rec.iraAuditStatus,
                            iraTaxYear = rec.iraTaxYear,
                            giinCode = rec.giinCode,
                            withholdingRatePct = rec.withholdingRatePct,
                            backPayWithholdingPct = rec.backPayWithholdingPct,
                            isCustom = rec.isCustom,
                            notes = rec.notes,
                            updatedAtMillis = rec.updatedAtMillis
                        )
                    }
                )
            }
        }
    }

    fun updateAppwideInputs(
        tickers: List<MarketAssetTicker>,
        wallets: List<WalletAccount>,
        ledgerEntries: List<PaymentLedgerEntry>,
        fraudConfig: FraudProtectionConfig
    ) {
        val avgChange = if (tickers.isNotEmpty()) {
            tickers.map { it.change24hPct }.average()
        } else {
            0.0
        }
        val topTicker = tickers.firstOrNull()
        val topSummary = if (topTicker != null) {
            "${topTicker.symbol}: $${String.format("%,.2f", topTicker.priceUsd)} (${String.format("%+.2f", topTicker.change24hPct)}%)"
        } else {
            "Tap Live Markets to sync prices"
        }
        localState.update {
            it.copy(
                externalWallets = wallets,
                externalTickers = tickers,
                externalLedger = ledgerEntries,
                externalFraudConfig = fraudConfig,
                assetsMetadataSummary = it.assetsMetadataSummary.copy(
                    assetClassesTracked = wallets.size + tickers.size,
                    topMarketAssetSummary = topSummary,
                    averageMarket24hChangePct = avgChange
                )
            )
        }
    }

    fun setAdvancedMode(enabled: Boolean) {
        viewModelScope.launch {
            draftStore.saveWorkspaceAdvancedMode(enabled)
            localState.update {
                it.copy(
                    statusMessage = if (enabled) {
                        "Advanced Mode enabled · Configs, CI/CD & Compliance tools unlocked"
                    } else {
                        "Basic Mode · Clean Accounts & Actions workspace"
                    }
                )
            }
        }
    }

    fun selectCategoryFilter(category: AccountingCategory?) {
        localState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun selectComplianceKindFilter(kind: String) {
        localState.update { it.copy(complianceKindFilter = kind) }
    }

    fun openEntryForm(category: AccountingCategory = AccountingCategory.INCOME) {
        localState.update {
            it.copy(
                entryForm = AccountingEntryFormState(
                    isOpen = true,
                    category = category,
                    withholdingPctText = if (category == AccountingCategory.TAX || category == AccountingCategory.WITHHOLDING) "22.0" else "0.0"
                )
            )
        }
    }

    fun dismissEntryForm() {
        localState.update { it.copy(entryForm = it.entryForm.copy(isOpen = false, errorText = null)) }
    }

    fun updateEntryForm(transform: (AccountingEntryFormState) -> AccountingEntryFormState) {
        localState.update { it.copy(entryForm = transform(it.entryForm).copy(errorText = null)) }
    }

    fun submitAccountingEntry() {
        val form = localState.value.entryForm
        val gross = form.grossAmountText.trim().replace(",", "").toDoubleOrNull()
        val withholdPct = form.withholdingPctText.trim().toDoubleOrNull() ?: 0.0
        if (form.title.isBlank() || form.counterparty.isBlank()) {
            localState.update { it.copy(entryForm = form.copy(errorText = "Enter title and payee/source")) }
            return
        }
        if (gross == null || gross <= 0.0) {
            localState.update { it.copy(entryForm = form.copy(errorText = "Enter a valid positive USD amount")) }
            return
        }
        val clampedPct = withholdPct.coerceIn(0.0, 99.0)
        val withheld = gross * (clampedPct / 100.0)
        val net = gross - withheld
        val delta = if (form.category.isInflow) gross else -gross
        val now = System.currentTimeMillis()
        val ref = "${form.category.prefixCode}-${(now % 100000).toString().padStart(5, '0')}"
        val proof = ProofOfReceiptHasher.sha256Hex("$ref|${form.title}|$gross|$now")

        viewModelScope.launch {
            accountingDao.insert(
                AccountingEntryEntity(
                    category = form.category.name,
                    title = form.title.trim(),
                    counterparty = form.counterparty.trim(),
                    railOrNetwork = form.railOrNetwork.trim(),
                    referenceNumber = ref,
                    grossAmountUsd = gross,
                    withholdingPct = clampedPct,
                    withheldAmountUsd = withheld,
                    netAmountUsd = net,
                    balanceDeltaUsd = delta,
                    memo = form.memo.trim().ifBlank { "${form.category.displayLabel} Entry" },
                    metadataTags = form.metadataTags.trim(),
                    status = "POSTED",
                    sha256ProofHash = proof,
                    timestampMillis = now
                )
            )
            recordSynchronizedLedgerRow(
                direction = if (form.category.isInflow) "INBOX" else "OUTBOX",
                railOrNetwork = form.railOrNetwork.trim(),
                counterparty = form.counterparty.trim(),
                amount = String.format("%.2f", abs(delta)),
                skuCode = "QB-${form.category.prefixCode}",
                serialNumber = ref,
                proofHash = proof,
                summary = "${form.title.trim()} (${form.category.displayLabel})",
                now = now
            )
            localState.update {
                it.copy(
                    entryForm = AccountingEntryFormState(isOpen = false),
                    statusMessage = "Posted ${form.category.displayLabel} $ref (${AccountingCalculator.formatUsd(delta, showPlus = true)})"
                )
            }
        }
    }

    fun openECheckForm() {
        val nextNo = "CHK-${1040 + (uiState.value.entries.count { it.category == AccountingCategory.ECHECK } + 1)}"
        localState.update {
            it.copy(eCheckForm = ECheckFormState(isOpen = true, checkNumber = nextNo))
        }
    }

    fun dismissECheckForm() {
        localState.update { it.copy(eCheckForm = it.eCheckForm.copy(isOpen = false, errorText = null)) }
    }

    fun updateECheckForm(transform: (ECheckFormState) -> ECheckFormState) {
        localState.update { it.copy(eCheckForm = transform(it.eCheckForm).copy(errorText = null)) }
    }

    fun submitECheck() {
        val form = localState.value.eCheckForm
        val gross = form.amountText.trim().replace(",", "").toDoubleOrNull()
        val withholdPct = form.withholdingPctText.trim().toDoubleOrNull() ?: 0.0
        if (form.payee.isBlank() || form.checkNumber.isBlank()) {
            localState.update { it.copy(eCheckForm = form.copy(errorText = "Enter check number and payee name")) }
            return
        }
        if (gross == null || gross <= 0.0) {
            localState.update { it.copy(eCheckForm = form.copy(errorText = "Enter a valid positive eCheck amount")) }
            return
        }
        val clampedPct = withholdPct.coerceIn(0.0, 99.0)
        val withheld = gross * (clampedPct / 100.0)
        val net = gross - withheld
        val now = System.currentTimeMillis()
        val ref = form.checkNumber.trim().uppercase()
        val proof = ProofOfReceiptHasher.sha256Hex("$ref|ECHECK|${form.payee}|$gross|$now")

        viewModelScope.launch {
            accountingDao.insert(
                AccountingEntryEntity(
                    category = AccountingCategory.ECHECK.name,
                    title = "eCheck to ${form.payee.trim()}",
                    counterparty = form.payee.trim(),
                    railOrNetwork = form.bankOrCryptoRail.trim(),
                    referenceNumber = ref,
                    grossAmountUsd = gross,
                    withholdingPct = clampedPct,
                    withheldAmountUsd = withheld,
                    netAmountUsd = net,
                    balanceDeltaUsd = -gross,
                    memo = form.memo.trim().ifBlank { "Electronic Check Disbursement" },
                    metadataTags = "eCheck, ACH-Draft, QuickBooks-Diamond",
                    status = "ISSUED",
                    sha256ProofHash = proof,
                    timestampMillis = now
                )
            )
            recordSynchronizedLedgerRow(
                direction = "OUTBOX",
                railOrNetwork = form.bankOrCryptoRail.trim(),
                counterparty = form.payee.trim(),
                amount = String.format("%.2f", gross),
                skuCode = "QB-ECHECK",
                serialNumber = ref,
                proofHash = proof,
                summary = "eCheck $ref · ${form.memo.trim()}",
                now = now
            )
            localState.update {
                it.copy(
                    eCheckForm = ECheckFormState(isOpen = false),
                    statusMessage = "Issued eCheck $ref for ${AccountingCalculator.formatUsd(gross)}"
                )
            }
        }
    }

    fun openPayrollForm(isBackPay: Boolean = false) {
        localState.update {
            it.copy(
                payrollForm = PayrollFormState(
                    isOpen = true,
                    isBackPayAdjustment = isBackPay,
                    memo = if (isBackPay) "Back Pay & Retro Withholding Settlement" else "Payroll Direct Settlement"
                )
            )
        }
    }

    fun dismissPayrollForm() {
        localState.update { it.copy(payrollForm = it.payrollForm.copy(isOpen = false, errorText = null)) }
    }

    fun updatePayrollForm(transform: (PayrollFormState) -> PayrollFormState) {
        localState.update { it.copy(payrollForm = transform(it.payrollForm).copy(errorText = null)) }
    }

    fun submitPayrollRun() {
        val form = localState.value.payrollForm
        val baseGross = form.grossPayText.trim().replace(",", "").toDoubleOrNull() ?: 0.0
        val backPay = if (form.isBackPayAdjustment) {
            form.backPayAmountText.trim().replace(",", "").toDoubleOrNull() ?: 0.0
        } else {
            0.0
        }
        val totalGross = baseGross + backPay
        if (form.recipient.isBlank()) {
            localState.update { it.copy(payrollForm = form.copy(errorText = "Enter employee or contractor name")) }
            return
        }
        if (totalGross <= 0.0) {
            localState.update { it.copy(payrollForm = form.copy(errorText = "Gross pay or back pay must exceed $0.00")) }
            return
        }

        val taxPct = (form.taxWithholdingPctText.trim().toDoubleOrNull() ?: 22.0).coerceIn(0.0, 95.0)
        val iraPct = (form.iraDeductionPctText.trim().toDoubleOrNull() ?: 0.0).coerceIn(0.0, 50.0)
        val taxWithheld = totalGross * (taxPct / 100.0)
        val iraAmount = totalGross * (iraPct / 100.0)
        val netDisbursed = (totalGross - taxWithheld - iraAmount).coerceAtLeast(0.0)
        val now = System.currentTimeMillis()
        val category = if (form.isBackPayAdjustment && backPay > 0.0) AccountingCategory.BACK_PAY else AccountingCategory.PAYROLL
        val ref = "${category.prefixCode}-${(now % 100000).toString().padStart(5, '0')}"
        val proof = ProofOfReceiptHasher.sha256Hex("$ref|${form.recipient}|$totalGross|$taxWithheld|$iraAmount|$now")

        viewModelScope.launch {
            accountingDao.insert(
                AccountingEntryEntity(
                    category = category.name,
                    title = "${category.displayLabel}: ${form.recipient.trim()}",
                    counterparty = form.recipient.trim(),
                    railOrNetwork = form.railOrNetwork.trim(),
                    referenceNumber = ref,
                    grossAmountUsd = totalGross,
                    withholdingPct = taxPct,
                    withheldAmountUsd = taxWithheld,
                    netAmountUsd = netDisbursed,
                    balanceDeltaUsd = -totalGross,
                    memo = "${form.memo.trim()} (Net ${AccountingCalculator.formatUsd(netDisbursed)}, Tax ${AccountingCalculator.formatUsd(taxWithheld)}, IRA ${AccountingCalculator.formatUsd(iraAmount)})",
                    metadataTags = "Payroll, Tax-Withholding-${taxPct}%, BackPay=${form.isBackPayAdjustment}",
                    status = "DISBURSED",
                    sha256ProofHash = proof,
                    timestampMillis = now
                )
            )
            if (iraAmount > 0.0) {
                val iraRef = "IRA-${(now % 100000).toString().padStart(5, '0')}"
                accountingDao.insert(
                    AccountingEntryEntity(
                        category = AccountingCategory.IRA_CONTRIBUTION.name,
                        title = "IRA Deferral (${form.recipient.trim()})",
                        counterparty = "IRA Custodian",
                        railOrNetwork = form.railOrNetwork.trim(),
                        referenceNumber = iraRef,
                        grossAmountUsd = iraAmount,
                        withholdingPct = 0.0,
                        withheldAmountUsd = 0.0,
                        netAmountUsd = iraAmount,
                        balanceDeltaUsd = 0.0, // already deducted from gross payroll disbursement above
                        memo = "Automated ${iraPct}% IRA contribution from $ref",
                        metadataTags = "IRA-Audit, Tax-Deferred",
                        status = "AUDITED",
                        sha256ProofHash = ProofOfReceiptHasher.sha256Hex("$iraRef|$iraAmount|$now"),
                        timestampMillis = now + 1L
                    )
                )
            }
            recordSynchronizedLedgerRow(
                direction = "OUTBOX",
                railOrNetwork = form.railOrNetwork.trim(),
                counterparty = form.recipient.trim(),
                amount = String.format("%.2f", netDisbursed),
                skuCode = "QB-${category.prefixCode}",
                serialNumber = ref,
                proofHash = proof,
                summary = "Payroll Net ${AccountingCalculator.formatUsd(netDisbursed)} · Withheld ${AccountingCalculator.formatUsd(taxWithheld)}",
                now = now
            )
            localState.update {
                it.copy(
                    payrollForm = PayrollFormState(isOpen = false),
                    statusMessage = "Recorded ${category.displayLabel} $ref · Net ${AccountingCalculator.formatUsd(netDisbursed)}, Tax Withheld ${AccountingCalculator.formatUsd(taxWithheld)}"
                )
            }
        }
    }

    fun openComplianceForm(existing: ComplianceRecord? = null) {
        localState.update {
            it.copy(
                complianceForm = if (existing == null) {
                    ComplianceFormState(isOpen = true)
                } else {
                    ComplianceFormState(
                        isOpen = true,
                        editingId = existing.id,
                        institutionOrNetwork = existing.institutionOrNetwork,
                        targetKind = existing.targetKind,
                        routingOrChainRef = existing.routingOrChainRef,
                        chexSystemsStatus = existing.chexSystemsStatus,
                        chexScoreOrRef = existing.chexScoreOrRef,
                        iraPlanType = existing.iraPlanType,
                        iraAuditStatus = existing.iraAuditStatus,
                        iraTaxYearText = existing.iraTaxYear.toString(),
                        giinCode = existing.giinCode,
                        withholdingRatePctText = existing.withholdingRatePct.toString(),
                        backPayWithholdingPctText = existing.backPayWithholdingPct.toString(),
                        notes = existing.notes
                    )
                }
            )
        }
    }

    fun dismissComplianceForm() {
        localState.update { it.copy(complianceForm = it.complianceForm.copy(isOpen = false, errorText = null)) }
    }

    fun updateComplianceForm(transform: (ComplianceFormState) -> ComplianceFormState) {
        localState.update { it.copy(complianceForm = transform(it.complianceForm).copy(errorText = null)) }
    }

    fun saveComplianceRecord() {
        val form = localState.value.complianceForm
        val normalizedGiin = GiinValidator.normalize(form.giinCode)
        if (form.institutionOrNetwork.isBlank() || form.routingOrChainRef.isBlank()) {
            localState.update { it.copy(complianceForm = form.copy(errorText = "Enter Bank/Crypto network name and routing/chain ref")) }
            return
        }
        if (normalizedGiin.isNotBlank() && !GiinValidator.isValid(normalizedGiin)) {
            localState.update {
                it.copy(complianceForm = form.copy(errorText = "GIIN must match FATCA format XXXXXX.XXXXX.LE.840 (19 chars)"))
            }
            return
        }
        val withholdPct = (form.withholdingRatePctText.toDoubleOrNull() ?: 22.0).coerceIn(0.0, 99.0)
        val backPayPct = (form.backPayWithholdingPctText.toDoubleOrNull() ?: 22.0).coerceIn(0.0, 99.0)
        val taxYear = form.iraTaxYearText.toIntOrNull() ?: 2026
        val now = System.currentTimeMillis()

        viewModelScope.launch {
            complianceDao.insert(
                ComplianceRecordEntity(
                    id = form.editingId,
                    institutionOrNetwork = form.institutionOrNetwork.trim(),
                    targetKind = form.targetKind,
                    routingOrChainRef = form.routingOrChainRef.trim(),
                    chexSystemsStatus = form.chexSystemsStatus,
                    chexScoreOrRef = form.chexScoreOrRef.trim().ifBlank { "CS-CUSTOM-2026" },
                    iraPlanType = form.iraPlanType.trim(),
                    iraAuditStatus = form.iraAuditStatus,
                    iraTaxYear = taxYear,
                    giinCode = normalizedGiin.ifBlank { "CUSTM0.00001.LE.840" },
                    withholdingRatePct = withholdPct,
                    backPayWithholdingPct = backPayPct,
                    isCustom = true,
                    notes = form.notes.trim(),
                    updatedAtMillis = now
                )
            )
            localState.update {
                it.copy(
                    complianceForm = ComplianceFormState(isOpen = false),
                    statusMessage = "Saved Compliance/GIIN rule for ${form.institutionOrNetwork.trim()}"
                )
            }
        }
    }

    fun deleteAccountingEntry(id: Long) {
        viewModelScope.launch {
            accountingDao.deleteById(id)
            localState.update { it.copy(statusMessage = "Removed ledger register entry") }
        }
    }

    fun deleteComplianceRecord(id: Long) {
        viewModelScope.launch {
            complianceDao.deleteById(id)
            localState.update { it.copy(statusMessage = "Removed compliance record") }
        }
    }

    private suspend fun recordSynchronizedLedgerRow(
        direction: String,
        railOrNetwork: String,
        counterparty: String,
        amount: String,
        skuCode: String,
        serialNumber: String,
        proofHash: String,
        summary: String,
        now: Long
    ) {
        val txHash = "0x" + ProofOfReceiptHasher.sha256Hex("$serialNumber|$proofHash|$now")
        ledgerDao.insert(
            PaymentLedgerEntity(
                direction = direction,
                railOrNetwork = railOrNetwork,
                counterparty = counterparty,
                amount = amount,
                currency = "USD",
                skuCode = skuCode,
                serialNumber = serialNumber,
                txHash = txHash,
                receiptProofHash = proofHash,
                endpointUrl = "https://genisis-hub.com/ledger",
                status = "POSTED",
                responsePayload = summary,
                timestampMillis = now
            )
        )
    }

    fun showStatus(message: String) {
        localState.update { it.copy(statusMessage = message) }
    }

    fun consumeStatus() {
        localState.update { it.copy(statusMessage = null) }
    }
}
