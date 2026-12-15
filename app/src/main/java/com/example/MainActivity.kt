package com.example

import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.AccountingViewModel
import com.example.ui.ExtensionViewModel
import com.example.ui.GovernanceViewModel
import com.example.ui.MediaViewModel
import com.example.ui.screens.AccountingDiamondScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.MarketsScreen
import com.example.ui.screens.MediaStudioScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.WalletsRailsScreen
import com.example.ui.theme.ISDExtensionTheme

const val ROUTE_SERVICES = "services"
const val ROUTE_WALLETS = "wallets"
const val ROUTE_ACCOUNTING = "accounting"
const val ROUTE_MARKETS = "markets"
const val ROUTE_MEDIA = "media"
const val ROUTE_CATALOG = "catalog"
const val ROUTE_PROFILES = "profiles"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    NavDestination(
        route = ROUTE_WALLETS,
        labelRes = R.string.nav_wallets,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_tab_wallets"
    ),
    NavDestination(
        route = ROUTE_ACCOUNTING,
        labelRes = R.string.nav_accounting,
        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
        testTag = "nav_tab_accounting"
    ),
    NavDestination(
        route = ROUTE_MARKETS,
        labelRes = R.string.nav_markets,
        selectedIcon = Icons.AutoMirrored.Filled.ShowChart,
        unselectedIcon = Icons.AutoMirrored.Outlined.ShowChart,
        testTag = "nav_tab_markets"
    ),
    NavDestination(
        route = ROUTE_MEDIA,
        labelRes = R.string.nav_media,
        selectedIcon = Icons.Filled.Podcasts,
        unselectedIcon = Icons.Outlined.Podcasts,
        testTag = "nav_tab_media"
    ),
    NavDestination(
        route = ROUTE_SERVICES,
        labelRes = R.string.nav_services,
        selectedIcon = Icons.Filled.Hub,
        unselectedIcon = Icons.Outlined.Hub,
        testTag = "nav_tab_services"
    ),
    NavDestination(
        route = ROUTE_CATALOG,
        labelRes = R.string.nav_catalog,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_tab_catalog"
    ),
    NavDestination(
        route = ROUTE_PROFILES,
        labelRes = R.string.nav_profiles,
        selectedIcon = Icons.Filled.AccountTree,
        unselectedIcon = Icons.Outlined.AccountTree,
        testTag = "nav_tab_profiles"
    )
)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ISDExtensionTheme {
                IsdExtensionApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsdExtensionApp(
    viewModel: ExtensionViewModel = viewModel(),
    mediaViewModel: MediaViewModel = viewModel(),
    governanceViewModel: GovernanceViewModel = viewModel(),
    accountingViewModel: AccountingViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val mediaUiState by mediaViewModel.uiState.collectAsStateWithLifecycle()
    val governanceUiState by governanceViewModel.uiState.collectAsStateWithLifecycle()
    val accountingUiState by accountingViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_WALLETS
    val snackbarHostState = remember { SnackbarHostState() }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { targetUri ->
        if (targetUri != null) {
            governanceViewModel.exportStatementPdfToUri(targetUri, uiState, accountingUiState)
        }
    }

    LaunchedEffect(uiState.marketTickers, uiState.walletAccounts, uiState.ledgerEntries, governanceUiState.fraudConfig) {
        accountingViewModel.updateAppwideInputs(
            tickers = uiState.marketTickers,
            wallets = uiState.walletAccounts,
            ledgerEntries = uiState.ledgerEntries,
            fraudConfig = governanceUiState.fraudConfig
        )
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(mediaUiState.statusMessage) {
        val message = mediaUiState.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            mediaViewModel.consumeStatus()
        }
    }

    LaunchedEffect(governanceUiState.statusMessage) {
        val message = governanceUiState.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            governanceViewModel.consumeStatus()
        }
    }

    LaunchedEffect(accountingUiState.statusMessage) {
        val message = accountingUiState.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            accountingViewModel.consumeStatus()
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!useRail) {
                    TopAppBar(
                        title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        actions = {
                            FilterChip(
                                selected = accountingUiState.isAdvancedMode,
                                onClick = { accountingViewModel.setAdvancedMode(!accountingUiState.isAdvancedMode) },
                                label = { Text(if (accountingUiState.isAdvancedMode) "Advanced" else "Basic") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
                                        contentDescription = "Toggle Basic or Advanced workspace"
                                    )
                                },
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .testTag("topbar_mode_toggle")
                            )
                            if (accountingUiState.isAdvancedMode) {
                                TextButton(
                                    onClick = { navigateTo(ROUTE_PROFILES) },
                                    modifier = Modifier.testTag("topbar_profiles_button")
                                ) {
                                    Icon(
                                        imageVector = if (currentRoute == ROUTE_PROFILES) Icons.Filled.AccountTree else Icons.Outlined.AccountTree,
                                        contentDescription = stringResource(R.string.nav_profiles)
                                    )
                                    Text(
                                        text = " Config",
                                        color = if (currentRoute == ROUTE_PROFILES) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    )
                }
            },
            floatingActionButton = {
                if (currentRoute == ROUTE_SERVICES && accountingUiState.isAdvancedMode) {
                    FloatingActionButton(
                        onClick = viewModel::openAddServiceForm,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_service_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.services_add_cd)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations
                            .filter { it.route != ROUTE_PROFILES && it.route != ROUTE_CATALOG }
                            .forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(Modifier.weight(1f))
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_WALLETS,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        composable(ROUTE_SERVICES) {
                            ServicesScreen(
                                uiState = uiState,
                                isAdvancedMode = accountingUiState.isAdvancedMode,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onProtocolSelected = viewModel::selectProtocol,
                                onLinkAllConnectors = viewModel::linkAllConnectors,
                                onToggleServiceLink = viewModel::toggleServiceLink,
                                onNavigateToProfiles = { navigateTo(ROUTE_PROFILES) },
                                onBuildLinkedUri = viewModel::buildLinkedUri,
                                onOpenAddForm = viewModel::openAddServiceForm,
                                onDismissAddForm = viewModel::dismissAddServiceForm,
                                onFormNameChange = viewModel::updateFormName,
                                onFormDescriptionChange = viewModel::updateFormDescription,
                                onFormEndpointChange = viewModel::updateFormEndpoint,
                                onFormProtocolsChange = viewModel::updateFormProtocols,
                                onSubmitAddForm = viewModel::submitNewService,
                                onProbeEndpoint = viewModel::probeServiceEndpoint,
                                onDeleteService = viewModel::deleteService,
                                onOpenPipelineForm = viewModel::openPipelineForm,
                                onDismissPipelineForm = viewModel::dismissPipelineForm,
                                onUpdatePipelineForm = viewModel::updatePipelineForm,
                                onSavePipeline = viewModel::savePipeline,
                                onRunPipeline = viewModel::runPipeline,
                                onDeletePipeline = viewModel::deletePipeline,
                                onShowMessage = viewModel::showMessage
                            )
                        }
                        composable(ROUTE_WALLETS) {
                            WalletsRailsScreen(
                                uiState = uiState,
                                accountingState = accountingUiState,
                                fraudConfig = governanceUiState.fraudConfig,
                                onToggleAdvancedMode = accountingViewModel::setAdvancedMode,
                                onToggleUncappedMax = governanceViewModel::enableUncappedMaxBalances,
                                onQuickWriteECheck = {
                                    accountingViewModel.openECheckForm()
                                    navigateTo(ROUTE_ACCOUNTING)
                                },
                                onQuickRunPayroll = {
                                    accountingViewModel.openPayrollForm(isBackPay = false)
                                    navigateTo(ROUTE_ACCOUNTING)
                                },
                                onOpenAccountingDiamond = { navigateTo(ROUTE_ACCOUNTING) },
                                onOpenMarkets = { navigateTo(ROUTE_MARKETS) },
                                onOpenMediaStudio = { navigateTo(ROUTE_MEDIA) },
                                onOpenServicesConnectors = { navigateTo(ROUTE_SERVICES) },
                                onOpenCatalogDns = { navigateTo(ROUTE_CATALOG) },
                                onGenerateWallet = viewModel::generateLocalProtectedWallet,
                                onOpenWalletForm = viewModel::openWalletForm,
                                onDismissWalletForm = viewModel::dismissWalletForm,
                                onUpdateWalletForm = viewModel::updateWalletForm,
                                onSaveWatchedWallet = viewModel::saveWatchedWallet,
                                onSyncWalletBalance = viewModel::syncWalletBalance,
                                onSyncAllWallets = viewModel::syncAllWallets,
                                onDeleteWallet = viewModel::deleteWalletAccount,
                                onOpenBankRailForm = viewModel::openBankRailForm,
                                onDismissBankRailForm = viewModel::dismissBankRailForm,
                                onUpdateBankRailForm = viewModel::updateBankRailForm,
                                onSaveBankRail = viewModel::saveBankRail,
                                onSetPrimaryBankRail = viewModel::setPrimaryBankRail,
                                onDeleteBankRail = viewModel::deleteBankRail,
                                onOpenRailAction = viewModel::openRailActionDialog,
                                onDismissRailAction = viewModel::dismissRailActionDialog,
                                onUpdateRailActionAmount = viewModel::updateRailActionAmount,
                                onExecuteRailAction = { rail, op, amt ->
                                    viewModel.executeRailAction(
                                        rail = rail,
                                        operationType = op,
                                        amountUsd = amt,
                                        fraudConfig = governanceUiState.fraudConfig,
                                        twoFactorConfig = governanceUiState.twoFactorConfig
                                    )
                                },
                                onSelectLedgerFilter = viewModel::setLedgerDirectionFilter,
                                onOpenLedgerComposer = { viewModel.openLedgerComposer() },
                                onOpenExternalTransfer = {
                                    viewModel.openLedgerComposer(
                                        defaultDirection = "OUTBOX",
                                        defaultRail = "Zelle",
                                        defaultEndpoint = "https://www.zellepay.com"
                                    )
                                },
                                onDismissLedgerComposer = viewModel::dismissLedgerComposer,
                                onUpdateLedgerComposer = viewModel::updateLedgerComposer,
                                onSaveLedgerDraft = viewModel::saveLedgerDraft,
                                onSaveAndDispatchLedger = {
                                    viewModel.sendOrReceiveLiveNow(
                                        fraudConfig = governanceUiState.fraudConfig,
                                        twoFactorConfig = governanceUiState.twoFactorConfig
                                    )
                                },
                                onDispatchLedgerEntry = viewModel::dispatchLedgerEntry,
                                onVerifyLedgerEntry = viewModel::verifyLedgerEntry,
                                onDeleteLedgerEntry = viewModel::deleteLedgerEntry,
                                onOpenMicroDeposit = viewModel::openMicroDepositDialog,
                                onDismissMicroDeposit = viewModel::dismissMicroDepositDialog,
                                onUpdateMicroDepositAmounts = viewModel::updateMicroDepositAmounts,
                                onInitiateMicroDeposit = viewModel::initiateMicroDepositChallenge,
                                onVerifyMicroDeposit = viewModel::submitMicroDepositVerification,
                                onExportStatementPdf = {
                                    val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmm", java.util.Locale.US)
                                        .format(java.util.Date())
                                    pdfExportLauncher.launch("ISD_Statement_$stamp.pdf")
                                },
                                onShareStatementPdf = {
                                    governanceViewModel.shareStatementPdf(uiState, accountingUiState) { intent ->
                                        runCatching { context.startActivity(intent) }
                                            .onFailure { viewModel.showMessage("No PDF viewer or share app found") }
                                    }
                                },
                                onOpenSecurityForms = { navigateTo(ROUTE_PROFILES) },
                                onShowMessage = viewModel::showMessage
                            )
                        }
                        composable(ROUTE_ACCOUNTING) {
                            AccountingDiamondScreen(
                                uiState = accountingUiState,
                                onSelectCategoryFilter = accountingViewModel::selectCategoryFilter,
                                onSelectComplianceKindFilter = accountingViewModel::selectComplianceKindFilter,
                                onOpenEntryForm = accountingViewModel::openEntryForm,
                                onDismissEntryForm = accountingViewModel::dismissEntryForm,
                                onUpdateEntryForm = accountingViewModel::updateEntryForm,
                                onSubmitEntry = accountingViewModel::submitAccountingEntry,
                                onOpenECheckForm = accountingViewModel::openECheckForm,
                                onDismissECheckForm = accountingViewModel::dismissECheckForm,
                                onUpdateECheckForm = accountingViewModel::updateECheckForm,
                                onSubmitECheck = accountingViewModel::submitECheck,
                                onOpenPayrollForm = accountingViewModel::openPayrollForm,
                                onDismissPayrollForm = accountingViewModel::dismissPayrollForm,
                                onUpdatePayrollForm = accountingViewModel::updatePayrollForm,
                                onSubmitPayroll = accountingViewModel::submitPayrollRun,
                                onOpenComplianceForm = accountingViewModel::openComplianceForm,
                                onDismissComplianceForm = accountingViewModel::dismissComplianceForm,
                                onUpdateComplianceForm = accountingViewModel::updateComplianceForm,
                                onSaveCompliance = accountingViewModel::saveComplianceRecord,
                                onDeleteAccountingEntry = accountingViewModel::deleteAccountingEntry,
                                onDeleteComplianceRecord = accountingViewModel::deleteComplianceRecord,
                                onExportStatementPdf = {
                                    val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmm", java.util.Locale.US)
                                        .format(java.util.Date())
                                    pdfExportLauncher.launch("ISD_Statement_$stamp.pdf")
                                }
                            )
                        }
                        composable(ROUTE_MARKETS) {
                            MarketsScreen(
                                uiState = uiState,
                                governanceState = governanceUiState,
                                syncedCryptoTotalUsd = accountingUiState.appwideBalances.totalSyncedCryptoUsd,
                                maxCeilingDisplay = accountingUiState.appwideBalances.maxSingleTxCeilingDisplay,
                                onSearchQueryChange = viewModel::updateMarketsSearchQuery,
                                onRefreshMarkets = viewModel::refreshMarkets,
                                onRefreshMempool = viewModel::refreshBitcoinMempool,
                                onRefreshTreasury = governanceViewModel::refreshTreasuryRates,
                                onToggleLiveStream = viewModel::toggleLiveStream,
                                onQueryChainTelemetry = viewModel::queryChainTelemetry
                            )
                        }
                        composable(ROUTE_MEDIA) {
                            MediaStudioScreen(
                                uiState = mediaUiState,
                                onSelectStream = mediaViewModel::selectStreamForPlayback,
                                onTelemetryUpdate = mediaViewModel::updatePlayerTelemetry,
                                onDeleteMediaAsset = mediaViewModel::deleteMediaAsset,
                                onOpenStreamForm = mediaViewModel::openStreamForm,
                                onDismissStreamForm = mediaViewModel::dismissStreamForm,
                                onUpdateStreamForm = mediaViewModel::updateStreamForm,
                                onSaveCustomStream = mediaViewModel::saveCustomStream,
                                onRefreshFeeds = mediaViewModel::refreshAllFeeds,
                                onToggleLiveSync = mediaViewModel::toggleLiveContentAutoSync,
                                onSearchQueryChange = mediaViewModel::updateSearchQuery,
                                onSelectCategory = mediaViewModel::selectCategory,
                                onSelectArticle = mediaViewModel::selectArticle,
                                onPlayArticleEnclosure = mediaViewModel::playArticleEnclosure,
                                onOpenFeedForm = mediaViewModel::openFeedForm,
                                onDismissFeedForm = mediaViewModel::dismissFeedForm,
                                onUpdateFeedForm = mediaViewModel::updateFeedForm,
                                onSaveFeedSource = mediaViewModel::saveContentFeed,
                                onDeleteFeedSource = mediaViewModel::deleteContentFeed,
                                onAttachVisualMedia = mediaViewModel::attachVisualMedia,
                                onAttachDocumentOrMedia = mediaViewModel::attachDocumentOrAudioVideo,
                                onAttachDirectoryTree = mediaViewModel::attachDirectoryTree,
                                onInspectAsset = mediaViewModel::inspectAsset,
                                onShowMessage = mediaViewModel::showStatus
                            )
                        }
                        composable(ROUTE_CATALOG) {
                            CatalogScreen(
                                uiState = uiState,
                                governanceState = governanceUiState,
                                onSearchQueryChange = viewModel::updateCatalogSearchQuery,
                                onDnsDomainChange = governanceViewModel::updateDnsDomain,
                                onLookupDomain = governanceViewModel::lookupDomain,
                                onOpenChainEditor = viewModel::openChainEditor,
                                onDismissChainEditor = viewModel::dismissChainEditor,
                                onUpdateChainEditor = viewModel::updateChainEditor,
                                onSaveChainSpec = viewModel::saveChainSpec,
                                onDeleteChainSpec = viewModel::deleteChainSpec,
                                onAddChainConnector = viewModel::addChainAsConnector,
                                onShowMessage = viewModel::showMessage
                            )
                        }
                        composable(ROUTE_PROFILES) {
                            ProfilesScreen(
                                profiles = uiState.profiles,
                                activeProfileId = uiState.activeProfileId,
                                services = uiState.services,
                                governanceState = governanceUiState,
                                onUpdateKyc = governanceViewModel::updateKycField,
                                onSubmitKyc = governanceViewModel::submitKycProfile,
                                onUpdateFraud = governanceViewModel::updateFraudConfig,
                                onSaveFraud = governanceViewModel::saveFraudConfigExplicit,
                                onGenerateTotpSecret = governanceViewModel::generateNewTotpSecret,
                                onUpdateTotpInput = governanceViewModel::updateTotpInput,
                                onVerifyTotp = governanceViewModel::verifyAndEnableTotp,
                                onToggleBiometric = governanceViewModel::toggleBiometricLock,
                                onSelectLoginMethod = governanceViewModel::setPreferredLoginMethod,
                                onBiometricVerified = governanceViewModel::mark2FaVerifiedNow,
                                onSetActiveProfile = viewModel::setActiveProfile,
                                onCloneProfile = viewModel::cloneProfile,
                                onDeleteClone = viewModel::deleteClone,
                                onLinkAllToProfile = { profile ->
                                    viewModel.setActiveProfile(profile)
                                    viewModel.linkAllConnectors()
                                    navigateTo(ROUTE_SERVICES)
                                },
                                onViewConnectors = { navigateTo(ROUTE_SERVICES) },
                                onVerifyHubConnectors = {
                                    viewModel.linkAllConnectors()
                                    navigateTo(ROUTE_SERVICES)
                                },
                                onShowMessage = viewModel::showMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
