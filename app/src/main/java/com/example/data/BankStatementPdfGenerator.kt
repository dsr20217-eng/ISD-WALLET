package com.example.data

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.domain.AccountingCalculator
import com.example.domain.AccountingEntry
import com.example.domain.AppwideBalanceSnapshot
import com.example.domain.BankRailAccount
import com.example.domain.ComplianceRecord
import com.example.domain.IdentityKycProfile
import com.example.domain.PaymentLedgerEntry
import com.example.domain.ProfitabilitySummary
import com.example.domain.ProofOfReceiptHasher
import com.example.domain.TwoFactorConfig
import com.example.domain.WalletAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StatementGenerationInput(
    val kyc: IdentityKycProfile,
    val twoFactor: TwoFactorConfig,
    val bankRails: List<BankRailAccount>,
    val wallets: List<WalletAccount>,
    val ledgerEntries: List<PaymentLedgerEntry>,
    val accountingEntries: List<AccountingEntry> = emptyList(),
    val profitability: ProfitabilitySummary = ProfitabilitySummary(),
    val complianceRecords: List<ComplianceRecord> = emptyList(),
    val appwideBalances: AppwideBalanceSnapshot = AppwideBalanceSnapshot()
)

object BankStatementPdfGenerator {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN_X = 40f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 80f

