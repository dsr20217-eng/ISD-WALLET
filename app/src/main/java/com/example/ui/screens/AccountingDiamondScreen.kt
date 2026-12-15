package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AccountingCalculator
import com.example.domain.AccountingCategory
import com.example.domain.AccountingEntry
import com.example.domain.ComplianceRecord
import com.example.ui.AccountingEntryFormState
import com.example.ui.AccountingUiState
import com.example.ui.ComplianceFormState
import com.example.ui.ECheckFormState
import com.example.ui.PayrollFormState
import com.example.ui.components.ComplianceEditorSheet
import com.example.ui.components.ComplianceRecordCard
import com.example.ui.components.ComplianceRegistryHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountingDiamondScreen(
    uiState: AccountingUiState,
    onSelectCategoryFilter: (AccountingCategory?) -> Unit,
    onSelectComplianceKindFilter: (String) -> Unit,
    onOpenEntryForm: (AccountingCategory) -> Unit,
    onDismissEntryForm: () -> Unit,
    onUpdateEntryForm: ((AccountingEntryFormState) -> AccountingEntryFormState) -> Unit,
    onSubmitEntry: () -> Unit,
    onOpenECheckForm: () -> Unit,
    onDismissECheckForm: () -> Unit,
    onUpdateECheckForm: ((ECheckFormState) -> ECheckFormState) -> Unit,
    onSubmitECheck: () -> Unit,
    onOpenPayrollForm: (Boolean) -> Unit,
    onDismissPayrollForm: () -> Unit,
    onUpdatePayrollForm: ((PayrollFormState) -> PayrollFormState) -> Unit,
    onSubmitPayroll: () -> Unit,
    onOpenComplianceForm: (ComplianceRecord?) -> Unit,
    onDismissComplianceForm: () -> Unit,
    onUpdateComplianceForm: ((ComplianceFormState) -> ComplianceFormState) -> Unit,
    onSaveCompliance: () -> Unit,
    onDeleteAccountingEntry: (Long) -> Unit,
    onDeleteComplianceRecord: (Long) -> Unit,
    onExportStatementPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val prof = uiState.profitability

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // QuickBooks Desktop Diamond Masthead
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Column {
                                    Text(
                                        text = "Diamond Financial & Payroll Suite",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "P&L Register · eChecks · Payroll & Back Pay · Chex / IRA / GIIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = onExportStatementPdf, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export Statement PDF", tint = MaterialTheme.colorScheme.primary)
                            }
                        }

                        // Desktop-Diamond P&L Strip
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DiamondMetric("Main Balance Δ", AccountingCalculator.formatUsd(prof.mainOperatingBalanceDeltaUsd, showPlus = true))
                                    DiamondMetric("Net Profitability", AccountingCalculator.formatUsd(prof.netProfitabilityUsd, showPlus = true))
                                    DiamondMetric("Margin", String.format(Locale.US, "%.1f%%", prof.profitMarginPct))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DiamondMetric("Income", AccountingCalculator.formatUsd(prof.totalIncomeUsd))
                                    DiamondMetric("Expenses", AccountingCalculator.formatUsd(prof.totalExpenseUsd))
                                    DiamondMetric("Tax/Withheld", AccountingCalculator.formatUsd(prof.totalTaxAndWithholdingUsd))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DiamondMetric("eChecks", AccountingCalculator.formatUsd(prof.totalEChecksUsd))
                                    DiamondMetric("Payroll/BackPay", AccountingCalculator.formatUsd(prof.totalPayrollAndBackPayUsd))
                                    DiamondMetric("IRA Audit", AccountingCalculator.formatUsd(prof.totalIraContributionsUsd))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DiamondMetric("Peak Balance", AccountingCalculator.formatUsd(uiState.appwideBalances.peakRecordedBalanceUsd))
                                    DiamondMetric("Crypto Max USD", AccountingCalculator.formatUsd(uiState.appwideBalances.totalSyncedCryptoUsd))
                                    DiamondMetric("Max Ceiling", uiState.appwideBalances.maxSingleTxCeilingDisplay)
                                }
                            }
                        }
                    }
                }
            }

            item {
                val tabs = listOf("P&L Register", "eChecks & Payroll", "Chex / IRA / GIIN")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, title ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                            modifier = Modifier.testTag("diamond_tab_$idx")
                        ) {
                            Text(title, maxLines = 1)
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenEntryForm(AccountingCategory.INCOME) },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("record_income_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+ Income", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onOpenEntryForm(AccountingCategory.EXPENSE) },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("record_expense_button")
                            ) {
                                Text("- Expense", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onOpenEntryForm(AccountingCategory.TAX) },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("record_tax_button")
                            ) {
                                Text("- Tax / IRA", maxLines = 1)
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedCategoryFilter == null,
                                onClick = { onSelectCategoryFilter(null) },
                                label = { Text("All (${uiState.entries.size})") }
                            )
                            AccountingCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = uiState.selectedCategoryFilter == cat,
                                    onClick = { onSelectCategoryFilter(cat) },
                                    label = { Text(cat.displayLabel) }
                                )
                            }
                        }
                    }

                    if (uiState.filteredEntries.isEmpty()) {
                        item {
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No accounting register entries yet. Record Income, Expenses, Taxes, eChecks, or Payroll/Back-Pay to see live Main Balance changes and Profitability metrics.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(uiState.filteredEntries, key = { "acc-${it.id}" }) { entry ->
                            AccountingRegisterCard(
                                entry = entry,
                                onDelete = { onDeleteAccountingEntry(entry.id) }
                            )
                        }
                    }
                }

                1 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenECheckForm,
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("issue_echeck_button")
                            ) {
                                Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Issue eCheck", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onOpenPayrollForm(false) },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("run_payroll_button")
                            ) {
                                Icon(Icons.Filled.WorkHistory, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Run Payroll", maxLines = 1)
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { onOpenPayrollForm(true) },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("run_backpay_button")
                        ) {
                            Text("Process Back Pay + Tax Withholding + IRA Deferral")
                        }
                    }

                    val checkAndPayroll = uiState.entries.filter {
                        it.category == AccountingCategory.ECHECK ||
                            it.category == AccountingCategory.PAYROLL ||
                            it.category == AccountingCategory.BACK_PAY ||
                            it.category == AccountingCategory.IRA_CONTRIBUTION
                    }
                    if (checkAndPayroll.isEmpty()) {
                        item {
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No eChecks or Payroll runs issued yet. Every eCheck and Payroll run updates your P&L, tax withholding totals, Main Operating Balance delta, and Statement PDF.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(checkAndPayroll, key = { "cp-${it.id}" }) { entry ->
                            AccountingRegisterCard(
                                entry = entry,
                                onDelete = { onDeleteAccountingEntry(entry.id) }
                            )
                        }
                    }
                }

                else -> {
                    item {
                        ComplianceRegistryHeader(
                            selectedFilter = uiState.complianceKindFilter,
                            totalCount = uiState.complianceRecords.size,
                            onSelectFilter = onSelectComplianceKindFilter,
                            onOpenAddCustom = { onOpenComplianceForm(null) }
                        )
                    }
                    items(uiState.filteredComplianceRecords, key = { "comp-${it.id}" }) { record ->
                        ComplianceRecordCard(
                            record = record,
                            onEdit = { onOpenComplianceForm(record) },
                            onDelete = { onDeleteComplianceRecord(record.id) }
                        )
                    }
                }
            }
        }

        val maxAvailableUsd = when {
            uiState.appwideBalances.currentNetOperatingUsd > 0.0 ->
                String.format(Locale.US, "%.2f", uiState.appwideBalances.currentNetOperatingUsd)
            uiState.appwideBalances.totalSyncedCryptoUsd > 0.0 ->
                String.format(Locale.US, "%.2f", uiState.appwideBalances.totalSyncedCryptoUsd)
            else -> "25000.00"
        }

        if (uiState.entryForm.isOpen) {
            AccountingEntryModalSheet(
                form = uiState.entryForm,
                maxAmountUsdText = maxAvailableUsd,
                onDismiss = onDismissEntryForm,
                onUpdate = onUpdateEntryForm,
                onSubmit = onSubmitEntry
            )
        }
        if (uiState.eCheckForm.isOpen) {
            ECheckModalSheet(
                form = uiState.eCheckForm,
                maxAmountUsdText = maxAvailableUsd,
                onDismiss = onDismissECheckForm,
                onUpdate = onUpdateECheckForm,
                onSubmit = onSubmitECheck
            )
        }
        if (uiState.payrollForm.isOpen) {
            PayrollModalSheet(
                form = uiState.payrollForm,
                maxAmountUsdText = maxAvailableUsd,
                onDismiss = onDismissPayrollForm,
                onUpdate = onUpdatePayrollForm,
                onSubmit = onSubmitPayroll
            )
        }
        if (uiState.complianceForm.isOpen) {
            ComplianceEditorSheet(
                form = uiState.complianceForm,
                onDismiss = onDismissComplianceForm,
                onUpdate = onUpdateComplianceForm,
                onSave = onSaveCompliance
            )
        }
    }
}

