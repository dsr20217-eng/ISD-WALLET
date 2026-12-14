package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ExtensionRepository
import com.example.domain.ChainSpec
import com.example.domain.EndpointProbeState
import com.example.domain.UsdMetadataValidator
import com.example.domain.UsdService
import com.example.domain.UsdValidationResult
import com.example.domain.WalletConfigProfile
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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
    val snackbarMessage: String? = null
)

class ExtensionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExtensionRepository
    private val localState = MutableStateFlow(LocalUiState())

    val uiState: StateFlow<ExtensionUiState>

    init {
        val db = AppDatabase.getInstance(application)
        repository = ExtensionRepository(
            db.usdServiceDao(),
            db.walletConfigDao(),
            db.chainSpecDao()
        )

        viewModelScope.launch {
            repository.ensureSeeded()
        }

        uiState = combine(
            repository.services,
            repository.profiles,
            repository.chainSpecs,
            localState
        ) { services, profiles, chainSpecs, local ->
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
                snackbarMessage = local.snackbarMessage
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ExtensionUiState()
        )
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun updateCatalogSearchQuery(query: String) {
        localState.update { it.copy(catalogSearchQuery = query) }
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
        if (allServices.isEmpty()) return

        localState.update { state ->
            val probingMap = allServices.associate { it.id to EndpointProbeState.Probing }
            state.copy(
                isLinkingAll = true,
                probeStates = state.probeStates + probingMap
            )
        }

        viewModelScope.launch {
            repository.linkAllToProfile(activeProfile.id)
            val probeResults = allServices.map { service ->
                async {
                    service.id to repository.probeEndpoint(service.endpoint, service.fallbackUrl)
                }
            }.awaitAll().toMap()

            localState.update {
                it.copy(
                    isLinkingAll = false,
                    probeStates = it.probeStates + probeResults,
                    snackbarMessage = "Linked all ${allServices.size} connectors to ${activeProfile.name}"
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
        localState.update {
            it.copy(addForm = AddServiceFormState(isOpen = true))
        }
    }

    fun dismissAddServiceForm() {
        localState.update {
            it.copy(addForm = AddServiceFormState(isOpen = false))
        }
    }

    fun updateFormName(value: String) {
        localState.update {
            it.copy(addForm = it.addForm.copy(name = value, nameError = null, summaryError = null))
        }
    }

    fun updateFormDescription(value: String) {
        localState.update {
            it.copy(addForm = it.addForm.copy(description = value, descriptionError = null, summaryError = null))
        }
    }

    fun updateFormEndpoint(value: String) {
        localState.update {
            it.copy(addForm = it.addForm.copy(endpoint = value, endpointError = null, summaryError = null))
        }
    }

    fun updateFormProtocols(value: String) {
        localState.update {
            it.copy(addForm = it.addForm.copy(protocols = value))
        }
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
