package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.FraudProtectionConfig
import com.example.domain.IdentityKycProfile
import com.example.domain.TwoFactorConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.isdDraftDataStore: DataStore<Preferences> by preferencesDataStore(name = "isd_memory_store")

data class DraftMemorySnapshot(
    val servicesQuery: String = "",
    val marketsQuery: String = "",
    val catalogQuery: String = "",
    val dnsLookupDomain: String = "genisis-hub.com",
    val kycProfile: IdentityKycProfile = IdentityKycProfile(),
    val fraudConfig: FraudProtectionConfig = FraudProtectionConfig(),
    val twoFactorConfig: TwoFactorConfig = TwoFactorConfig(),
    val ledgerDirection: String = "OUTBOX",
    val ledgerRail: String = "Zelle",
    val ledgerCounterparty: String = "",
    val ledgerAmount: String = "100.00",
    val ledgerCurrency: String = "USD",
    val ledgerSku: String = "SKU-ISD-001",
    val ledgerEndpoint: String = "https://www.zellepay.com",
    val bankInstitution: String = "",
    val bankRailType: String = "Bank ACH",
    val bankLabel: String = "Operating Account",
    val bankMask: String = "",
    val bankRouting: String = "",
    val bankEndpoint: String = "",
    val bankPortal: String = "",
    val serviceName: String = "",
    val serviceDesc: String = "",
    val serviceEndpoint: String = "",
    val serviceProtocols: String = "Genisis-Hub, HTTPS, USD-v1",
    val walletLabel: String = "",
    val walletAddress: String = "",
    val workspaceAdvancedMode: Boolean = false
)

class DraftMemoryStore(private val context: Context) {
    private object Keys {
        val SERVICES_QUERY = stringPreferencesKey("services_query")
        val MARKETS_QUERY = stringPreferencesKey("markets_query")
        val CATALOG_QUERY = stringPreferencesKey("catalog_query")
        val DNS_DOMAIN = stringPreferencesKey("dns_lookup_domain")
        val WORKSPACE_ADVANCED_MODE = booleanPreferencesKey("workspace_advanced_mode")

        val KYC_NAME = stringPreferencesKey("kyc_full_name")
        val KYC_EMAIL = stringPreferencesKey("kyc_email")
        val KYC_PHONE = stringPreferencesKey("kyc_phone")
        val KYC_COUNTRY = stringPreferencesKey("kyc_country")
        val KYC_DOC_TYPE = stringPreferencesKey("kyc_doc_type")
        val KYC_DOC_LAST4 = stringPreferencesKey("kyc_doc_last4")
        val KYC_STATUS = stringPreferencesKey("kyc_status")
        val KYC_UPDATED = longPreferencesKey("kyc_updated_ms")

        val FRAUD_MAX_TX = stringPreferencesKey("fraud_max_single_tx")
        val FRAUD_MAX_DAILY = stringPreferencesKey("fraud_max_daily")
        val FRAUD_MAX_BALANCE = stringPreferencesKey("fraud_max_account_balance")
        val FRAUD_UNCAPPED_MAX = booleanPreferencesKey("fraud_uncapped_max_transfers")
        val FRAUD_2FA_ABOVE = stringPreferencesKey("fraud_require_2fa_above")
        val FRAUD_REQUIRE_VERIFIED_BANK = booleanPreferencesKey("fraud_require_verified_bank")
        val FRAUD_ALLOWLIST_ONLY = booleanPreferencesKey("fraud_allowlist_only")
        val FRAUD_WEBHOOK = stringPreferencesKey("fraud_webhook")

        val TWO_FA_ENABLED = booleanPreferencesKey("two_fa_enabled")
        val TWO_FA_SECRET = stringPreferencesKey("two_fa_secret")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock_enabled")
        val LOGIN_METHOD = stringPreferencesKey("preferred_login_method")
        val TWO_FA_VERIFIED_AT = longPreferencesKey("two_fa_last_verified")

        val LEDGER_DIRECTION = stringPreferencesKey("draft_ledger_dir")
        val LEDGER_RAIL = stringPreferencesKey("draft_ledger_rail")
        val LEDGER_COUNTERPARTY = stringPreferencesKey("draft_ledger_counterparty")
        val LEDGER_AMOUNT = stringPreferencesKey("draft_ledger_amount")
        val LEDGER_CURRENCY = stringPreferencesKey("draft_ledger_currency")
        val LEDGER_SKU = stringPreferencesKey("draft_ledger_sku")
        val LEDGER_ENDPOINT = stringPreferencesKey("draft_ledger_endpoint")

        val BANK_INSTITUTION = stringPreferencesKey("draft_bank_institution")
        val BANK_TYPE = stringPreferencesKey("draft_bank_type")
        val BANK_LABEL = stringPreferencesKey("draft_bank_label")
        val BANK_MASK = stringPreferencesKey("draft_bank_mask")
        val BANK_ROUTING = stringPreferencesKey("draft_bank_routing")
        val BANK_ENDPOINT = stringPreferencesKey("draft_bank_endpoint")
        val BANK_PORTAL = stringPreferencesKey("draft_bank_portal")

