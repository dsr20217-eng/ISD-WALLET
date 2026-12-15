package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AccountingCalculator
import com.example.ui.AccountingUiState
import com.example.ui.ExtensionUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CapabilitiesHubCard(
    extensionState: ExtensionUiState,
    accountingState: AccountingUiState,
    onToggleAdvancedMode: (Boolean) -> Unit,
    onToggleUncappedMax: (Boolean) -> Unit,
    onQuickZelleSend: () -> Unit,
    onQuickSyncAllWallets: () -> Unit,
    onQuickBankDeposit: () -> Unit,
    onQuickBankWithdraw: () -> Unit,
    onQuickWriteECheck: () -> Unit,
    onQuickRunPayroll: () -> Unit,
    onExportStatementPdf: () -> Unit,
    onOpenAccountingDiamond: () -> Unit,
    onOpenMarkets: () -> Unit,
    onOpenMediaStudio: () -> Unit,
    onOpenServicesConnectors: () -> Unit,
    onOpenCatalogDns: () -> Unit,
    onOpenSecurityProfiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prof = accountingState.profitability
    val meta = accountingState.assetsMetadataSummary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Basic / Advanced Mode Selector Card (Configurations hidden in Basic mode on startup)
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Accounts, Wallets & Capabilities",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (accountingState.isAdvancedMode) {
                                "Advanced Workspace · Connectors, CI/CD, GIIN/IRA/Chex & Raw Configs"
                            } else {
                                "Basic Workspace · Fast Payments, eChecks, Payroll, Media & Live Assets"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !accountingState.isAdvancedMode,
                        onClick = { onToggleAdvancedMode(false) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("mode_basic_button")
                    ) {
                        Text("Basic Actions", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = accountingState.isAdvancedMode,
                        onClick = { onToggleAdvancedMode(true) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("mode_advanced_button")
                    ) {
                        Text("Advanced & Config", maxLines = 1)
                    }
                }

                // Main Balance & Profitability Live Snapshot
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "MAIN OPERATING BALANCE DELTA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = AccountingCalculator.formatUsd(
                                        prof.mainOperatingBalanceDeltaUsd,
                                        showPlus = true
                                    ),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (prof.mainOperatingBalanceDeltaUsd >= 0.0) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "Net P&L ${AccountingCalculator.formatUsd(prof.netProfitabilityUsd, showPlus = true)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricMiniCell("Income", AccountingCalculator.formatUsd(prof.totalIncomeUsd))
                            MetricMiniCell("Expense", AccountingCalculator.formatUsd(prof.totalExpenseUsd))
                            MetricMiniCell("Tax/Withheld", AccountingCalculator.formatUsd(prof.totalTaxAndWithholdingUsd))
                            MetricMiniCell(
                                "Margin",
                                String.format(Locale.US, "%.1f%%", prof.profitMarginPct)
                            )
                        }

                        val balances = accountingState.appwideBalances
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetricMiniCell(
                                "Crypto Max USD",
                                AccountingCalculator.formatUsd(balances.totalSyncedCryptoUsd)
                            )
                            MetricMiniCell(
                                "Peak Balance",
                                AccountingCalculator.formatUsd(balances.peakRecordedBalanceUsd)
                            )
                            MetricMiniCell(
                                "Tx Max Ceiling",
                                balances.maxSingleTxCeilingDisplay
                            )
                            AssistChip(
                                onClick = { onToggleUncappedMax(!balances.uncappedMaxEnabled) },
                                label = {
                                    Text(
                                        if (balances.uncappedMaxEnabled) "MAX: UNCAPPED" else "Uncap Max",
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("toggle_uncapped_max_chip")
                            )
                        }
                    }
                }

                // Basic Capabilities Grid
                Text(
                    text = "Core Account & Wallet Actions",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onQuickZelleSend,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_send_zelle_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Send / Zelle", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onQuickBankDeposit,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_deposit_button")
                    ) {
                        Icon(Icons.Filled.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Deposit", maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onQuickBankWithdraw,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_withdraw_button")
                    ) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Withdraw", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onQuickSyncAllWallets,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_sync_rpc_button")
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sync RPC", maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onQuickWriteECheck,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_echeck_button")
                    ) {
                        Icon(Icons.Filled.RequestQuote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Write eCheck", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onQuickRunPayroll,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_payroll_button")
                    ) {
                        Icon(Icons.Filled.WorkHistory, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Payroll / BackPay", maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenAccountingDiamond,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_diamond_ledger_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Diamond P&L", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onExportStatementPdf,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("cap_statement_pdf_button")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Statement PDF", maxLines = 1)
                    }
                }

                // Live Media, Markets, Endpoints & Multimedia Launchers
                Text(
                    text = "Live Media, Markets & Content Modules",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = onOpenMediaStudio,
                        label = { Text("Media3 & Streams") },
                        leadingIcon = { Icon(Icons.Filled.Podcasts, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = onOpenMarkets,
                        label = { Text("Live Markets & Mempool") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = onOpenServicesConnectors,
                        label = { Text("Endpoints & Bridges") },
                        leadingIcon = { Icon(Icons.Filled.Hub, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = onOpenSecurityProfiles,
                        label = { Text("KYC / Fraud / 2FA") },
                        leadingIcon = { Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                // Advanced Modules (Visible when user flips to Advanced Mode)
                if (accountingState.isAdvancedMode) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Advanced Modules, Compliance & Technical Endpoints",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AssistChip(
                                    onClick = onOpenAccountingDiamond,
                                    label = { Text("Chex / IRA Audit / GIIN") },
                                    leadingIcon = { Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                                AssistChip(
                                    onClick = onOpenCatalogDns,
                                    label = { Text("A–Z Chains & RDAP/DNS") },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                                AssistChip(
                                    onClick = onOpenServicesConnectors,
                                    label = { Text("CI/CD & Tunnels") },
                                    leadingIcon = { Icon(Icons.Filled.Hub, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                                AssistChip(
                                    onClick = onOpenSecurityProfiles,
                                    label = { Text("ISD Profiles & Cloner") },
                                    leadingIcon = { Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Data, Metadata, Artifacts & Assets Profitability Telemetry Card
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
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
                    Icon(
                        imageVector = Icons.Filled.AttachMoney,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Live Data, Metadata, Artifacts & Assets Profitability",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Market Feed: ${meta.topMarketAssetSummary} (Avg 24h: ${String.format(Locale.US, "%+.2f", meta.averageMarket24hChangePct)}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Vault Artifacts: ${meta.mediaArtifactsCount} (${meta.verifiedSha256ArtifactsCount} SHA-256 verified) · Endpoints: ${meta.connectedEndpointsCount} · Asset Classes: ${meta.assetClassesTracked} · Wallets: ${extensionState.walletAccounts.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MetricMiniCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}
