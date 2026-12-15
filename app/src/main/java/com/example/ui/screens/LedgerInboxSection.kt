package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.PaymentLedgerEntry
import com.example.ui.LedgerComposerState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LedgerHeaderAndFilters(
    selectedFilter: String,
    totalCount: Int,
    onSelectFilter: (String) -> Unit,
    onOpenComposer: () -> Unit,
    onExportPdf: () -> Unit = {},
    onSharePdf: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Payment Inbox / Outbox Ledger", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "$totalCount records",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Cryptographic SHA-256 Proof of Receipt hash, Tx Hash, Serial Number (SN-…), and SKU registry.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onOpenComposer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("compose_ledger_draft_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.ledger_compose_draft))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onExportPdf,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_statement_pdf_button")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Statement PDF", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSharePdf,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("share_statement_pdf_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share PDF", maxLines = 1)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("ALL", "OUTBOX", "INBOX").forEach { dir ->
                FilterChip(
                    selected = selectedFilter == dir,
                    onClick = { onSelectFilter(dir) },
                    label = { Text(dir) },
                    modifier = Modifier.testTag("ledger_filter_${dir.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun LedgerEntryCard(
    entry: PaymentLedgerEntry,
    isDispatching: Boolean,
    verifiedState: Boolean?,
    context: Context,
    onDispatch: () -> Unit,
    onVerify: () -> Unit,
    onDelete: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val dateText = remember(entry.timestampMillis) {
        SimpleDateFormat("MMM d · HH:mm:ss", Locale.getDefault()).format(Date(entry.timestampMillis))
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(
            1.dp,
            if (entry.direction == "INBOX") {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ledger_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (entry.direction == "INBOX") {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ) {
                            Text(
                                text = entry.direction,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (entry.direction == "INBOX") {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = entry.status,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "${entry.amount} ${entry.currency} · ${entry.counterparty}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${entry.railOrNetwork} · $dateText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete ledger entry")
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Serial: ${entry.serialNumber} · SKU: ${entry.skuCode}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tx Hash: ${entry.txHash}",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Receipt Proof (SHA-256): ${entry.receiptProofHash}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.responsePayload.isNotBlank()) {
                        Text(
                            text = entry.responsePayload,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (verifiedState != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (verifiedState) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (verifiedState) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (verifiedState) "SHA-256 Proof of Receipt Verified" else "SHA-256 Proof Mismatch",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (verifiedState) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (entry.direction == "OUTBOX" || (entry.direction == "INBOX" && entry.status == "DRAFT")) {
                    Button(
                        onClick = onDispatch,
                        enabled = !isDispatching,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("dispatch_ledger_${entry.id}")
                    ) {
                        if (isDispatching) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(if (entry.direction == "INBOX") "Request" else "Dispatch", maxLines = 1)
                    }
                }
                FilledTonalButton(
                    onClick = onVerify,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("verify_ledger_${entry.id}")
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Verify Proof", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { shareLedgerReceipt(context, entry, onShowMessage) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share", maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun LedgerComposerSheetContent(
    form: LedgerComposerState,
    maxAmountResolver: (String) -> String = { "25000.00" },
    onUpdateForm: ((LedgerComposerState) -> LedgerComposerState) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    onSaveAndDispatch: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val channels = listOf(
        "Zelle" to "https://www.zellepay.com",
        "U.S. Bank ACH" to "https://production.plaid.com/link/token/create",
        "U.S. Bank Wire" to "https://api.stripe.com/v1/balance",
        "ISD Chain 7832" to "https://genisis-hub.com/api/receipts",
        "Ethereum / ERC-20" to "https://eth.llamarpc.com",
        "Bitcoin" to "https://blockstream.info/api",
        "Cash App" to "https://cash.app",
        "PayPal" to "https://www.paypal.com",
        "Venmo" to "https://venmo.com"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (form.direction == "INBOX") {
                "External Receive / Payment Request"
            } else {
                "External Send / Outbox Transfer"
            },
            style = MaterialTheme.typography.titleLarge
        )
        if (form.errorText != null) {
            Text(form.errorText, color = MaterialTheme.colorScheme.error)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = form.direction == "OUTBOX",
                onClick = { onUpdateForm { it.copy(direction = "OUTBOX") } },
                label = { Text("OUTBOX (Send)") },
                modifier = Modifier.testTag("ledger_direction_outbox")
            )
            FilterChip(
                selected = form.direction == "INBOX",
                onClick = { onUpdateForm { it.copy(direction = "INBOX") } },
                label = { Text("INBOX (Receive)") },
                modifier = Modifier.testTag("ledger_direction_inbox")
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            channels.forEach { (rail, defaultUrl) ->
                FilterChip(
                    selected = form.railOrNetwork == rail,
                    onClick = {
                        onUpdateForm { current ->
                            current.copy(railOrNetwork = rail, endpointUrl = defaultUrl)
                        }
                    },
                    label = { Text(rail) }
                )
            }
        }
        if (form.railOrNetwork.contains("Zelle", ignoreCase = true)) {
            AssistChip(
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("zelle://")))
                    } catch (_: ActivityNotFoundException) {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.zellepay.com")))
                        } catch (_: Exception) {
                            onShowMessage("No Zelle app or browser installed")
                        }
                    }
                },
                label = { Text("Launch Zelle App / zellepay.com") },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("launch_zelle_chip")
            )
        }
        OutlinedTextField(
            value = form.counterparty,
            onValueChange = { v -> onUpdateForm { it.copy(counterparty = v) } },
            label = { Text("Counterparty (Email, Phone, Handle, Wallet, or Acct)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_ledger_counterparty")
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = form.amount,
                onValueChange = { v -> onUpdateForm { it.copy(amount = v) } },
                label = { Text("Amount") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = form.currency,
                onValueChange = { v -> onUpdateForm { it.copy(currency = v) } },
                label = { Text("Currency") },
                singleLine = true,
                modifier = Modifier.weight(0.55f)
            )
            FilledTonalButton(
                onClick = {
                    val maxVal = maxAmountResolver(form.currency)
                    onUpdateForm { it.copy(amount = maxVal) }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ledger_max_balance_button")
            ) {
                Text("MAX", maxLines = 1)
            }
        }
        OutlinedTextField(
            value = form.skuCode,
            onValueChange = { v -> onUpdateForm { it.copy(skuCode = v) } },
            label = { Text("SKU / Item Record") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.endpointUrl,
            onValueChange = { v -> onUpdateForm { it.copy(endpointUrl = v) } },
            label = { Text("Live Dispatch / Webhook URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text(stringResource(R.string.action_cancel))
            }
            Spacer(Modifier.width(4.dp))
            OutlinedButton(
                onClick = onSave,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("save_ledger_draft_button")
            ) {
                Text("Save Draft")
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onSaveAndDispatch,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dispatch_ledger_composer_button")
            ) {
                Text(if (form.direction == "INBOX") "Request Live" else "Send Live")
            }
        }
    }
}

private fun shareLedgerReceipt(
    context: Context,
    entry: PaymentLedgerEntry,
    onShowMessage: (String) -> Unit
) {
    val receiptText = buildString {
        appendLine("ISD Extension · Payment Proof of Receipt")
        appendLine("Direction: ${entry.direction} (${entry.status})")
        appendLine("Rail/Network: ${entry.railOrNetwork}")
        appendLine("Counterparty: ${entry.counterparty}")
        appendLine("Amount: ${entry.amount} ${entry.currency}")
        appendLine("Serial Number: ${entry.serialNumber}")
        appendLine("SKU Record: ${entry.skuCode}")
        appendLine("Tx Hash: ${entry.txHash}")
        appendLine("SHA-256 Proof Hash: ${entry.receiptProofHash}")
    }
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ISD Receipt ${entry.serialNumber} (${entry.skuCode})")
            putExtra(Intent.EXTRA_TEXT, receiptText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Receipt Proof"))
    } catch (_: Exception) {
        onShowMessage("Unable to open share sheet")
    }
}