@Composable
private fun DiamondMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AccountingRegisterCard(
    entry: AccountingEntry,
    onDelete: () -> Unit
) {
    val dateFmt = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
    val deltaPositive = entry.balanceDeltaUsd >= 0.0
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (deltaPositive) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${entry.referenceNumber} · ${entry.category.displayLabel} · ${entry.status}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (deltaPositive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                    Text(entry.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${entry.counterparty} via ${entry.railOrNetwork}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = AccountingCalculator.formatUsd(entry.balanceDeltaUsd, showPlus = true),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (deltaPositive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                    )
                    IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete accounting entry")
                    }
                }
            }
            Text(
                text = "Gross ${AccountingCalculator.formatUsd(entry.grossAmountUsd)} | Withheld ${AccountingCalculator.formatUsd(entry.withheldAmountUsd)} (${entry.withholdingPct}%) | Net ${AccountingCalculator.formatUsd(entry.netAmountUsd)} · ${dateFmt.format(Date(entry.timestampMillis))}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${entry.memo} · Proof ${entry.sha256ProofHash.take(20)}…",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountingEntryModalSheet(
    form: AccountingEntryFormState,
    maxAmountUsdText: String,
    onDismiss: () -> Unit,
    onUpdate: ((AccountingEntryFormState) -> AccountingEntryFormState) -> Unit,
    onSubmit: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Record ${form.category.displayLabel}", style = MaterialTheme.typography.titleLarge)
            if (form.errorText != null) {
                Text(form.errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    AccountingCategory.INCOME,
                    AccountingCategory.EXPENSE,
                    AccountingCategory.TAX,
                    AccountingCategory.WITHHOLDING,
                    AccountingCategory.IRA_CONTRIBUTION
                ).forEach { cat ->
                    FilterChip(
                        selected = form.category == cat,
                        onClick = { onUpdate { it.copy(category = cat) } },
                        label = { Text(cat.displayLabel) }
                    )
                }
            }
            OutlinedTextField(
                value = form.title,
                onValueChange = { v -> onUpdate { it.copy(title = v) } },
                label = { Text("Description / Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.counterparty,
                onValueChange = { v -> onUpdate { it.copy(counterparty = v) } },
                label = { Text("Source / Vendor / Agency") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.railOrNetwork,
                onValueChange = { v -> onUpdate { it.copy(railOrNetwork = v) } },
                label = { Text("Bank Rail or Crypto Network") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = form.grossAmountText,
                    onValueChange = { v -> onUpdate { it.copy(grossAmountText = v) } },
                    label = { Text("Gross USD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = { onUpdate { it.copy(grossAmountText = maxAmountUsdText) } },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("accounting_entry_max_button")
                ) {
                    Text("MAX", maxLines = 1)
                }
                OutlinedTextField(
                    value = form.withholdingPctText,
                    onValueChange = { v -> onUpdate { it.copy(withholdingPctText = v) } },
                    label = { Text("Withhold %") },
                    singleLine = true,
                    modifier = Modifier.weight(0.65f)
                )
            }
            OutlinedTextField(
                value = form.memo,
                onValueChange = { v -> onUpdate { it.copy(memo = v) } },
                label = { Text("Memo / Metadata Note") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onSubmit) { Text("Post to Register") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ECheckModalSheet(
    form: ECheckFormState,
    maxAmountUsdText: String,
    onDismiss: () -> Unit,
    onUpdate: ((ECheckFormState) -> ECheckFormState) -> Unit,
    onSubmit: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Issue Electronic Check (eCheck)", style = MaterialTheme.typography.titleLarge)
            if (form.errorText != null) {
                Text(form.errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = form.checkNumber,
                    onValueChange = { v -> onUpdate { it.copy(checkNumber = v) } },
                    label = { Text("Check #") },
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
                OutlinedTextField(
                    value = form.amountText,
                    onValueChange = { v -> onUpdate { it.copy(amountText = v) } },
                    label = { Text("Amount (USD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = { onUpdate { it.copy(amountText = maxAmountUsdText) } },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("echeck_max_button")
                ) {
                    Text("MAX", maxLines = 1)
                }
            }
            OutlinedTextField(
                value = form.payee,
                onValueChange = { v -> onUpdate { it.copy(payee = v) } },
                label = { Text("Pay to the Order Of") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.bankOrCryptoRail,
                onValueChange = { v -> onUpdate { it.copy(bankOrCryptoRail = v) } },
                label = { Text("Issuing Bank / Settlement Rail") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.memo,
                onValueChange = { v -> onUpdate { it.copy(memo = v) } },
                label = { Text("Check Memo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onSubmit) { Text("Issue & Post eCheck") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PayrollModalSheet(
    form: PayrollFormState,
    maxAmountUsdText: String,
    onDismiss: () -> Unit,
    onUpdate: ((PayrollFormState) -> PayrollFormState) -> Unit,
    onSubmit: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Payroll, Back Pay & Withholding", style = MaterialTheme.typography.titleLarge)
            if (form.errorText != null) {
                Text(form.errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedTextField(
                value = form.recipient,
                onValueChange = { v -> onUpdate { it.copy(recipient = v) } },
                label = { Text("Employee / Contractor Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = form.grossPayText,
                    onValueChange = { v -> onUpdate { it.copy(grossPayText = v) } },
                    label = { Text("Base Gross ($)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = { onUpdate { it.copy(grossPayText = maxAmountUsdText) } },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("payroll_max_button")
                ) {
                    Text("MAX", maxLines = 1)
                }
                OutlinedTextField(
                    value = form.taxWithholdingPctText,
                    onValueChange = { v -> onUpdate { it.copy(taxWithholdingPctText = v) } },
                    label = { Text("Tax %") },
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Include Back Pay / Retroactive Adjustment", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = form.isBackPayAdjustment,
                    onCheckedChange = { checked -> onUpdate { it.copy(isBackPayAdjustment = checked) } }
                )
            }
            if (form.isBackPayAdjustment) {
                OutlinedTextField(
                    value = form.backPayAmountText,
                    onValueChange = { v -> onUpdate { it.copy(backPayAmountText = v) } },
                    label = { Text("Back Pay Amount (USD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.iraDeductionPctText,
                    onValueChange = { v -> onUpdate { it.copy(iraDeductionPctText = v) } },
                    label = { Text("IRA Deferral %") },
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
                OutlinedTextField(
                    value = form.railOrNetwork,
                    onValueChange = { v -> onUpdate { it.copy(railOrNetwork = v) } },
                    label = { Text("Settlement Rail") },
                    singleLine = true,
                    modifier = Modifier.weight(1.25f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onSubmit) { Text("Post Payroll Run") }
            }
        }
    }
}