    suspend fun writeStatementToUri(
        context: Context,
        targetUri: Uri,
        input: StatementGenerationInput
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                renderPdf(out, input)
            } ?: error("Unable to open destination PDF URI")
            "Statement PDF exported successfully"
        }
    }

    suspend fun createShareableStatementUri(
        context: Context,
        input: StatementGenerationInput
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "statements").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val pdfFile = File(dir, "ISD_Banking_Statement_$stamp.pdf")
            FileOutputStream(pdfFile).use { out ->
                renderPdf(out, input)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
        }
    }

    private fun renderPdf(outputStream: OutputStream, input: StatementGenerationInput) {
        val doc = PdfDocument()
        val now = System.currentTimeMillis()
        val dateText = SimpleDateFormat("MMM dd, yyyy · HH:mm:ss z", Locale.US).format(Date(now))
        val statementId = "STMT-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date(now))}"

        val headerBgPaint = Paint().apply { color = Color.rgb(15, 23, 42) }
        val accentPaint = Paint().apply { color = Color.rgb(37, 99, 235) }
        val rulePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }
        val boxBgPaint = Paint().apply { color = Color.rgb(248, 250, 252) }

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            textSize = 9.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9f
            isAntiAlias = true
        }
        val monoPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 7.8f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }

        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas

        fun drawPageFooter() {
            canvas.drawLine(MARGIN_X, PAGE_HEIGHT - 42f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 42f, rulePaint)
            val digest = ProofOfReceiptHasher.sha256Hex("$statementId|${input.ledgerEntries.size}|$now").take(24)
            canvas.drawText(
                "ISD Extension Traditional Financial Statement · Digest $digest · Page $pageNumber",
                MARGIN_X,
                PAGE_HEIGHT - 26f,
                labelPaint
            )
        }

        fun ensureSpace(neededHeight: Float, currentY: Float): Float {
            if (currentY + neededHeight <= PAGE_HEIGHT - 56f) return currentY
            drawPageFooter()
            doc.finishPage(page)
            pageNumber++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 38f, headerBgPaint)
            canvas.drawText("ISD EXTENSION · STATEMENT CONTINUATION ($statementId)", MARGIN_X, 24f, subtitlePaint)
            return 60f
        }

        // Top Banking Statement Masthead
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 88f, headerBgPaint)
        canvas.drawRect(0f, 84f, PAGE_WIDTH.toFloat(), 88f, accentPaint)
        canvas.drawText("ISD EXTENSION & GENISIS HUB", MARGIN_X, 34f, titlePaint)
        canvas.drawText("OFFICIAL ACCOUNT, CRYPTO & BANKING RAIL STATEMENT", MARGIN_X, 52f, subtitlePaint)
        canvas.drawText("Statement ID: $statementId   ·   Generated: $dateText", MARGIN_X, 70f, subtitlePaint)

        var y = 112f

        // Account Holder & Security Attestation Box
        canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 72f, boxBgPaint)
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
        canvas.drawLine(MARGIN_X, y + 72f, PAGE_WIDTH - MARGIN_X, y + 72f, rulePaint)

        val holderName = input.kyc.fullName.ifBlank { "Unverified / Local Extension Holder" }
        val holderContact = listOf(input.kyc.email, input.kyc.phone, input.kyc.country)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .ifBlank { "Complete Identity & KYC form in Security & Profiles" }
        val securityBadge = "KYC: ${input.kyc.kycStatus}  |  2FA TOTP: ${if (input.twoFactor.totpEnabled) "ENABLED" else "OFF"}  |  Biometric Lock: ${if (input.twoFactor.biometricLockEnabled) "ON" else "OFF"}"

        canvas.drawText("ACCOUNT HOLDER & VERIFICATION SUMMARY", MARGIN_X + 10f, y + 16f, labelPaint)
        canvas.drawText("Holder: $holderName", MARGIN_X + 10f, y + 32f, sectionPaint)
        canvas.drawText(holderContact.take(92), MARGIN_X + 10f, y + 47f, bodyPaint)
        canvas.drawText(securityBadge, MARGIN_X + 10f, y + 62f, monoPaint)
        y += 88f

        // Appwide Max Balances & Settlement Ceilings Summary
        y = ensureSpace(46f, y)
        val ab = input.appwideBalances
        canvas.drawText("APPWIDE MAX BALANCES & SETTLEMENT CEILINGS", MARGIN_X, y, sectionPaint)
        y += 8f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
        y += 13f
        canvas.drawText(
            "Synced Crypto Valuation: ${AccountingCalculator.formatUsd(ab.totalSyncedCryptoUsd)}  |  Peak Balance: ${AccountingCalculator.formatUsd(ab.peakRecordedBalanceUsd)}  |  Max Tx Ceiling: ${ab.maxSingleTxCeilingDisplay}",
            MARGIN_X,
            y,
            monoPaint
        )
        y += 16f

        // Linked Bank & Financial Rails Section
        y = ensureSpace(44f, y)
        canvas.drawText("LINKED BANKING, ZELLE, ACH & EXCHANGE RAILS (${input.bankRails.size})", MARGIN_X, y, sectionPaint)
        y += 8f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
        y += 14f

        if (input.bankRails.isEmpty()) {
            canvas.drawText("No linked banking rails recorded.", MARGIN_X, y, bodyPaint)
            y += 18f
        } else {
            input.bankRails.forEach { rail ->
                y = ensureSpace(38f, y)
                val primaryTag = if (rail.isPrimaryRail) "[MAIN] " else ""
                canvas.drawText(
                    "$primaryTag${rail.institutionName} (${rail.railType}) · Acct ••••${rail.accountMask}",
                    MARGIN_X,
                    y,
                    bodyPaint
                )
                y += 12f
                canvas.drawText(
                    "Routing/BIC: ${rail.routingCode} · Verification: ${rail.verificationStatus} · ${rail.lastStatus.take(56)}",
                    MARGIN_X + 8f,
                    y,
                    monoPaint
                )
                y += 16f
            }
        }
        y += 6f

        // Crypto Wallets Section
        y = ensureSpace(44f, y)
        canvas.drawText("ON-CHAIN WALLETS & TOKEN BALANCES (${input.wallets.size})", MARGIN_X, y, sectionPaint)
        y += 8f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
        y += 14f

        if (input.wallets.isEmpty()) {
            canvas.drawText("No crypto wallets registered.", MARGIN_X, y, bodyPaint)
            y += 18f
        } else {
            input.wallets.forEach { w ->
                y = ensureSpace(36f, y)
                canvas.drawText("${w.label} · ${w.networkName} (${w.nativeSymbol})", MARGIN_X, y, bodyPaint)
                y += 12f
                canvas.drawText(
                    "Addr: ${w.address}  |  RPC Balance: ${w.lastKnownBalance}",
                    MARGIN_X + 8f,
                    y,
                    monoPaint
                )
                y += 16f
            }
        }
        y += 6f

        // Itemized Inbox / Outbox Ledger Table
        y = ensureSpace(50f, y)
        canvas.drawText("ITEMIZED PAYMENT INBOX / OUTBOX LEDGER (${input.ledgerEntries.size})", MARGIN_X, y, sectionPaint)
        y += 8f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
        y += 13f

        canvas.drawText("DIR / DATE", MARGIN_X, y, labelPaint)
        canvas.drawText("COUNTERPARTY / RAIL", MARGIN_X + 100f, y, labelPaint)
        canvas.drawText("AMOUNT", MARGIN_X + 295f, y, labelPaint)
        canvas.drawText("SERIAL / STATUS", MARGIN_X + 390f, y, labelPaint)
        y += 6f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
        y += 13f

        val rowDateFmt = SimpleDateFormat("MM/dd HH:mm", Locale.US)
        if (input.ledgerEntries.isEmpty()) {
            canvas.drawText("No Inbox or Outbox payment transactions recorded yet.", MARGIN_X, y, bodyPaint)
            y += 18f
        } else {
            input.ledgerEntries.forEach { entry ->
                y = ensureSpace(34f, y)
                val ts = rowDateFmt.format(Date(entry.timestampMillis))
                canvas.drawText("${entry.direction} · $ts", MARGIN_X, y, bodyPaint)
                canvas.drawText("${entry.counterparty.take(22)} (${entry.railOrNetwork.take(12)})", MARGIN_X + 100f, y, bodyPaint)
                canvas.drawText("${entry.amount} ${entry.currency}", MARGIN_X + 295f, y, bodyPaint)
                canvas.drawText("${entry.serialNumber} [${entry.status}]", MARGIN_X + 390f, y, bodyPaint)
                y += 11f
                canvas.drawText(
                    "SKU ${entry.skuCode} · Proof SHA-256: ${entry.receiptProofHash.take(48)}...",
                    MARGIN_X + 6f,
                    y,
                    monoPaint
                )
                y += 14f
            }
        }

        // QuickBooks Diamond Profitability, Payroll, eChecks & Compliance Section
        if (input.accountingEntries.isNotEmpty() || input.complianceRecords.isNotEmpty()) {
            y += 8f
            y = ensureSpace(84f, y)
            canvas.drawText("PROFITABILITY, ECHECKS, PAYROLL & TAX SUMMARY", MARGIN_X, y, sectionPaint)
            y += 8f
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
            y += 14f
            val prof = input.profitability
            canvas.drawText(
                "Income: ${AccountingCalculator.formatUsd(prof.totalIncomeUsd)}  |  Expenses: ${AccountingCalculator.formatUsd(prof.totalExpenseUsd)}  |  Payroll/BackPay: ${AccountingCalculator.formatUsd(prof.totalPayrollAndBackPayUsd)}",
                MARGIN_X,
                y,
                bodyPaint
            )
            y += 13f
            canvas.drawText(
                "eChecks: ${AccountingCalculator.formatUsd(prof.totalEChecksUsd)}  |  Tax/Withheld: ${AccountingCalculator.formatUsd(prof.totalTaxAndWithholdingUsd)}  |  Net P&L: ${AccountingCalculator.formatUsd(prof.netProfitabilityUsd, showPlus = true)}  |  Balance Delta: ${AccountingCalculator.formatUsd(prof.mainOperatingBalanceDeltaUsd, showPlus = true)}",
                MARGIN_X,
                y,
                bodyPaint
            )
            y += 16f

            input.accountingEntries.take(12).forEach { acc ->
                y = ensureSpace(28f, y)
                canvas.drawText(
                    "${acc.referenceNumber} [${acc.category.displayLabel}] ${acc.title.take(28)} · ${AccountingCalculator.formatUsd(acc.balanceDeltaUsd, showPlus = true)}",
                    MARGIN_X,
                    y,
                    bodyPaint
                )
                y += 11f
                canvas.drawText(
                    "Withheld: ${AccountingCalculator.formatUsd(acc.withheldAmountUsd)} (${acc.withholdingPct}%) · Net: ${AccountingCalculator.formatUsd(acc.netAmountUsd)} · Proof: ${acc.sha256ProofHash.take(20)}",
                    MARGIN_X + 8f,
                    y,
                    monoPaint
                )
                y += 13f
            }

            if (input.complianceRecords.isNotEmpty()) {
                y += 6f
                y = ensureSpace(38f, y)
                canvas.drawText("CHEXSYSTEMS, IRA AUDIT & FATCA GIIN COMPLIANCE (${input.complianceRecords.size})", MARGIN_X, y, sectionPaint)
                y += 8f
                canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, rulePaint)
                y += 13f
                input.complianceRecords.take(10).forEach { cr ->
                    y = ensureSpace(26f, y)
                    canvas.drawText(
                        "${cr.institutionOrNetwork.take(30)} (${cr.targetKind}) · Chex: ${cr.chexSystemsStatus} · GIIN: ${cr.giinCode}",
                        MARGIN_X,
                        y,
                        monoPaint
                    )
                    y += 12f
                }
            }
        }

        drawPageFooter()
        doc.finishPage(page)
        doc.writeTo(outputStream)
        doc.close()
    }
}
