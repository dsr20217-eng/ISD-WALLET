package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DraftMemoryStore
import com.example.data.ExtensionRepository
import com.example.data.LocalWalletKeyManager
import com.example.domain.BankRailAccount
import com.example.domain.BitcoinMempoolSnapshot
import com.example.domain.ChainSpec
import com.example.domain.EndpointProbeState
import com.example.domain.FinancialDirectoryCatalog
import com.example.domain.FraudProtectionConfig
import com.example.domain.InstitutionTemplate
import com.example.domain.MarketAssetTicker
import com.example.domain.PaymentLedgerEntry
import com.example.domain.PipelineEntry
import com.example.domain.ProofOfReceiptHasher
import com.example.domain.RailOperationLog
import com.example.domain.RpcChainTelemetry
import com.example.domain.SecurityVerificationEngine
import com.example.domain.TransferPolicyDecision
import com.example.domain.TwoFactorConfig
import com.example.domain.UsdMetadataValidator
import com.example.domain.UsdService
import com.example.domain.UsdValidationResult
import com.example.domain.WalletAccount
import com.example.domain.WalletConfigProfile
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AddServiceFormState(
    val isOpen: Boolean = false,
    val name: String = "",
    val description: String = "",
    val endpoint: String = "",
    val protocols: String = "Genisis-Hub, HTTPS, USD-v1",
    val nameError: String? = null,
    val descriptionError: String? = null,
    val endpointError: String? = null,
    val summaryError: String? = null
)

data class ChainEditorState(
    val isOpen: Boolean = false,
    val editingId: Long = 0L,
    val name: String = "",
    val symbol: String = "",
    val chainId: String = "",
    val family: String = "EVM L1",
    val rpcUrl: String = "",
    val explorerUrl: String = "",
    val notes: String = "",
    val errorText: String? = null
)

data class WalletFormState(
    val isOpen: Boolean = false,
    val label: String = "",
    val address: String = "",
    val selectedChainIndex: Int = 0,
    val selectedTokenPresetIndex: Int = -1,
    val errorText: String? = null
)

data class BankRailFormState(
    val isOpen: Boolean = false,
    val institutionName: String = "",
    val railType: String = "Bank ACH",
    val accountLabel: String = "Operating Account",
    val accountMask: String = "",
    val routingCode: String = "",
    val endpointUrl: String = "",
    val portalUrl: String = "",
    val errorText: String? = null
)

data class RailActionDialogState(
    val rail: BankRailAccount? = null,
    val operationType: String = "DEPOSIT",
    val amountUsd: String = "100.00"
)

data class MicroDepositDialogState(
    val rail: BankRailAccount? = null,
    val cent1: String = "",
    val cent2: String = "",
    val errorText: String? = null
)

data class PipelineFormState(
    val isOpen: Boolean = false,
    val name: String = "",
    val pipelineType: String = "CD_WEBHOOK",
    val targetUrl: String = "",
    val branchOrEnv: String = "main",
    val errorText: String? = null
)

data class LedgerComposerState(
    val isOpen: Boolean = false,
    val direction: String = "OUTBOX",
    val railOrNetwork: String = "Zelle",
    val counterparty: String = "",
    val amount: String = "100.00",
    val currency: String = "USD",
    val skuCode: String = "SKU-ISD-001",
    val endpointUrl: String = "https://www.zellepay.com",
    val errorText: String? = null
)

data class ExtensionUiState(
    val services: List<UsdService> = emptyList(),
    val filteredServices: List<UsdService> = emptyList(),
    val availableProtocols: List<String> = emptyList(),
    val selectedProtocol: String? = null,
    val searchQuery: String = "",
    val probeStates: Map<Long, EndpointProbeState> = emptyMap(),
    val profiles: List<WalletConfigProfile> = emptyList(),
    val activeProfileId: String = "isd-universal-primary",
    val isLinkingAll: Boolean = false,
    val addForm: AddServiceFormState = AddServiceFormState(),
    val chainSpecs: List<ChainSpec> = emptyList(),
    val catalogSearchQuery: String = "",
    val chainEditor: ChainEditorState = ChainEditorState(),
    val walletAccounts: List<WalletAccount> = emptyList(),
    val syncingWalletIds: Set<Long> = emptySet(),
    val walletForm: WalletFormState = WalletFormState(),
    val bankRails: List<BankRailAccount> = emptyList(),
    val railLogs: List<RailOperationLog> = emptyList(),
    val runningRailIds: Set<Long> = emptySet(),
    val bankRailForm: BankRailFormState = BankRailFormState(),
    val railActionDialog: RailActionDialogState = RailActionDialogState(),
    val microDepositDialog: MicroDepositDialogState = MicroDepositDialogState(),
    val marketTickers: List<MarketAssetTicker> = emptyList(),
    val isMarketsLoading: Boolean = false,
    val marketsError: String? = null,
    val marketsSearchQuery: String = "",
    val isLiveStreamEnabled: Boolean = true,
    val lastLiveTickMillis: Long = 0L,
    val selectedTelemetryChain: ChainSpec? = null,
    val rpcTelemetry: RpcChainTelemetry? = null,
    val isTelemetryLoading: Boolean = false,
    val bitcoinMempool: BitcoinMempoolSnapshot? = null,
    val isMempoolLoading: Boolean = false,
    val pipelines: List<PipelineEntry> = emptyList(),
    val runningPipelineIds: Set<Long> = emptySet(),
    val pipelineForm: PipelineFormState = PipelineFormState(),
    val ledgerEntries: List<PaymentLedgerEntry> = emptyList(),
    val ledgerDirectionFilter: String = "ALL",
    val dispatchingLedgerIds: Set<Long> = emptySet(),
    val verifiedLedgerResults: Map<Long, Boolean> = emptyMap(),
    val ledgerComposer: LedgerComposerState = LedgerComposerState(),
    val snackbarMessage: String? = null
) {
    val activeProfile: WalletConfigProfile?
        get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()

    val linkedServicesCount: Int
        get() = services.count { it.linkedProfileId == activeProfile?.id }

    val filteredChainSpecs: List<ChainSpec>
        get() {
            val q = catalogSearchQuery.trim().lowercase()
            if (q.isEmpty()) return chainSpecs
            return chainSpecs.filter {
                it.name.lowercase().contains(q) ||
                    it.symbol.lowercase().contains(q) ||
                    it.chainId.lowercase().contains(q) ||
                    it.family.lowercase().contains(q)
            }
        }

    val filteredMarkets: List<MarketAssetTicker>
        get() {
            val q = marketsSearchQuery.trim().lowercase()
            if (q.isEmpty()) return marketTickers
            return marketTickers.filter {
                it.name.lowercase().contains(q) || it.symbol.lowercase().contains(q)
            }
        }

    val filteredLedgerEntries: List<PaymentLedgerEntry>
        get() = when (ledgerDirectionFilter) {
            "OUTBOX", "INBOX" -> ledgerEntries.filter { it.direction == ledgerDirectionFilter }
            else -> ledgerEntries
        }
}

