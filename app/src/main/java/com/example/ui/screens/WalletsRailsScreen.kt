package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AccountingCalculator
import com.example.domain.BalanceSweepCalculator
import com.example.domain.BankRailAccount
import com.example.domain.FinancialDirectoryCatalog
import com.example.domain.FraudProtectionConfig
import com.example.domain.InstitutionTemplate
import com.example.domain.PaymentLedgerEntry
import com.example.domain.RailOperationLog
import com.example.domain.ThirdPartyAppBridge
import com.example.domain.WalletAccount
import com.example.ui.AccountingUiState
import com.example.ui.BankRailFormState
import com.example.ui.ExtensionUiState
import com.example.ui.LedgerComposerState
import com.example.ui.WalletFormState
import com.example.ui.components.CapabilitiesHubCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletsRailsScreen(
    uiState: ExtensionUiState,
    accountingState: AccountingUiState,
    fraudConfig: FraudProtectionConfig,
    onToggleAdvancedMode: (Boolean) -> Unit,
    onToggleUncappedMax: (Boolean) -> Unit,
    onQuickWriteECheck: () -> Unit,
    onQuickRunPayroll: () -> Unit,
    onOpenAccountingDiamond: () -> Unit,
    onOpenMarkets: () -> Unit,
    onOpenMediaStudio: () -> Unit,
    onOpenServicesConnectors: () -> Unit,
    onOpenCatalogDns: () -> Unit,
    onGenerateWallet: () -> Unit,
    onOpenWalletForm: () -> Unit,
    onDismissWalletForm: () -> Unit,
    onUpdateWalletForm: ((WalletFormState) -> WalletFormState) -> Unit,
    onSaveWatchedWallet: () -> Unit,
    onSyncWalletBalance: (WalletAccount) -> Unit,
    onSyncAllWallets: () -> Unit,
    onDeleteWallet: (WalletAccount) -> Unit,
    onOpenBankRailForm: (InstitutionTemplate?) -> Unit,
    onDismissBankRailForm: () -> Unit,
    onUpdateBankRailForm: ((BankRailFormState) -> BankRailFormState) -> Unit,
    onSaveBankRail: () -> Unit,
    onSetPrimaryBankRail: (BankRailAccount) -> Unit,
    onDeleteBankRail: (BankRailAccount) -> Unit,
    onOpenRailAction: (BankRailAccount, String) -> Unit,
    onDismissRailAction: () -> Unit,
    onUpdateRailActionAmount: (String) -> Unit,
    onExecuteRailAction: (BankRailAccount, String, String) -> Unit,
    onSelectLedgerFilter: (String) -> Unit,
    onOpenLedgerComposer: () -> Unit,
    onOpenExternalTransfer: () -> Unit,
    onDismissLedgerComposer: () -> Unit,
    onUpdateLedgerComposer: ((LedgerComposerState) -> LedgerComposerState) -> Unit,
    onSaveLedgerDraft: () -> Unit,
    onSaveAndDispatchLedger: () -> Unit,
    onDispatchLedgerEntry: (PaymentLedgerEntry) -> Unit,
    onVerifyLedgerEntry: (PaymentLedgerEntry) -> Unit,
    onDeleteLedgerEntry: (PaymentLedgerEntry) -> Unit,
    onOpenMicroDeposit: (BankRailAccount) -> Unit,
    onDismissMicroDeposit: () -> Unit,
    onUpdateMicroDepositAmounts: (String, String) -> Unit,
    onInitiateMicroDeposit: (BankRailAccount) -> Unit,
    onVerifyMicroDeposit: () -> Unit,
    onExportStatementPdf: () -> Unit,
    onShareStatementPdf: () -> Unit,
    onOpenSecurityForms: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    val primaryBankRail = uiState.bankRails.firstOrNull { it.isPrimaryRail } ?: uiState.bankRails.firstOrNull()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CapabilitiesHubCard(
                    extensionState = uiState,
                    accountingState = accountingState,
                    onToggleAdvancedMode = onToggleAdvancedMode,
                    onToggleUncappedMax = onToggleUncappedMax,
                    onQuickZelleSend = onOpenExternalTransfer,
                    onQuickSyncAllWallets = onSyncAllWallets,
                    onQuickBankDeposit = {
                        if (primaryBankRail != null) {
                            onOpenRailAction(primaryBankRail, "DEPOSIT")
                        } else {
                            selectedSubTab = 1
                        }
                    },
                    onQuickBankWithdraw = {
                        if (primaryBankRail != null) {
                            onOpenRailAction(primaryBankRail, "WITHDRAW")
                        } else {
                            selectedSubTab = 1
                        }
                    },
                    onQuickWriteECheck = onQuickWriteECheck,
                    onQuickRunPayroll = onQuickRunPayroll,
                    onExportStatementPdf = onExportStatementPdf,
                    onOpenAccountingDiamond = onOpenAccountingDiamond,
                    onOpenMarkets = onOpenMarkets,
                    onOpenMediaStudio = onOpenMediaStudio,
                    onOpenServicesConnectors = onOpenServicesConnectors,
                    onOpenCatalogDns = onOpenCatalogDns,
                    onOpenSecurityProfiles = onOpenSecurityForms
                )
            }

            item {
                val tabs = listOf(
                    stringResource(R.string.wallets_tab_crypto),
                    stringResource(R.string.wallets_tab_rails),
                    stringResource(R.string.wallets_tab_ledger)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedSubTab == idx,
                            onClick = { selectedSubTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                            modifier = Modifier.testTag("wallets_subtab_$idx")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            if (selectedSubTab == 0) {
                if (accountingState.isAdvancedMode) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Live on-chain RPC queries for ETH, USDC, USDT, LINK & BTC. Transfers require hardware/KeyStore signing or configured Secrets credentials.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onGenerateWallet,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("generate_keystore_wallet_button")
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.wallets_generate_keystore), maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onOpenWalletForm,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("watch_address_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.wallets_watch_address), maxLines = 1)
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onSyncAllWallets,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("sync_all_wallets_button")
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sync All Token & Chain Balances (ETH / USDC / USDT / LINK / BTC)")
                    }
                }

                items(uiState.walletAccounts, key = { it.id }) { wallet ->
                    val usdValuation = accountingState.appwideBalances.walletUsdValuations[wallet.id] ?: 0.0
                    WalletAccountCard(
                        wallet = wallet,
                        liveUsdValuation = usdValuation,
                        isSyncing = wallet.id in uiState.syncingWalletIds,
                        onSync = { onSyncWalletBalance(wallet) },
                        onSendUri = {
                            val uri = when {
                                wallet.chainId.contains("bitcoin", ignoreCase = true) ->
                                    Uri.parse("bitcoin:${wallet.address}")
                                wallet.contractAddress.startsWith("0x", ignoreCase = true) ->
                                    Uri.parse("ethereum:${wallet.contractAddress}@${wallet.chainId}/transfer?address=${wallet.address}")
                                else ->
                                    Uri.parse("ethereum:${wallet.address}@${wallet.chainId}")
                            }
                            openWalletIntent(context, uri, onShowMessage)
                        },
                        onReceiveUri = {
                            shareWalletReceiveAddress(context, wallet, onShowMessage)
                        },
                        onDelete = { onDeleteWallet(wallet) }
                    )
                }

                item {
                    Text(
                        text = "WalletConnect & Third-Party App Bridges",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FinancialDirectoryCatalog.thirdPartyBridges.forEach { bridge ->
                            AssistChip(
                                onClick = { launchBridgeWithFallback(context, bridge, onShowMessage) },
                                label = { Text(bridge.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("bridge_chip_${bridge.name.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            } else if (selectedSubTab == 1) {
                item {
                    Text(
                        text = "Major Banks, Payroll & Exchanges",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FinancialDirectoryCatalog.institutionTemplates.forEach { template ->
                            AssistChip(
                                onClick = { onOpenBankRailForm(template) },
                                label = { Text(template.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalance,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { onOpenBankRailForm(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("add_custom_bank_rail_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.rails_add_custom))
                    }
                }
                item {
                    FilledTonalButton(
                        onClick = onOpenExternalTransfer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("open_zelle_transfer_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.rails_zelle_transfer))
                    }
                }

                items(uiState.bankRails, key = { it.id }) { rail ->
                    val recordedNet = accountingState.appwideBalances.railNetRecordedUsd[rail.institutionName] ?: 0.0
                    BankRailCard(
                        rail = rail,
                        recordedNetUsd = recordedNet,
                        maxCeilingDisplay = accountingState.appwideBalances.maxSingleTxCeilingDisplay,
                        isRunning = rail.id in uiState.runningRailIds,
                        onSetPrimary = { onSetPrimaryBankRail(rail) },
                        onDeposit = { onOpenRailAction(rail, "DEPOSIT") },
                        onWithdraw = { onOpenRailAction(rail, "WITHDRAW") },
                        onPayroll = { onOpenRailAction(rail, "PAYROLL") },
                        onVerifyMicroDeposit = { onOpenMicroDeposit(rail) },
                        onOpenPortal = { openWalletIntent(context, Uri.parse(rail.portalUrl), onShowMessage) },
                        onDelete = { onDeleteBankRail(rail) }
                    )
                }

                if (uiState.railLogs.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recent Rail Dispatch Logs",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(uiState.railLogs, key = { it.id }) { log ->
                        RailLogCard(log = log)
                    }
                }
            } else {
                item {
                    LedgerHeaderAndFilters(
                        selectedFilter = uiState.ledgerDirectionFilter,
                        totalCount = uiState.ledgerEntries.size,
                        onSelectFilter = onSelectLedgerFilter,
                        onOpenComposer = onOpenLedgerComposer,
                        onExportPdf = onExportStatementPdf,
                        onSharePdf = onShareStatementPdf
                    )
                }

                if (uiState.filteredLedgerEntries.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No ledger records in ${uiState.ledgerDirectionFilter}. Compose an Outbox payment draft or run a Bank/Payroll deposit/withdraw to generate SHA-256 Proof of Receipt entries.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(uiState.filteredLedgerEntries, key = { "ledger-${it.id}" }) { entry ->
                        LedgerEntryCard(
                            entry = entry,
                            isDispatching = entry.id in uiState.dispatchingLedgerIds,
                            verifiedState = uiState.verifiedLedgerResults[entry.id],
                            context = context,
                            onDispatch = { onDispatchLedgerEntry(entry) },
                            onVerify = { onVerifyLedgerEntry(entry) },
                            onDelete = { onDeleteLedgerEntry(entry) },
                            onShowMessage = onShowMessage
                        )
                    }
                }
            }
        }

        if (uiState.walletForm.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onDismissWalletForm,
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Watch Public Address", style = MaterialTheme.typography.titleLarge)
                    if (uiState.walletForm.errorText != null) {
                        Text(uiState.walletForm.errorText, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = uiState.walletForm.label,
                        onValueChange = { v -> onUpdateWalletForm { it.copy(label = v) } },
                        label = { Text("Wallet Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.walletForm.address,
                        onValueChange = { v -> onUpdateWalletForm { it.copy(address = v) } },
                        label = { Text("Public Address (0x... or bc1...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Token Asset Preset (Optional)", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FinancialDirectoryCatalog.coreTokenPresets.forEachIndexed { idx, preset ->
                            FilterChip(
                                selected = uiState.walletForm.selectedTokenPresetIndex == idx,
                                onClick = {
                                    onUpdateWalletForm {
                                        val next = if (it.selectedTokenPresetIndex == idx) -1 else idx
                                        it.copy(selectedTokenPresetIndex = next)
                                    }
                                },
                                label = { Text("${preset.symbol} · ${preset.networkName}") }
                            )
                        }
                    }
                    if (uiState.walletForm.selectedTokenPresetIndex < 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.chainSpecs.take(12).forEachIndexed { idx, chain ->
                                FilterChip(
                                    selected = uiState.walletForm.selectedChainIndex == idx,
                                    onClick = { onUpdateWalletForm { it.copy(selectedChainIndex = idx) } },
                                    label = { Text("${chain.name} (${chain.symbol})") }
                                )
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismissWalletForm, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = onSaveWatchedWallet, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Text("Save Wallet")
                        }
                    }
                }
            }
        }

        if (uiState.bankRailForm.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onDismissBankRailForm,
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Link Bank, Payroll or Exchange Rail", style = MaterialTheme.typography.titleLarge)
                    if (uiState.bankRailForm.errorText != null) {
                        Text(uiState.bankRailForm.errorText, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = uiState.bankRailForm.institutionName,
                        onValueChange = { v -> onUpdateBankRailForm { it.copy(institutionName = v) } },
                        label = { Text("Institution / Provider") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Zelle Transfer", "Bank ACH", "Payroll Direct", "Plaid Link", "Stripe Rail", "Exchange Bridge").forEach { kind ->
                            FilterChip(
                                selected = uiState.bankRailForm.railType == kind,
                                onClick = { onUpdateBankRailForm { it.copy(railType = kind) } },
                                label = { Text(kind) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = uiState.bankRailForm.accountMask,
                            onValueChange = { v -> onUpdateBankRailForm { it.copy(accountMask = v) } },
                            label = { Text("Acct Last 4") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = uiState.bankRailForm.routingCode,
                            onValueChange = { v -> onUpdateBankRailForm { it.copy(routingCode = v) } },
                            label = { Text("Routing / Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = uiState.bankRailForm.endpointUrl,
                        onValueChange = { v -> onUpdateBankRailForm { it.copy(endpointUrl = v) } },
                        label = { Text("Live API / Webhook Endpoint") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.bankRailForm.portalUrl,
                        onValueChange = { v -> onUpdateBankRailForm { it.copy(portalUrl = v) } },
                        label = { Text("Official Portal URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismissBankRailForm, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = onSaveBankRail, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Text("Link Rail")
                        }
                    }
                }
            }
        }

        val activeDialogRail = uiState.railActionDialog.rail
        if (activeDialogRail != null) {
            AlertDialog(
                onDismissRequest = onDismissRailAction,
                title = { Text("${uiState.railActionDialog.operationType} · ${activeDialogRail.institutionName}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Dispatches a live HTTPS request to ${activeDialogRail.endpointUrl} using configured Secrets/webhook payload.")
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = uiState.railActionDialog.amountUsd,
                                onValueChange = onUpdateRailActionAmount,
                                label = { Text("Amount (USD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = {
                                    val maxAmt = BalanceSweepCalculator.resolveMaxAmountInput(
                                        currency = "USD",
                                        snapshot = accountingState.appwideBalances,
                                        wallets = uiState.walletAccounts,
                                        fraudConfig = fraudConfig
                                    )
                                    onUpdateRailActionAmount(maxAmt)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("rail_dialog_max_button")
                            ) {
                                Text("MAX", maxLines = 1)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        onExecuteRailAction(
                            activeDialogRail,
                            uiState.railActionDialog.operationType,
                            uiState.railActionDialog.amountUsd
                        )
                    }) {
                        Text("Execute Live Request")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissRailAction) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        val microRail = uiState.microDepositDialog.rail
        if (microRail != null) {
            AlertDialog(
                onDismissRequest = onDismissMicroDeposit,
                title = { Text("Verify Bank · ${microRail.institutionName}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Confirm ownership of ••••${microRail.accountMask} (${microRail.routingCode}) using two small micro-deposit amounts.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (microRail.microDepositNote.isNotBlank() && microRail.verificationStatus == "PENDING_MICRO_DEPOSIT") {
                            Text(
                                text = "Challenge amounts: ${microRail.microDepositNote.replace("|", " & ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (uiState.microDepositDialog.errorText != null) {
                            Text(uiState.microDepositDialog.errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(
                            onClick = { onInitiateMicroDeposit(microRail) },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("initiate_micro_deposit_button")
                        ) {
                            Text("Send / Refresh 2 Small Deposit Challenge")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.microDepositDialog.cent1,
                                onValueChange = { c1 -> onUpdateMicroDepositAmounts(c1, uiState.microDepositDialog.cent2) },
                                label = { Text("Deposit 1 ($)") },
                                placeholder = { Text("0.18") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("micro_deposit_1_input")
                            )
                            OutlinedTextField(
                                value = uiState.microDepositDialog.cent2,
                                onValueChange = { c2 -> onUpdateMicroDepositAmounts(uiState.microDepositDialog.cent1, c2) },
                                label = { Text("Deposit 2 ($)") },
                                placeholder = { Text("0.28") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("micro_deposit_2_input")
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onVerifyMicroDeposit,
                        modifier = Modifier.testTag("confirm_micro_deposit_button")
                    ) {
                        Text("Verify Bank")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissMicroDeposit) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        if (uiState.ledgerComposer.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = onDismissLedgerComposer,
                sheetState = sheetState
            ) {
                LedgerComposerSheetContent(
                    form = uiState.ledgerComposer,
                    maxAmountResolver = { currency ->
                        BalanceSweepCalculator.resolveMaxAmountInput(
                            currency = currency,
                            snapshot = accountingState.appwideBalances,
                            wallets = uiState.walletAccounts,
                            fraudConfig = fraudConfig
                        )
                    },
                    onUpdateForm = onUpdateLedgerComposer,
                    onCancel = onDismissLedgerComposer,
                    onSave = onSaveLedgerDraft,
                    onSaveAndDispatch = onSaveAndDispatchLedger,
                    onShowMessage = onShowMessage
                )
            }
        }
    }
}

@Composable
private fun WalletAccountCard(
    wallet: WalletAccount,
    liveUsdValuation: Double,
    isSyncing: Boolean,
    onSync: () -> Unit,
    onSendUri: () -> Unit,
    onReceiveUri: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wallet_card_${wallet.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(wallet.label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${wallet.networkName} (Chain ${wallet.chainId})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (wallet.isLocalKeyProtected) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Text(
                        text = if (wallet.isLocalKeyProtected) "KEYSTORE" else "WATCH",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (wallet.isLocalKeyProtected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete wallet")
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = wallet.address,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (wallet.contractAddress.isNotBlank()) {
                        Text(
                            text = "Contract (${wallet.nativeSymbol}): ${wallet.contractAddress}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Balance: ${wallet.lastKnownBalance}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Max Available Valuation: ${AccountingCalculator.formatUsd(liveUsdValuation)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalButton(
                    onClick = onSync,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text("Sync", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onReceiveUri,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("receive_wallet_${wallet.id}")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Receive", maxLines = 1)
                }
                Button(
                    onClick = onSendUri,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Send", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun BankRailCard(
    rail: BankRailAccount,
    recordedNetUsd: Double,
    maxCeilingDisplay: String,
    isRunning: Boolean,
    onSetPrimary: () -> Unit,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onPayroll: () -> Unit,
    onVerifyMicroDeposit: () -> Unit,
    onOpenPortal: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(
            if (rail.isPrimaryRail) 1.5.dp else 1.dp,
            if (rail.isPrimaryRail) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bank_rail_card_${rail.id}")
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (rail.isPrimaryRail) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "MAIN RAIL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (rail.verificationStatus == "VERIFIED") {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Text(
                                text = rail.verificationStatus.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rail.verificationStatus == "VERIFIED") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(rail.institutionName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${rail.railType} · ••••${rail.accountMask} (${rail.routingCode})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (!rail.isPrimaryRail) {
                    TextButton(
                        onClick = onSetPrimary,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Set Main")
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete rail")
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(rail.endpointUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = "Recorded Net: ${AccountingCalculator.formatUsd(recordedNetUsd, showPlus = true)}  ·  Max Ceiling: $maxCeilingDisplay",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text("Status: ${rail.lastStatus}", style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onDeposit,
                    enabled = !isRunning,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Text("Deposit", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onWithdraw,
                    enabled = !isRunning,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Text("Withdraw", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onPayroll,
                    enabled = !isRunning,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Text("Pay", maxLines = 1)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onVerifyMicroDeposit,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("verify_micro_deposit_button_${rail.id}")
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (rail.verificationStatus == "VERIFIED") "Verified" else "Verify Deposits",
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onOpenPortal,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Portal", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun RailLogCard(log: RailOperationLog) {
    val timeText = SimpleDateFormat("MMM d · HH:mm:ss", Locale.getDefault()).format(Date(log.timestampMillis))
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Text("${log.institutionName} · ${log.operationType} ($${log.amountUsd})", style = MaterialTheme.typography.labelLarge)
                }
                Text(timeText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(log.responseSummary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun openWalletIntent(context: Context, uri: Uri, onMessage: (String) -> Unit) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        onMessage("No external wallet or browser app installed for $uri")
    } catch (_: Exception) {
        onMessage("Unable to open $uri")
    }
}

private fun launchBridgeWithFallback(
    context: Context,
    bridge: ThirdPartyAppBridge,
    onMessage: (String) -> Unit
) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(bridge.deepLinkUri)))
    } catch (_: ActivityNotFoundException) {
        openWalletIntent(context, Uri.parse(bridge.fallbackWebUrl), onMessage)
    } catch (_: Exception) {
        openWalletIntent(context, Uri.parse(bridge.fallbackWebUrl), onMessage)
    }
}

private fun shareWalletReceiveAddress(
    context: Context,
    wallet: WalletAccount,
    onMessage: (String) -> Unit
) {
    val receiveUri = when {
        wallet.chainId.contains("bitcoin", ignoreCase = true) ->
            "bitcoin:${wallet.address}"
        wallet.contractAddress.startsWith("0x", ignoreCase = true) ->
            "ethereum:${wallet.contractAddress}@${wallet.chainId}/transfer?address=${wallet.address}"
        else ->
            "ethereum:${wallet.address}@${wallet.chainId}"
    }
    val payload = buildString {
        appendLine("ISD Extension · Receive ${wallet.nativeSymbol}")
        appendLine("Account: ${wallet.label}")
        appendLine("Network: ${wallet.networkName} (Chain ${wallet.chainId})")
        appendLine("Address: ${wallet.address}")
        if (wallet.contractAddress.isNotBlank()) {
            appendLine("Token Contract: ${wallet.contractAddress}")
        }
        appendLine("Payment URI: $receiveUri")
    }
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Receive ${wallet.nativeSymbol} (${wallet.networkName})")
            putExtra(Intent.EXTRA_TEXT, payload)
        }
        context.startActivity(Intent.createChooser(intent, "Share Receive Address & URI"))
    } catch (_: Exception) {
        onMessage("Unable to open receive share sheet")
    }
}