        val SERVICE_NAME = stringPreferencesKey("draft_svc_name")
        val SERVICE_DESC = stringPreferencesKey("draft_svc_desc")
        val SERVICE_ENDPOINT = stringPreferencesKey("draft_svc_endpoint")
        val SERVICE_PROTOCOLS = stringPreferencesKey("draft_svc_protocols")

        val WALLET_LABEL = stringPreferencesKey("draft_wallet_label")
        val WALLET_ADDRESS = stringPreferencesKey("draft_wallet_address")
    }

    val snapshotFlow: Flow<DraftMemorySnapshot> = context.isdDraftDataStore.data.map { prefs ->
        DraftMemorySnapshot(
            servicesQuery = prefs[Keys.SERVICES_QUERY] ?: "",
            marketsQuery = prefs[Keys.MARKETS_QUERY] ?: "",
            catalogQuery = prefs[Keys.CATALOG_QUERY] ?: "",
            dnsLookupDomain = prefs[Keys.DNS_DOMAIN] ?: "genisis-hub.com",
            kycProfile = IdentityKycProfile(
                fullName = prefs[Keys.KYC_NAME] ?: "",
                email = prefs[Keys.KYC_EMAIL] ?: "",
                phone = prefs[Keys.KYC_PHONE] ?: "",
                country = prefs[Keys.KYC_COUNTRY] ?: "US",
                documentType = prefs[Keys.KYC_DOC_TYPE] ?: "Passport / Gov ID",
                documentRefLast4 = prefs[Keys.KYC_DOC_LAST4] ?: "",
                kycStatus = prefs[Keys.KYC_STATUS] ?: "NOT_SUBMITTED",
                updatedAtMillis = prefs[Keys.KYC_UPDATED] ?: 0L
            ),
            fraudConfig = FraudProtectionConfig(
                maxSingleTxUsd = prefs[Keys.FRAUD_MAX_TX] ?: "25000.00",
                maxDailyUsd = prefs[Keys.FRAUD_MAX_DAILY] ?: "100000.00",
                maxAccountBalanceUsd = prefs[Keys.FRAUD_MAX_BALANCE] ?: "10000000.00",
                uncappedMaxTransfers = prefs[Keys.FRAUD_UNCAPPED_MAX] ?: false,
                require2FaAboveUsd = prefs[Keys.FRAUD_2FA_ABOVE] ?: "1000.00",
                requireVerifiedBankForAch = prefs[Keys.FRAUD_REQUIRE_VERIFIED_BANK] ?: false,
                allowlistOnlyExternal = prefs[Keys.FRAUD_ALLOWLIST_ONLY] ?: false,
                fraudWebhookUrl = prefs[Keys.FRAUD_WEBHOOK] ?: ""
            ),
            twoFactorConfig = TwoFactorConfig(
                totpEnabled = prefs[Keys.TWO_FA_ENABLED] ?: false,
                totpSecretBase32 = prefs[Keys.TWO_FA_SECRET] ?: "",
                biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
                preferredLoginMethod = prefs[Keys.LOGIN_METHOD] ?: "Passkey / Biometric + 2FA TOTP",
                lastVerifiedMillis = prefs[Keys.TWO_FA_VERIFIED_AT] ?: 0L
            ),
            ledgerDirection = prefs[Keys.LEDGER_DIRECTION] ?: "OUTBOX",
            ledgerRail = prefs[Keys.LEDGER_RAIL] ?: "Zelle",
            ledgerCounterparty = prefs[Keys.LEDGER_COUNTERPARTY] ?: "",
            ledgerAmount = prefs[Keys.LEDGER_AMOUNT] ?: "100.00",
            ledgerCurrency = prefs[Keys.LEDGER_CURRENCY] ?: "USD",
            ledgerSku = prefs[Keys.LEDGER_SKU] ?: "SKU-ISD-001",
            ledgerEndpoint = prefs[Keys.LEDGER_ENDPOINT] ?: "https://www.zellepay.com",
            bankInstitution = prefs[Keys.BANK_INSTITUTION] ?: "",
            bankRailType = prefs[Keys.BANK_TYPE] ?: "Bank ACH",
            bankLabel = prefs[Keys.BANK_LABEL] ?: "Operating Account",
            bankMask = prefs[Keys.BANK_MASK] ?: "",
            bankRouting = prefs[Keys.BANK_ROUTING] ?: "",
            bankEndpoint = prefs[Keys.BANK_ENDPOINT] ?: "",
            bankPortal = prefs[Keys.BANK_PORTAL] ?: "",
            serviceName = prefs[Keys.SERVICE_NAME] ?: "",
            serviceDesc = prefs[Keys.SERVICE_DESC] ?: "",
            serviceEndpoint = prefs[Keys.SERVICE_ENDPOINT] ?: "",
            serviceProtocols = prefs[Keys.SERVICE_PROTOCOLS] ?: "Genisis-Hub, HTTPS, USD-v1",
            walletLabel = prefs[Keys.WALLET_LABEL] ?: "",
            walletAddress = prefs[Keys.WALLET_ADDRESS] ?: "",
            workspaceAdvancedMode = prefs[Keys.WORKSPACE_ADVANCED_MODE] ?: false
        )
    }

