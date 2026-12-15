package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BankStatementPdfGenerator
import com.example.data.DraftMemoryStore
import com.example.data.NetworkClient
import com.example.data.StatementGenerationInput
import com.example.domain.FraudProtectionConfig
import com.example.domain.IdentityKycProfile
import com.example.domain.RdapDomainRecord
import com.example.domain.SecurityVerificationEngine
import com.example.domain.TreasuryRateEntry
import com.example.domain.TwoFactorConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class GovernanceUiState(
    val kycProfile: IdentityKycProfile = IdentityKycProfile(),
    val fraudConfig: FraudProtectionConfig = FraudProtectionConfig(),
    val twoFactorConfig: TwoFactorConfig = TwoFactorConfig(),
    val totpVerificationInput: String = "",
    val totpCurrentPreview: String = "",
    val dnsLookupDomain: String = "genisis-hub.com",
    val rdapRecord: RdapDomainRecord? = null,
    val isRdapLoading: Boolean = false,
    val treasuryRates: List<TreasuryRateEntry> = emptyList(),
    val isTreasuryLoading: Boolean = false,
    val treasuryError: String? = null,
    val isExportingPdf: Boolean = false,
    val statusMessage: String? = null
)

class GovernanceViewModel(application: Application) : AndroidViewModel(application) {
    private val draftStore = DraftMemoryStore(application)
    private val _uiState = MutableStateFlow(GovernanceUiState())
    val uiState: StateFlow<GovernanceUiState> = _uiState.asStateFlow()

    private var loadedInitialStore = false

    init {
        viewModelScope.launch {
            draftStore.snapshotFlow.collect { snap ->
                _uiState.update { current ->
                    val secret = snap.twoFactorConfig.totpSecretBase32
                    val preview = if (secret.isNotBlank()) SecurityVerificationEngine.generateTotpCode(secret) else ""
                    if (!loadedInitialStore) {
                        loadedInitialStore = true
                        current.copy(
                            kycProfile = snap.kycProfile,
                            fraudConfig = snap.fraudConfig,
                            twoFactorConfig = snap.twoFactorConfig,
                            totpCurrentPreview = preview,
                            dnsLookupDomain = snap.dnsLookupDomain
                        )
                    } else {
                        current
                    }
                }
            }
        }
        viewModelScope.launch {
            refreshTreasuryRates()
            lookupDomain("genisis-hub.com")
        }
        viewModelScope.launch {
            while (isActive) {
                val secret = _uiState.value.twoFactorConfig.totpSecretBase32
                if (secret.isNotBlank()) {
                    _uiState.update {
                        it.copy(totpCurrentPreview = SecurityVerificationEngine.generateTotpCode(secret))
                    }
                }
                delay(5_000L)
            }
        }
    }

    fun updateKycField(transform: (IdentityKycProfile) -> IdentityKycProfile) {
        val next = transform(_uiState.value.kycProfile)
        _uiState.update { it.copy(kycProfile = next) }
        viewModelScope.launch { draftStore.saveKycProfile(next) }
    }

    fun submitKycProfile() {
        val kyc = _uiState.value.kycProfile
        if (kyc.fullName.isBlank() || kyc.email.isBlank() || kyc.documentRefLast4.isBlank()) {
            _uiState.update {
                it.copy(statusMessage = "Enter legal name, email, and document reference last 4.")
            }
            return
        }
        val saved = kyc.copy(
            kycStatus = "ATTESTED_LOCAL",
            updatedAtMillis = System.currentTimeMillis()
        )
        _uiState.update {
            it.copy(
                kycProfile = saved,
                statusMessage = "Identity & KYC profile saved (${saved.documentType})"
            )
        }
        viewModelScope.launch { draftStore.saveKycProfile(saved) }
    }

    fun updateFraudConfig(transform: (FraudProtectionConfig) -> FraudProtectionConfig) {
        val next = transform(_uiState.value.fraudConfig)
        _uiState.update { it.copy(fraudConfig = next) }
        viewModelScope.launch { draftStore.saveFraudConfig(next) }
    }

