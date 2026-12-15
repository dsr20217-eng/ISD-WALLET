package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ComplianceRecord
import com.example.ui.ComplianceFormState

@Composable
fun ComplianceRegistryHeader(
    selectedFilter: String,
    totalCount: Int,
    onSelectFilter: (String) -> Unit,
    onOpenAddCustom: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "ChexSystems, IRA Audit & FATCA GIIN Registry ($totalCount)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Pre-configured and customizable compliance, tax withholding %, back-pay withholding, IRA audit tracking, and FATCA GIIN identifiers across all banks & crypto networks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onOpenAddCustom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("add_custom_compliance_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Custom Bank / Crypto GIIN & Audit Rule")
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("ALL", "BANK", "CRYPTO").forEach { kind ->
                FilterChip(
                    selected = selectedFilter == kind,
                    onClick = { onSelectFilter(kind) },
                    label = {
                        Text(
                            when (kind) {
                                "BANK" -> "Banks & Rails"
                                "CRYPTO" -> "Crypto Networks"
                                else -> "All ($totalCount)"
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun ComplianceRecordCard(
    record: ComplianceRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (record.isCustom) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("compliance_card_${record.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(
                            text = record.targetKind,
                            accent = MaterialTheme.colorScheme.primary
                        )
                        StatusPill(
                            text = if (record.isCustom) "CUSTOM" else "CONFIGURED",
                            accent = MaterialTheme.colorScheme.secondary
                        )
                        StatusPill(
                            text = "Chex: ${record.chexSystemsStatus}",
                            accent = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = record.institutionOrNetwork,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = record.routingOrChainRef,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit compliance rule")
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete compliance rule")
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "FATCA GIIN: ${record.giinCode}  |  Chex Ref: ${record.chexScoreOrRef}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "IRA (${record.iraTaxYear}): ${record.iraPlanType} · Audit: ${record.iraAuditStatus}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Tax Withholding: ${record.withholdingRatePct}%  |  Back-Pay Withholding: ${record.backPayWithholdingPct}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (record.notes.isNotBlank()) {
                        Text(
                            text = record.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplianceEditorSheet(
    form: ComplianceFormState,
    onDismiss: () -> Unit,
    onUpdate: ((ComplianceFormState) -> ComplianceFormState) -> Unit,
    onSave: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (form.editingId == 0L) "Add Bank / Crypto Compliance Rule" else "Edit Compliance & GIIN Rule",
                style = MaterialTheme.typography.titleLarge
            )
            if (form.errorText != null) {
                Text(form.errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("BANK", "CRYPTO").forEach { kind ->
                    FilterChip(
                        selected = form.targetKind == kind,
                        onClick = { onUpdate { it.copy(targetKind = kind) } },
                        label = { Text(if (kind == "BANK") "Bank Rail" else "Crypto Network") }
                    )
                }
            }
            OutlinedTextField(
                value = form.institutionOrNetwork,
                onValueChange = { v -> onUpdate { it.copy(institutionOrNetwork = v) } },
                label = { Text("Institution or Crypto Network") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.routingOrChainRef,
                onValueChange = { v -> onUpdate { it.copy(routingOrChainRef = v) } },
                label = { Text("Routing / BIC or Chain ID / RPC") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.giinCode,
                    onValueChange = { v -> onUpdate { it.copy(giinCode = v) } },
                    label = { Text("FATCA GIIN") },
                    placeholder = { Text("USBK44.00001.LE.840") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = form.iraTaxYearText,
                    onValueChange = { v -> onUpdate { it.copy(iraTaxYearText = v) } },
                    label = { Text("IRA Year") },
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("CLEAR", "MONITORED", "REVIEW_REQUESTED", "EXEMPT_ONCHAIN").forEach { st ->
                    FilterChip(
                        selected = form.chexSystemsStatus == st,
                        onClick = { onUpdate { it.copy(chexSystemsStatus = st) } },
                        label = { Text("Chex: $st") }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.iraPlanType,
                    onValueChange = { v -> onUpdate { it.copy(iraPlanType = v) } },
                    label = { Text("IRA Plan Type") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = form.iraAuditStatus,
                    onValueChange = { v -> onUpdate { it.copy(iraAuditStatus = v) } },
                    label = { Text("IRA Audit Status") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.withholdingRatePctText,
                    onValueChange = { v -> onUpdate { it.copy(withholdingRatePctText = v) } },
                    label = { Text("Tax Withhold %") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = form.backPayWithholdingPctText,
                    onValueChange = { v -> onUpdate { it.copy(backPayWithholdingPctText = v) } },
                    label = { Text("Back-Pay %") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = form.notes,
                onValueChange = { v -> onUpdate { it.copy(notes = v) } },
                label = { Text("Audit Notes / Regulatory Reference") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Text("Cancel")
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onSave, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Text("Save Rule")
                }
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, accent: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = accent.copy(alpha = 0.16f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