    suspend fun saveSearchQueries(services: String, markets: String, catalog: String) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.SERVICES_QUERY] = services
            prefs[Keys.MARKETS_QUERY] = markets
            prefs[Keys.CATALOG_QUERY] = catalog
        }
    }

    suspend fun saveDnsDomain(domain: String) {
        context.isdDraftDataStore.edit { it[Keys.DNS_DOMAIN] = domain }
    }

    suspend fun saveKycProfile(profile: IdentityKycProfile) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.KYC_NAME] = profile.fullName
            prefs[Keys.KYC_EMAIL] = profile.email
            prefs[Keys.KYC_PHONE] = profile.phone
            prefs[Keys.KYC_COUNTRY] = profile.country
            prefs[Keys.KYC_DOC_TYPE] = profile.documentType
            prefs[Keys.KYC_DOC_LAST4] = profile.documentRefLast4
            prefs[Keys.KYC_STATUS] = profile.kycStatus
            prefs[Keys.KYC_UPDATED] = profile.updatedAtMillis
        }
    }

    suspend fun saveFraudConfig(config: FraudProtectionConfig) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.FRAUD_MAX_TX] = config.maxSingleTxUsd
            prefs[Keys.FRAUD_MAX_DAILY] = config.maxDailyUsd
            prefs[Keys.FRAUD_MAX_BALANCE] = config.maxAccountBalanceUsd
            prefs[Keys.FRAUD_UNCAPPED_MAX] = config.uncappedMaxTransfers
            prefs[Keys.FRAUD_2FA_ABOVE] = config.require2FaAboveUsd
            prefs[Keys.FRAUD_REQUIRE_VERIFIED_BANK] = config.requireVerifiedBankForAch
            prefs[Keys.FRAUD_ALLOWLIST_ONLY] = config.allowlistOnlyExternal
            prefs[Keys.FRAUD_WEBHOOK] = config.fraudWebhookUrl
        }
    }

    suspend fun saveTwoFactorConfig(config: TwoFactorConfig) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.TWO_FA_ENABLED] = config.totpEnabled
            prefs[Keys.TWO_FA_SECRET] = config.totpSecretBase32
            prefs[Keys.BIOMETRIC_LOCK] = config.biometricLockEnabled
            prefs[Keys.LOGIN_METHOD] = config.preferredLoginMethod
            prefs[Keys.TWO_FA_VERIFIED_AT] = config.lastVerifiedMillis
        }
    }

    suspend fun saveLedgerDraft(
        direction: String,
        rail: String,
        counterparty: String,
        amount: String,
        currency: String,
        sku: String,
        endpoint: String
    ) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.LEDGER_DIRECTION] = direction
            prefs[Keys.LEDGER_RAIL] = rail
            prefs[Keys.LEDGER_COUNTERPARTY] = counterparty
            prefs[Keys.LEDGER_AMOUNT] = amount
            prefs[Keys.LEDGER_CURRENCY] = currency
            prefs[Keys.LEDGER_SKU] = sku
            prefs[Keys.LEDGER_ENDPOINT] = endpoint
        }
    }

    suspend fun saveBankDraft(
        institution: String,
        railType: String,
        label: String,
        mask: String,
        routing: String,
        endpoint: String,
        portal: String
    ) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.BANK_INSTITUTION] = institution
            prefs[Keys.BANK_TYPE] = railType
            prefs[Keys.BANK_LABEL] = label
            prefs[Keys.BANK_MASK] = mask
            prefs[Keys.BANK_ROUTING] = routing
            prefs[Keys.BANK_ENDPOINT] = endpoint
            prefs[Keys.BANK_PORTAL] = portal
        }
    }

    suspend fun saveServiceDraft(name: String, desc: String, endpoint: String, protocols: String) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.SERVICE_NAME] = name
            prefs[Keys.SERVICE_DESC] = desc
            prefs[Keys.SERVICE_ENDPOINT] = endpoint
            prefs[Keys.SERVICE_PROTOCOLS] = protocols
        }
    }

    suspend fun saveWalletDraft(label: String, address: String) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.WALLET_LABEL] = label
            prefs[Keys.WALLET_ADDRESS] = address
        }
    }

    suspend fun saveWorkspaceAdvancedMode(enabled: Boolean) {
        context.isdDraftDataStore.edit { prefs ->
            prefs[Keys.WORKSPACE_ADVANCED_MODE] = enabled
        }
    }
}