    fun saveFraudConfigExplicit() {
        val next = _uiState.value.fraudConfig
        viewModelScope.launch { draftStore.saveFraudConfig(next) }
        val limitLabel = if (next.uncappedMaxTransfers) "UNCAPPED (MAX)" else "$${next.maxSingleTxUsd}"
        _uiState.update {
            it.copy(statusMessage = "Appwide Balance & Fraud Caps saved (Max Tx: $limitLabel)")
        }
    }

    fun enableUncappedMaxBalances(enabled: Boolean) {
        val next = _uiState.value.fraudConfig.copy(uncappedMaxTransfers = enabled)
        _uiState.update {
            it.copy(
                fraudConfig = next,
                statusMessage = if (enabled) {
                    "Appwide Uncapped Max Transfer mode enabled"
                } else {
                    "Standard single-tx limit ($${next.maxSingleTxUsd}) active"
                }
            )
        }
        viewModelScope.launch { draftStore.saveFraudConfig(next) }
    }

    fun generateNewTotpSecret() {
        val secret = SecurityVerificationEngine.generateBase32Secret()
        val updated = _uiState.value.twoFactorConfig.copy(
            totpSecretBase32 = secret,
            totpEnabled = false
        )
        val preview = SecurityVerificationEngine.generateTotpCode(secret)
        _uiState.update {
            it.copy(
                twoFactorConfig = updated,
                totpCurrentPreview = preview,
                statusMessage = "Generated new 2FA TOTP secret"
            )
        }
        viewModelScope.launch { draftStore.saveTwoFactorConfig(updated) }
    }

    fun updateTotpInput(value: String) {
        _uiState.update { it.copy(totpVerificationInput = value.filter { c -> c.isDigit() }.take(6)) }
    }

    fun verifyAndEnableTotp() {
        val state = _uiState.value
        val secret = state.twoFactorConfig.totpSecretBase32
        if (secret.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Generate a TOTP secret first") }
            return
        }
        val ok = SecurityVerificationEngine.verifyTotpCode(secret, state.totpVerificationInput)
        if (!ok) {
            _uiState.update { it.copy(statusMessage = "Invalid 6-digit authenticator code") }
            return
        }
        val updated = state.twoFactorConfig.copy(
            totpEnabled = true,
            lastVerifiedMillis = System.currentTimeMillis()
        )
        _uiState.update {
            it.copy(
                twoFactorConfig = updated,
                totpVerificationInput = "",
                statusMessage = "2-Step Verification (TOTP) Verified & Enabled"
            )
        }
        viewModelScope.launch { draftStore.saveTwoFactorConfig(updated) }
    }

    fun toggleBiometricLock(enabled: Boolean) {
        val updated = _uiState.value.twoFactorConfig.copy(biometricLockEnabled = enabled)
        _uiState.update {
            it.copy(
                twoFactorConfig = updated,
                statusMessage = if (enabled) "Device Biometric / Passkey lock enabled" else "Biometric lock disabled"
            )
        }
        viewModelScope.launch { draftStore.saveTwoFactorConfig(updated) }
    }

    fun setPreferredLoginMethod(method: String) {
        val updated = _uiState.value.twoFactorConfig.copy(preferredLoginMethod = method)
        _uiState.update { it.copy(twoFactorConfig = updated) }
        viewModelScope.launch { draftStore.saveTwoFactorConfig(updated) }
    }

    fun mark2FaVerifiedNow() {
        val updated = _uiState.value.twoFactorConfig.copy(lastVerifiedMillis = System.currentTimeMillis())
        _uiState.update {
            it.copy(
                twoFactorConfig = updated,
                statusMessage = "Biometric / 2FA session unlocked for 5 minutes"
            )
        }
        viewModelScope.launch { draftStore.saveTwoFactorConfig(updated) }
    }

    fun updateDnsDomain(domain: String) {
        _uiState.update { it.copy(dnsLookupDomain = domain) }
        viewModelScope.launch { draftStore.saveDnsDomain(domain) }
    }