private data class LocalUiState(
    val searchQuery: String = "",
    val selectedProtocol: String? = null,
    val activeProfileId: String = "isd-universal-primary",
    val isLinkingAll: Boolean = false,
    val probeStates: Map<Long, EndpointProbeState> = emptyMap(),
    val addForm: AddServiceFormState = AddServiceFormState(),
    val catalogSearchQuery: String = "",
    val chainEditor: ChainEditorState = ChainEditorState(),
    val syncingWalletIds: Set<Long> = emptySet(),
    val walletForm: WalletFormState = WalletFormState(),
    val runningRailIds: Set<Long> = emptySet(),
    val bankRailForm: BankRailFormState = BankRailFormState(),
    val railActionDialog: RailActionDialogState = RailActionDialogState(),
    val microDepositDialog: MicroDepositDialogState = MicroDepositDialogState(),
    val marketTickers: List<MarketAssetTicker> = emptyList(),
    val isMarketsLoading: Boolean = false,
    val marketsError: String? = null,
    val marketsSearchQuery: String = "",
    val isLiveStreamEnabled: Boolean = true,
    val lastLiveTickMillis: Long = 0L,
    val selectedTelemetryChain: ChainSpec? = null,
    val rpcTelemetry: RpcChainTelemetry? = null,
    val isTelemetryLoading: Boolean = false,
    val bitcoinMempool: BitcoinMempoolSnapshot? = null,
    val isMempoolLoading: Boolean = false,
    val runningPipelineIds: Set<Long> = emptySet(),
    val pipelineForm: PipelineFormState = PipelineFormState(),
    val ledgerDirectionFilter: String = "ALL",
    val dispatchingLedgerIds: Set<Long> = emptySet(),
    val verifiedLedgerResults: Map<Long, Boolean> = emptyMap(),
    val ledgerComposer: LedgerComposerState = LedgerComposerState(),
    val snackbarMessage: String? = null
)

class ExtensionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExtensionRepository
    private val draftStore = DraftMemoryStore(application)
    private val localState = MutableStateFlow(LocalUiState())

    val uiState: StateFlow<ExtensionUiState>

    init {
        val db = AppDatabase.getInstance(application)
        repository = ExtensionRepository(
            db.usdServiceDao(),
            db.walletConfigDao(),
            db.chainSpecDao(),
            db.walletAccountDao(),
            db.bankRailDao(),
            db.railOperationLogDao(),
            db.paymentLedgerDao(),
            db.pipelineDao()
        )

        viewModelScope.launch {
            restoreSavedDrafts()
            val primaryAddress = LocalWalletKeyManager.getOrCreatePrimaryAddress(application)
            repository.ensureSeeded(primaryAddress)
            startLiveFeedLoop()
        }

        val coreFlow = combine(
            repository.services,
            repository.profiles,
            repository.chainSpecs
        ) { services, profiles, chainSpecs -> Triple(services, profiles, chainSpecs) }

        val financeFlow = combine(
            repository.walletAccounts,
            repository.bankRails,
            repository.railLogs
        ) { wallets, rails, logs -> Triple(wallets, rails, logs) }

        val infraFlow = combine(
            repository.pipelines,
            repository.ledgerEntries
        ) { pipelines, ledger -> pipelines to ledger }

        uiState = combine(
            coreFlow,
            financeFlow,
            infraFlow,
            localState
        ) { core, finance, infra, local ->
            val (services, profiles, chainSpecs) = core
            val (wallets, rails, logs) = finance
            val (pipelines, ledger) = infra

            val resolvedActiveId = if (profiles.any { it.id == local.activeProfileId }) {
                local.activeProfileId
            } else {
                profiles.firstOrNull()?.id ?: "isd-universal-primary"
            }

            val protocols = services
                .flatMap { it.protocols }
                .distinct()
                .sorted()

            val query = local.searchQuery.trim().lowercase()
            val selectedProto = local.selectedProtocol

            val filtered = services.filter { service ->
                val matchesQuery = query.isEmpty() ||
                    service.name.lowercase().contains(query) ||
                    service.description.lowercase().contains(query) ||
                    service.endpoint.lowercase().contains(query) ||
                    service.protocols.any { it.lowercase().contains(query) }

                val matchesProtocol = selectedProto == null ||
                    service.protocols.any { it.equals(selectedProto, ignoreCase = true) }

                matchesQuery && matchesProtocol
            }

            ExtensionUiState(
                services = services,
                filteredServices = filtered,
                availableProtocols = protocols,
                selectedProtocol = selectedProto,
                searchQuery = local.searchQuery,
                probeStates = local.probeStates,
                profiles = profiles,
                activeProfileId = resolvedActiveId,
                isLinkingAll = local.isLinkingAll,
                addForm = local.addForm,
                chainSpecs = chainSpecs,
                catalogSearchQuery = local.catalogSearchQuery,
                chainEditor = local.chainEditor,
                walletAccounts = wallets,
                syncingWalletIds = local.syncingWalletIds,
                walletForm = local.walletForm,
                bankRails = rails,
                railLogs = logs,
                runningRailIds = local.runningRailIds,
                bankRailForm = local.bankRailForm,
                railActionDialog = local.railActionDialog,
                microDepositDialog = local.microDepositDialog,
                marketTickers = local.marketTickers,
                isMarketsLoading = local.isMarketsLoading,
                marketsError = local.marketsError,
                marketsSearchQuery = local.marketsSearchQuery,
                isLiveStreamEnabled = local.isLiveStreamEnabled,
                lastLiveTickMillis = local.lastLiveTickMillis,
                selectedTelemetryChain = local.selectedTelemetryChain,
                rpcTelemetry = local.rpcTelemetry,
                isTelemetryLoading = local.isTelemetryLoading,
                bitcoinMempool = local.bitcoinMempool,
                isMempoolLoading = local.isMempoolLoading,
                pipelines = pipelines,
                runningPipelineIds = local.runningPipelineIds,
                pipelineForm = local.pipelineForm,
                ledgerEntries = ledger,
                ledgerDirectionFilter = local.ledgerDirectionFilter,
                dispatchingLedgerIds = local.dispatchingLedgerIds,
                verifiedLedgerResults = local.verifiedLedgerResults,
                ledgerComposer = local.ledgerComposer,
                snackbarMessage = local.snackbarMessage
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ExtensionUiState()
        )
    }

    private suspend fun restoreSavedDrafts() {
        val snap = draftStore.snapshotFlow.first()
        localState.update { state ->
            state.copy(
                searchQuery = snap.servicesQuery,
                marketsSearchQuery = snap.marketsQuery,
                catalogSearchQuery = snap.catalogQuery,
                addForm = state.addForm.copy(
                    name = snap.serviceName,
                    description = snap.serviceDesc,
                    endpoint = snap.serviceEndpoint,
                    protocols = snap.serviceProtocols
                ),
                walletForm = state.walletForm.copy(
                    label = snap.walletLabel,
                    address = snap.walletAddress
                ),
                bankRailForm = state.bankRailForm.copy(
                    institutionName = snap.bankInstitution,
                    railType = snap.bankRailType,
                    accountLabel = snap.bankLabel,
                    accountMask = snap.bankMask,
                    routingCode = snap.bankRouting,
                    endpointUrl = snap.bankEndpoint,
                    portalUrl = snap.bankPortal
                ),
                ledgerComposer = state.ledgerComposer.copy(
                    direction = snap.ledgerDirection,
                    railOrNetwork = snap.ledgerRail,
                    counterparty = snap.ledgerCounterparty,
                    amount = snap.ledgerAmount,
                    currency = snap.ledgerCurrency,
                    skuCode = snap.ledgerSku,
                    endpointUrl = snap.ledgerEndpoint
                )
            )
        }
    }

    private fun persistSearchQueries() {
        val st = localState.value
        viewModelScope.launch {
            draftStore.saveSearchQueries(st.searchQuery, st.marketsSearchQuery, st.catalogSearchQuery)
        }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
        persistSearchQueries()
    }

    fun updateCatalogSearchQuery(query: String) {
        localState.update { it.copy(catalogSearchQuery = query) }
        persistSearchQueries()
    }

    fun updateMarketsSearchQuery(query: String) {
        localState.update { it.copy(marketsSearchQuery = query) }
        persistSearchQueries()
    }

    fun selectProtocol(protocol: String?) {
        localState.update {
            val next = if (it.selectedProtocol == protocol) null else protocol
            it.copy(selectedProtocol = next)
        }
    }

    fun setActiveProfile(profile: WalletConfigProfile) {
        localState.update {
            it.copy(
                activeProfileId = profile.id,
                snackbarMessage = "Active profile set to ${profile.name}"
            )
        }
    }

    fun toggleServiceLink(service: UsdService) {
        val activeProfile = uiState.value.activeProfile ?: return
        val currentlyLinked = service.linkedProfileId == activeProfile.id
        val nextProfileId = if (currentlyLinked) null else activeProfile.id
        viewModelScope.launch {
            repository.linkServiceToProfile(service.id, nextProfileId)
            localState.update {
                it.copy(
                    snackbarMessage = if (nextProfileId != null) {
                        "Linked ${service.name} to ${activeProfile.name}"
                    } else {
                        "Unlinked ${service.name}"
                    }
                )
            }
        }
    }

    fun linkAllConnectors() {
        val snapshot = uiState.value
        val activeProfile = snapshot.activeProfile ?: return
        val allServices = snapshot.services
        val allWallets = snapshot.walletAccounts
        val allTunnels = snapshot.pipelines.filter { it.pipelineType == "TUNNEL_BRIDGE" }
        if (allServices.isEmpty() && allWallets.isEmpty()) return

        localState.update { state ->
            val probingMap = allServices.associate { it.id to EndpointProbeState.Probing }
            state.copy(
                isLinkingAll = true,
                probeStates = state.probeStates + probingMap,
                syncingWalletIds = state.syncingWalletIds + allWallets.map { it.id }
            )
        }

        viewModelScope.launch {
            repository.linkAllToProfile(activeProfile.id)
            val probeJob = allServices.map { service ->
                async {
                    service.id to repository.probeEndpoint(service.endpoint, service.fallbackUrl)
                }
            }
            val walletJob = allWallets.map { wallet ->
                async {
                    repository.syncWalletBalance(wallet)
                }
            }
            val tunnelJob = allTunnels.map { pipe ->
                async {
                    repository.executePipeline(pipe, "profile=${activeProfile.id}|chain=${activeProfile.chainId}")
                }
            }

            val probeResults = probeJob.awaitAll().toMap()
            walletJob.awaitAll()
            tunnelJob.awaitAll()

            localState.update {
                it.copy(
                    isLinkingAll = false,
                    syncingWalletIds = it.syncingWalletIds - allWallets.map { w -> w.id }.toSet(),
                    probeStates = it.probeStates + probeResults,
                    snackbarMessage = "Auto-linked ${allServices.size} connectors, ${allTunnels.size} tunnels & synced ${allWallets.size} wallets"
                )
            }
        }
    }

    fun buildLinkedUri(endpoint: String): Uri {
        val active = uiState.value.activeProfile
        val parsed = Uri.parse(endpoint)
        if (active == null) return parsed
        return parsed.buildUpon()
            .appendQueryParameter("chainId", active.chainId.toString())
            .appendQueryParameter("profileId", active.id)
            .appendQueryParameter("network", active.network)
            .build()
    }

    fun openAddServiceForm() {
        localState.update { it.copy(addForm = it.addForm.copy(isOpen = true)) }
    }

    fun dismissAddServiceForm() {
        localState.update { it.copy(addForm = it.addForm.copy(isOpen = false)) }
    }

    private fun persistServiceDraft() {
        val f = localState.value.addForm
        viewModelScope.launch { draftStore.saveServiceDraft(f.name, f.description, f.endpoint, f.protocols) }
    }

    fun updateFormName(value: String) {
        localState.update { it.copy(addForm = it.addForm.copy(name = value, nameError = null, summaryError = null)) }
        persistServiceDraft()
    }

    fun updateFormDescription(value: String) {
        localState.update { it.copy(addForm = it.addForm.copy(description = value, descriptionError = null, summaryError = null)) }
        persistServiceDraft()
    }

    fun updateFormEndpoint(value: String) {
        localState.update { it.copy(addForm = it.addForm.copy(endpoint = value, endpointError = null, summaryError = null)) }
        persistServiceDraft()
    }

    fun updateFormProtocols(value: String) {
        localState.update { it.copy(addForm = it.addForm.copy(protocols = value)) }
        persistServiceDraft()
    }

    fun submitNewService() {
        val currentForm = localState.value.addForm
        val activeProfileId = uiState.value.activeProfile?.id
        viewModelScope.launch {
            when (
                val result = repository.addService(
                    rawName = currentForm.name,
                    rawDescription = currentForm.description,
                    rawEndpoint = currentForm.endpoint,
                    rawProtocols = currentForm.protocols,
                    activeProfileId = activeProfileId
                )
            ) {
                is UsdValidationResult.Valid -> {
                    localState.update {
                        it.copy(
                            addForm = AddServiceFormState(isOpen = false),
                            snackbarMessage = "Registered & linked ${result.name}"
                        )
                    }
                }
                is UsdValidationResult.Invalid -> {
                    localState.update {
                        it.copy(
                            addForm = it.addForm.copy(
                                nameError = result.nameError,
                                descriptionError = result.descriptionError,
                                endpointError = result.endpointError,
                                summaryError = result.summary
                            )
                        )
                    }
                }
            }
        }
    }

    fun openChainEditor(spec: ChainSpec? = null) {
        localState.update {
            it.copy(
                chainEditor = if (spec == null) {
                    ChainEditorState(isOpen = true)
                } else {
                    ChainEditorState(
                        isOpen = true,
                        editingId = spec.id,
                        name = spec.name,
                        symbol = spec.symbol,
                        chainId = spec.chainId,
                        family = spec.family,
                        rpcUrl = spec.rpcUrl,
                        explorerUrl = spec.explorerUrl,
                        notes = spec.notes
                    )
                }
            )
        }
    }

    fun dismissChainEditor() {
        localState.update { it.copy(chainEditor = ChainEditorState(isOpen = false)) }
    }

    fun updateChainEditor(transform: (ChainEditorState) -> ChainEditorState) {
        localState.update { it.copy(chainEditor = transform(it.chainEditor).copy(errorText = null)) }
    }

    fun saveChainSpec() {
        val editor = localState.value.chainEditor
        if (editor.name.isBlank() || editor.chainId.isBlank() || !UsdMetadataValidator.isValidUri(editor.rpcUrl.trim())) {
            localState.update {
                it.copy(
                    chainEditor = editor.copy(
                        errorText = "Network name, Chain ID, and a valid RPC URI are required."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            repository.saveChainSpec(
                ChainSpec(
                    id = editor.editingId,
                    name = editor.name,
                    symbol = editor.symbol.ifBlank { "TOKEN" },
                    chainId = editor.chainId,
                    family = editor.family.ifBlank { "Custom" },
                    rpcUrl = editor.rpcUrl,
                    explorerUrl = editor.explorerUrl,
                    notes = editor.notes,
                    isCustom = true
                )
            )
            localState.update {
                it.copy(
                    chainEditor = ChainEditorState(isOpen = false),
                    snackbarMessage = "Saved ${editor.name} (${editor.chainId})"
                )
            }
        }
    }

    fun deleteChainSpec(spec: ChainSpec) {
        viewModelScope.launch {
            repository.deleteChainSpec(spec.id)
            localState.update { it.copy(snackbarMessage = "Deleted ${spec.name}") }
        }
    }

    fun addChainAsConnector(spec: ChainSpec) {
        val activeProfileId = uiState.value.activeProfile?.id
        viewModelScope.launch {
            val added = repository.addChainAsConnector(spec, activeProfileId)
            localState.update {
                it.copy(
                    snackbarMessage = if (added) {
                        "Added ${spec.name} RPC connector"
                    } else {
                        "${spec.name} RPC connector already registered"
                    }
                )
            }
        }
    }

    // --- Wallets ---
    fun generateLocalProtectedWallet() {
        val context = getApplication<Application>()
        val chains = uiState.value.chainSpecs
        val targetChain = chains.firstOrNull { it.chainId == "1" } ?: chains.firstOrNull()
        viewModelScope.launch {
            val address = LocalWalletKeyManager.generateProtectedEvmAddress(context)
            repository.saveWalletAccount(
                WalletAccount(
                    label = "ISD KeyStore Vault",
                    address = address,
                    networkName = targetChain?.name ?: "Ethereum Mainnet",
                    chainId = targetChain?.chainId ?: "1",
                    rpcUrl = targetChain?.rpcUrl ?: "https://eth.llamarpc.com",
                    nativeSymbol = targetChain?.symbol ?: "ETH",
                    lastKnownBalance = "KeyStore AES-GCM · Tap Sync",
                    isLocalKeyProtected = true
                )
            )
            localState.update { it.copy(snackbarMessage = "Generated KeyStore wallet $address") }
        }
    }

    fun openWalletForm() {
        localState.update { it.copy(walletForm = it.walletForm.copy(isOpen = true)) }
    }

    fun dismissWalletForm() {
        localState.update { it.copy(walletForm = it.walletForm.copy(isOpen = false)) }
    }

    fun updateWalletForm(transform: (WalletFormState) -> WalletFormState) {
        localState.update {
            val next = transform(it.walletForm).copy(errorText = null)
            viewModelScope.launch { draftStore.saveWalletDraft(next.label, next.address) }
            it.copy(walletForm = next)
        }
    }

    fun saveWatchedWallet() {
        val form = localState.value.walletForm
        val preset = FinancialDirectoryCatalog.coreTokenPresets.getOrNull(form.selectedTokenPresetIndex)
        val chains = uiState.value.chainSpecs
        val chain = chains.getOrNull(form.selectedChainIndex) ?: chains.firstOrNull()
        if (form.label.isBlank() || form.address.isBlank() || (preset == null && chain == null)) {
            localState.update { it.copy(walletForm = form.copy(errorText = "Label, public address, and token/network are required.")) }
            return
        }
        viewModelScope.launch {
            repository.saveWalletAccount(
                if (preset != null) {
                    WalletAccount(
                        label = form.label,
                        address = form.address,
                        networkName = preset.networkName,
                        chainId = preset.chainId,
                        rpcUrl = preset.rpcUrl,
                        nativeSymbol = preset.symbol,
                        contractAddress = preset.contractAddress,
                        tokenDecimals = preset.decimals,
                        isLocalKeyProtected = false
                    )
                } else {
                    WalletAccount(
                        label = form.label,
                        address = form.address,
                        networkName = chain!!.name,
                        chainId = chain.chainId,
                        rpcUrl = chain.rpcUrl,
                        nativeSymbol = chain.symbol,
                        isLocalKeyProtected = false
                    )
                }
            )
            localState.update {
                it.copy(
                    walletForm = WalletFormState(isOpen = false),
                    snackbarMessage = "Added wallet ${form.label}"
                )
            }
        }
    }

    fun syncWalletBalance(wallet: WalletAccount) {
        localState.update { it.copy(syncingWalletIds = it.syncingWalletIds + wallet.id) }
        viewModelScope.launch {
            val bal = repository.syncWalletBalance(wallet)
            localState.update {
                it.copy(
                    syncingWalletIds = it.syncingWalletIds - wallet.id,
                    snackbarMessage = "${wallet.label}: $bal"
                )
            }
        }
    }

    fun syncAllWallets() {
        val wallets = uiState.value.walletAccounts
        if (wallets.isEmpty()) return
        localState.update { it.copy(syncingWalletIds = it.syncingWalletIds + wallets.map { w -> w.id }) }
        viewModelScope.launch {
            wallets.map { w -> async { repository.syncWalletBalance(w) } }.awaitAll()
            localState.update {
                it.copy(
                    syncingWalletIds = it.syncingWalletIds - wallets.map { w -> w.id }.toSet(),
                    snackbarMessage = "Synced live RPC/ERC-20 balances across ${wallets.size} wallets"
                )
            }
        }
    }

    fun deleteWalletAccount(wallet: WalletAccount) {
        viewModelScope.launch {
            repository.deleteWalletAccount(wallet.id)
            localState.update { it.copy(snackbarMessage = "Removed ${wallet.label}") }
        }
    }

    // --- Bank, Payroll & Exchange Rails ---
    fun openBankRailForm(template: InstitutionTemplate? = null) {
        localState.update {
            it.copy(
                bankRailForm = if (template == null) {
                    it.bankRailForm.copy(isOpen = true)
                } else {
                    BankRailFormState(
                        isOpen = true,
                        institutionName = template.name,
                        railType = template.railType,
                        accountLabel = "${template.name} Account",
                        endpointUrl = template.defaultEndpoint,
                        portalUrl = template.portalUrl
                    )
                }
            )
        }
    }

    fun dismissBankRailForm() {
        localState.update { it.copy(bankRailForm = it.bankRailForm.copy(isOpen = false)) }
    }

    fun updateBankRailForm(transform: (BankRailFormState) -> BankRailFormState) {
        localState.update {
            val next = transform(it.bankRailForm).copy(errorText = null)
            viewModelScope.launch {
                draftStore.saveBankDraft(
                    next.institutionName,
                    next.railType,
                    next.accountLabel,
                    next.accountMask,
                    next.routingCode,
                    next.endpointUrl,
                    next.portalUrl
                )
            }
            it.copy(bankRailForm = next)
        }
    }

    fun saveBankRail() {
        val form = localState.value.bankRailForm
        if (form.institutionName.isBlank() || !UsdMetadataValidator.isValidUri(form.endpointUrl.trim())) {
            localState.update {
                it.copy(
                    bankRailForm = form.copy(
                        errorText = "Institution name and a valid HTTPS rail endpoint are required."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            repository.saveBankRail(
                BankRailAccount(
                    institutionName = form.institutionName,
                    railType = form.railType,
                    accountLabel = form.accountLabel.ifBlank { "Primary Account" },
                    accountMask = form.accountMask.ifBlank { "0000" },
                    routingCode = form.routingCode.ifBlank { "ACH-USD" },
                    endpointUrl = form.endpointUrl,
                    portalUrl = form.portalUrl.ifBlank { form.endpointUrl },
                    lastStatus = "Configured"
                )
            )
            localState.update {
                it.copy(
                    bankRailForm = BankRailFormState(isOpen = false),
                    snackbarMessage = "Linked ${form.institutionName} rail"
                )
            }
        }
    }

    fun deleteBankRail(rail: BankRailAccount) {
        viewModelScope.launch {
            repository.deleteBankRail(rail.id)
            localState.update { it.copy(snackbarMessage = "Removed ${rail.institutionName}") }
        }
    }

    fun setPrimaryBankRail(rail: BankRailAccount) {
        viewModelScope.launch {
            repository.setPrimaryBankRail(rail.id)
            localState.update {
                it.copy(snackbarMessage = "Main Deposit & Withdraw set to ${rail.institutionName} (${rail.routingCode})")
            }
        }
    }

    fun openRailActionDialog(rail: BankRailAccount, operationType: String) {
        localState.update {
            it.copy(
                railActionDialog = RailActionDialogState(
                    rail = rail,
                    operationType = operationType,
                    amountUsd = "100.00"
                )
            )
        }
    }

    fun dismissRailActionDialog() {
        localState.update { it.copy(railActionDialog = RailActionDialogState()) }
    }

    fun updateRailActionAmount(amount: String) {
        localState.update { it.copy(railActionDialog = it.railActionDialog.copy(amountUsd = amount)) }
    }

    fun executeRailAction(
        rail: BankRailAccount,
        operationType: String,
        amountUsd: String,
        fraudConfig: FraudProtectionConfig = FraudProtectionConfig(),
        twoFactorConfig: TwoFactorConfig = TwoFactorConfig()
    ) {
        when (
            val policy = SecurityVerificationEngine.evaluateTransferPolicy(
                amountText = amountUsd,
                currency = rail.currency,
                isVerifiedBankRail = rail.verificationStatus == "VERIFIED",
                fraud = fraudConfig,
                twoFactor = twoFactorConfig
            )
        ) {
            is TransferPolicyDecision.Blocked -> {
                localState.update {
                    it.copy(
                        railActionDialog = RailActionDialogState(),
                        snackbarMessage = policy.reason
                    )
                }
                return
            }
            is TransferPolicyDecision.Requires2Fa -> {
                localState.update {
                    it.copy(
                        railActionDialog = RailActionDialogState(),
                        snackbarMessage = "${policy.reason} Unlock 2FA/Biometric in Security & Config."
                    )
                }
                return
            }
            TransferPolicyDecision.Allowed -> Unit
        }
        localState.update {
            it.copy(
                railActionDialog = RailActionDialogState(),
                runningRailIds = it.runningRailIds + rail.id
            )
        }
        viewModelScope.launch {
            val summary = repository.executeRailAction(rail, operationType, amountUsd)
            localState.update {
                it.copy(
                    runningRailIds = it.runningRailIds - rail.id,
                    snackbarMessage = "${rail.institutionName}: $summary"
                )
            }
        }
    }

    fun openMicroDepositDialog(rail: BankRailAccount) {
        localState.update {
            it.copy(
                microDepositDialog = MicroDepositDialogState(rail = rail)
            )
        }
    }

    fun dismissMicroDepositDialog() {
        localState.update { it.copy(microDepositDialog = MicroDepositDialogState()) }
    }

    fun updateMicroDepositAmounts(cent1: String, cent2: String) {
        localState.update {
            it.copy(
                microDepositDialog = it.microDepositDialog.copy(
                    cent1 = cent1,
                    cent2 = cent2,
                    errorText = null
                )
            )
        }
    }

    fun initiateMicroDepositChallenge(rail: BankRailAccount) {
        viewModelScope.launch {
            val msg = repository.initiateMicroDepositVerification(rail)
            localState.update { state ->
                val updatedRail = state.microDepositDialog.rail?.copy(
                    verificationStatus = "PENDING_MICRO_DEPOSIT"
                )
                state.copy(
                    microDepositDialog = state.microDepositDialog.copy(rail = updatedRail ?: rail),
                    snackbarMessage = msg
                )
            }
        }
    }

    fun submitMicroDepositVerification() {
        val dlg = localState.value.microDepositDialog
        val rail = dlg.rail ?: return
        viewModelScope.launch {
            val (ok, msg) = repository.verifyMicroDepositAmounts(rail, dlg.cent1, dlg.cent2)
            localState.update {
                if (ok) {
                    it.copy(
                        microDepositDialog = MicroDepositDialogState(),
                        snackbarMessage = msg
                    )
                } else {
                    it.copy(microDepositDialog = dlg.copy(errorText = msg))
                }
            }
        }
    }

    // --- Live Markets, Wallets, Services & RPC Telemetry ---
    private fun startLiveFeedLoop() {
        viewModelScope.launch {
            var cycle = 0
            while (isActive) {
                if (localState.value.isLiveStreamEnabled) {
                    runLiveFeedCycle(includeWalletsAndConnectors = (cycle % 3 == 0))
                    cycle++
                }
                delay(15_000L)
            }
        }
    }

    private suspend fun runLiveFeedCycle(includeWalletsAndConnectors: Boolean = false) {
        val snapshot = uiState.value
        val telemetryChain = localState.value.selectedTelemetryChain
            ?: snapshot.chainSpecs.firstOrNull { it.chainId == "1" }

        val marketsJob = viewModelScope.async { repository.fetchLiveMarkets() }
        val mempoolJob = viewModelScope.async { repository.fetchBitcoinMempool() }
        val telemetryJob = telemetryChain?.let { spec ->
            viewModelScope.async { repository.queryChainTelemetry(spec) }
        }
        val walletSyncJob = if (includeWalletsAndConnectors && snapshot.walletAccounts.isNotEmpty()) {
            viewModelScope.async {
                snapshot.walletAccounts.map { wallet ->
                    async { repository.syncWalletBalance(wallet) }
                }.awaitAll()
            }
        } else null
        val connectorProbeJob = if (includeWalletsAndConnectors && snapshot.services.isNotEmpty()) {
            viewModelScope.async {
                snapshot.services.map { service ->
                    async { service.id to repository.probeEndpoint(service.endpoint, service.fallbackUrl) }
                }.awaitAll().toMap()
            }
        } else null

        val marketsResult = marketsJob.await()
        val mempoolSnapshot = mempoolJob.await()
        val telemetry = telemetryJob?.await()
        walletSyncJob?.await()
        val probeMap = connectorProbeJob?.await()

        localState.update { state ->
            val updatedProbes = if (probeMap != null) state.probeStates + probeMap else state.probeStates
            marketsResult.fold(
                onSuccess = { items ->
                    state.copy(
                        marketTickers = items,
                        isMarketsLoading = false,
                        marketsError = null,
                        bitcoinMempool = mempoolSnapshot,
                        isMempoolLoading = false,
                        rpcTelemetry = telemetry ?: state.rpcTelemetry,
                        isTelemetryLoading = false,
                        probeStates = updatedProbes,
                        lastLiveTickMillis = System.currentTimeMillis()
                    )
                },
                onFailure = { err ->
                    state.copy(
                        isMarketsLoading = false,
                        marketsError = err.localizedMessage ?: "Failed to load market feed",
                        bitcoinMempool = mempoolSnapshot,
                        isMempoolLoading = false,
                        rpcTelemetry = telemetry ?: state.rpcTelemetry,
                        isTelemetryLoading = false,
                        probeStates = updatedProbes,
                        lastLiveTickMillis = System.currentTimeMillis()
                    )
                }
            )
        }
    }

    fun toggleLiveStream() {
        val nextEnabled = !localState.value.isLiveStreamEnabled
        localState.update {
            it.copy(
                isLiveStreamEnabled = nextEnabled,
                snackbarMessage = if (nextEnabled) "Live 15s telemetry stream resumed" else "Live 15s telemetry stream paused"
            )
        }
        if (nextEnabled) {
            viewModelScope.launch {
                runLiveFeedCycle()
            }
        }
    }

    fun refreshMarkets() {
        localState.update { it.copy(isMarketsLoading = true, marketsError = null) }
        viewModelScope.launch {
            val result = repository.fetchLiveMarkets()
            result.fold(
                onSuccess = { items ->
                    localState.update {
                        it.copy(
                            marketTickers = items,
                            isMarketsLoading = false,
                            marketsError = null,
                            lastLiveTickMillis = System.currentTimeMillis()
                        )
                    }
                },
                onFailure = { err ->
                    localState.update {
                        it.copy(
                            isMarketsLoading = false,
                            marketsError = err.localizedMessage ?: "Failed to load market feed"
                        )
                    }
                }
            )
        }
    }

    fun queryChainTelemetry(spec: ChainSpec) {
        localState.update { it.copy(isTelemetryLoading = true, selectedTelemetryChain = spec) }
        viewModelScope.launch {
            val telemetry = repository.queryChainTelemetry(spec)
            localState.update {
                it.copy(
                    rpcTelemetry = telemetry,
                    isTelemetryLoading = false,
                    lastLiveTickMillis = System.currentTimeMillis()
                )
            }
        }
    }

    fun refreshBitcoinMempool() {
        localState.update { it.copy(isMempoolLoading = true) }
        viewModelScope.launch {
            val snapshot = repository.fetchBitcoinMempool()
            localState.update {
                it.copy(
                    bitcoinMempool = snapshot,
                    isMempoolLoading = false,
                    lastLiveTickMillis = System.currentTimeMillis()
                )
            }
        }
    }

    // --- CI/CD Pipelines & Tunnels ---
    fun openPipelineForm() {
        localState.update { it.copy(pipelineForm = PipelineFormState(isOpen = true)) }
    }

    fun dismissPipelineForm() {
        localState.update { it.copy(pipelineForm = PipelineFormState(isOpen = false)) }
    }

    fun updatePipelineForm(transform: (PipelineFormState) -> PipelineFormState) {
        localState.update { it.copy(pipelineForm = transform(it.pipelineForm).copy(errorText = null)) }
    }

    fun savePipeline() {
        val form = localState.value.pipelineForm
        val validTarget = form.pipelineType == "LOCAL_VERIFY" || UsdMetadataValidator.isValidUri(form.targetUrl.trim())
        if (form.name.isBlank() || !validTarget) {
            localState.update {
                it.copy(
                    pipelineForm = form.copy(
                        errorText = "Pipeline name and a valid target URL (https:// or wss://) are required."
                    )
                )
            }
            return
        }
        val target = if (form.pipelineType == "LOCAL_VERIFY" && form.targetUrl.isBlank()) {
            "local://manifest-verifier"
        } else {
            form.targetUrl.trim()
        }
        viewModelScope.launch {
            repository.savePipeline(
                name = form.name,
                pipelineType = form.pipelineType,
                targetUrl = target,
                branchOrEnv = form.branchOrEnv
            )
            localState.update {
                it.copy(
                    pipelineForm = PipelineFormState(isOpen = false),
                    snackbarMessage = "Saved pipeline ${form.name}"
                )
            }
        }
    }

    fun runPipeline(pipeline: PipelineEntry) {
        val snapshot = uiState.value
        val active = snapshot.activeProfile
        val manifestContext = "profile=${active?.id ?: "none"}|chain=${active?.chainId ?: 7832}|connectors=${snapshot.linkedServicesCount}/${snapshot.services.size}|ledger=${snapshot.ledgerEntries.size}"
        localState.update { it.copy(runningPipelineIds = it.runningPipelineIds + pipeline.id) }
        viewModelScope.launch {
            val summary = repository.executePipeline(pipeline, manifestContext)
            localState.update {
                it.copy(
                    runningPipelineIds = it.runningPipelineIds - pipeline.id,
                    snackbarMessage = "${pipeline.name}: $summary"
                )
            }
        }
    }

    fun deletePipeline(pipeline: PipelineEntry) {
        viewModelScope.launch {
            repository.deletePipeline(pipeline.id)
            localState.update { it.copy(snackbarMessage = "Removed pipeline ${pipeline.name}") }
        }
    }

    // --- Payment Ledger Inbox / Outbox & SHA-256 Proofs ---
    fun setLedgerDirectionFilter(filter: String) {
        localState.update { it.copy(ledgerDirectionFilter = filter) }
    }

    fun openLedgerComposer(
        defaultDirection: String? = null,
        defaultRail: String? = null,
        defaultEndpoint: String? = null
    ) {
        localState.update { state ->
            val current = state.ledgerComposer
            state.copy(
                ledgerComposer = current.copy(
                    isOpen = true,
                    direction = defaultDirection ?: current.direction,
                    railOrNetwork = defaultRail ?: current.railOrNetwork,
                    endpointUrl = defaultEndpoint ?: current.endpointUrl
                )
            )
        }
    }

    fun dismissLedgerComposer() {
        localState.update { it.copy(ledgerComposer = it.ledgerComposer.copy(isOpen = false)) }
    }

    fun updateLedgerComposer(transform: (LedgerComposerState) -> LedgerComposerState) {
        localState.update {
            val next = transform(it.ledgerComposer).copy(errorText = null)
            viewModelScope.launch {
                draftStore.saveLedgerDraft(
                    next.direction,
                    next.railOrNetwork,
                    next.counterparty,
                    next.amount,
                    next.currency,
                    next.skuCode,
                    next.endpointUrl
                )
            }
            it.copy(ledgerComposer = next)
        }
    }

    fun saveLedgerDraft() {
        val form = localState.value.ledgerComposer
        if (form.counterparty.isBlank() || form.amount.isBlank() || !UsdMetadataValidator.isValidUri(form.endpointUrl.trim())) {
            localState.update {
                it.copy(
                    ledgerComposer = form.copy(
                        errorText = "Counterparty, amount, and a valid HTTPS dispatch endpoint are required."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            val created = repository.createLedgerDraft(
                direction = form.direction,
                railOrNetwork = form.railOrNetwork.ifBlank { "Zelle" },
                counterparty = form.counterparty,
                amount = form.amount,
                currency = form.currency.ifBlank { "USD" },
                skuCode = form.skuCode,
                endpointUrl = form.endpointUrl
            )
            localState.update {
                it.copy(
                    ledgerComposer = LedgerComposerState(isOpen = false),
                    snackbarMessage = "Saved ${created.direction} ${created.serialNumber} (${created.skuCode})"
                )
            }
        }
    }

    fun sendOrReceiveLiveNow(
        fraudConfig: FraudProtectionConfig = FraudProtectionConfig(),
        twoFactorConfig: TwoFactorConfig = TwoFactorConfig()
    ) {
        val form = localState.value.ledgerComposer
        if (form.counterparty.isBlank() || form.amount.isBlank() || !UsdMetadataValidator.isValidUri(form.endpointUrl.trim())) {
            localState.update {
                it.copy(
                    ledgerComposer = form.copy(
                        errorText = "Counterparty, amount, and a valid HTTPS dispatch endpoint are required."
                    )
                )
            }
            return
        }
        val anyVerifiedBank = uiState.value.bankRails.any { it.verificationStatus == "VERIFIED" }
        when (
            val policy = SecurityVerificationEngine.evaluateTransferPolicy(
                amountText = form.amount,
                currency = form.currency,
                isVerifiedBankRail = anyVerifiedBank || !form.railOrNetwork.contains("Bank", ignoreCase = true),
                fraud = fraudConfig,
                twoFactor = twoFactorConfig
            )
        ) {
            is TransferPolicyDecision.Blocked -> {
                localState.update { it.copy(ledgerComposer = form.copy(errorText = policy.reason)) }
                return
            }
            is TransferPolicyDecision.Requires2Fa -> {
                localState.update {
                    it.copy(ledgerComposer = form.copy(errorText = "${policy.reason} Verify 2FA/Biometric in Security & Config first."))
                }
                return
            }
            TransferPolicyDecision.Allowed -> Unit
        }
        viewModelScope.launch {
            val created = repository.createLedgerDraft(
                direction = form.direction,
                railOrNetwork = form.railOrNetwork.ifBlank { "Zelle" },
                counterparty = form.counterparty,
                amount = form.amount,
                currency = form.currency.ifBlank { "USD" },
                skuCode = form.skuCode,
                endpointUrl = form.endpointUrl
            )
            localState.update {
                it.copy(
                    ledgerComposer = it.ledgerComposer.copy(isOpen = false),
                    dispatchingLedgerIds = it.dispatchingLedgerIds + created.id
                )
            }
            val (ok, msg) = repository.dispatchOutboxEntry(created)
            localState.update {
                it.copy(
                    dispatchingLedgerIds = it.dispatchingLedgerIds - created.id,
                    snackbarMessage = if (ok) {
                        "${created.direction} ${created.serialNumber} live HTTP confirmed"
                    } else {
                        "${created.direction} ${created.serialNumber} logged: $msg"
                    }
                )
            }
        }
    }

    fun dispatchLedgerEntry(entry: PaymentLedgerEntry) {
        localState.update { it.copy(dispatchingLedgerIds = it.dispatchingLedgerIds + entry.id) }
        viewModelScope.launch {
            val (ok, msg) = repository.dispatchOutboxEntry(entry)
            localState.update {
                it.copy(
                    dispatchingLedgerIds = it.dispatchingLedgerIds - entry.id,
                    snackbarMessage = if (ok) {
                        "Dispatched ${entry.serialNumber} (${entry.direction})"
                    } else {
                        "Dispatch logged (${entry.serialNumber}): $msg"
                    }
                )
            }
        }
    }

    fun verifyLedgerEntry(entry: PaymentLedgerEntry) {
        val valid = ProofOfReceiptHasher.verifyEntry(entry)
        localState.update {
            it.copy(
                verifiedLedgerResults = it.verifiedLedgerResults + (entry.id to valid),
                snackbarMessage = if (valid) {
                    "SHA-256 Proof VALID · ${entry.serialNumber}"
                } else {
                    "SHA-256 Proof MISMATCH · ${entry.serialNumber}"
                }
            )
        }
    }

    fun deleteLedgerEntry(entry: PaymentLedgerEntry) {
        viewModelScope.launch {
            repository.deleteLedgerEntry(entry.id)
            localState.update { it.copy(snackbarMessage = "Deleted receipt ${entry.serialNumber}") }
        }
    }

    fun deleteService(id: Long) {
        viewModelScope.launch {
            repository.deleteService(id)
            localState.update { it.copy(snackbarMessage = "Connector removed") }
        }
    }

    fun probeServiceEndpoint(service: UsdService) {
        localState.update {
            it.copy(probeStates = it.probeStates + (service.id to EndpointProbeState.Probing))
        }
        viewModelScope.launch {
            val result = repository.probeEndpoint(service.endpoint, service.fallbackUrl)
            localState.update {
                it.copy(probeStates = it.probeStates + (service.id to result))
            }
        }
    }

    fun cloneProfile(profile: WalletConfigProfile) {
        viewModelScope.launch {
            val cloned = repository.cloneProfile(profile)
            localState.update {
                it.copy(
                    activeProfileId = cloned.id,
                    snackbarMessage = "Cloned ${cloned.id} & set active"
                )
            }
        }
    }

    fun deleteClone(id: String) {
        viewModelScope.launch {
            repository.deleteClone(id)
            localState.update { it.copy(snackbarMessage = "Removed $id") }
        }
    }

    fun showMessage(message: String) {
        localState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        localState.update { it.copy(snackbarMessage = null) }
    }
}