    fun lookupDomain(overrideDomain: String? = null) {
        val target = (overrideDomain ?: _uiState.value.dnsLookupDomain).trim()
        if (overrideDomain != null) {
            updateDnsDomain(target)
        }
        _uiState.update { it.copy(isRdapLoading = true) }
        viewModelScope.launch {
            val record = NetworkClient.lookupRdapAndDns(target)
            _uiState.update {
                it.copy(
                    rdapRecord = record,
                    isRdapLoading = false
                )
            }
        }
    }

    fun refreshTreasuryRates() {
        _uiState.update { it.copy(isTreasuryLoading = true, treasuryError = null) }
        viewModelScope.launch {
            val res = NetworkClient.fetchTreasuryRates()
            res.fold(
                onSuccess = { rows ->
                    _uiState.update {
                        it.copy(
                            treasuryRates = rows,
                            isTreasuryLoading = false,
                            treasuryError = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isTreasuryLoading = false,
                            treasuryError = err.localizedMessage ?: "Treasury API unavailable"
                        )
                    }
                }
            )
        }
    }

    fun exportStatementPdfToUri(
        targetUri: Uri,
        extensionState: ExtensionUiState,
        accountingState: AccountingUiState? = null
    ) {
        val gov = _uiState.value
        _uiState.update { it.copy(isExportingPdf = true) }
        viewModelScope.launch {
            val res = BankStatementPdfGenerator.writeStatementToUri(
                context = getApplication(),
                targetUri = targetUri,
                input = StatementGenerationInput(
                    kyc = gov.kycProfile,
                    twoFactor = gov.twoFactorConfig,
                    bankRails = extensionState.bankRails,
                    wallets = extensionState.walletAccounts,
                    ledgerEntries = extensionState.ledgerEntries,
                    accountingEntries = accountingState?.entries ?: emptyList(),
                    profitability = accountingState?.profitability ?: com.example.domain.ProfitabilitySummary(),
                    complianceRecords = accountingState?.complianceRecords ?: emptyList(),
                    appwideBalances = accountingState?.appwideBalances ?: com.example.domain.AppwideBalanceSnapshot()
                )
            )
            _uiState.update {
                it.copy(
                    isExportingPdf = false,
                    statusMessage = res.getOrElse { err -> err.localizedMessage ?: "PDF export failed" }
                )
            }
        }
    }

    fun shareStatementPdf(
        extensionState: ExtensionUiState,
        accountingState: AccountingUiState? = null,
        onReadyIntent: (Intent) -> Unit
    ) {
        val gov = _uiState.value
        val app = getApplication<Application>()
        _uiState.update { it.copy(isExportingPdf = true) }
        viewModelScope.launch {
            val res = BankStatementPdfGenerator.createShareableStatementUri(
                context = app,
                input = StatementGenerationInput(
                    kyc = gov.kycProfile,
                    twoFactor = gov.twoFactorConfig,
                    bankRails = extensionState.bankRails,
                    wallets = extensionState.walletAccounts,
                    ledgerEntries = extensionState.ledgerEntries,
                    accountingEntries = accountingState?.entries ?: emptyList(),
                    profitability = accountingState?.profitability ?: com.example.domain.ProfitabilitySummary(),
                    complianceRecords = accountingState?.complianceRecords ?: emptyList(),
                    appwideBalances = accountingState?.appwideBalances ?: com.example.domain.AppwideBalanceSnapshot()
                )
            )
            _uiState.update { it.copy(isExportingPdf = false) }
            res.fold(
                onSuccess = { uri ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "ISD Extension Financial Statement")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    onReadyIntent(Intent.createChooser(shareIntent, "Share Banking Statement PDF"))
                },
                onFailure = { err ->
                    _uiState.update { it.copy(statusMessage = err.localizedMessage ?: "Failed to build PDF") }
                }
            )
        }
    }

    fun showStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun consumeStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
