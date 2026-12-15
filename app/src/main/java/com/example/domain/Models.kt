package com.example.domain

data class UsdService(
    val id: Long = 0L,
    val name: String,
    val description: String,
    val endpoint: String,
    val fallbackUrl: String? = null,
    val protocols: List<String>,
    val connectorKind: String = CONNECTOR_USD_SERVICE,
    val linkedProfileId: String? = null,
    val lastUpdatedMillis: Long
) {
    companion object {
        const val CONNECTOR_USD_SERVICE = "USD_SERVICE"
        const val CONNECTOR_GENISIS_WEB = "GENISIS_HUB_WEB"
        const val CONNECTOR_GENISIS_APP = "GENISIS_HUB_APP"
    }
}

sealed interface EndpointProbeState {
    data object Idle : EndpointProbeState
    data object Probing : EndpointProbeState
    data class Reachable(val statusCode: Int, val latencyMs: Long) : EndpointProbeState
    data class LinkedReady(val detail: String) : EndpointProbeState
    data class Unreachable(val reason: String) : EndpointProbeState
}

data class WalletConfigProfile(
    val id: String,
    val name: String,
    val chainId: Int,
    val rpcEndpoints: List<String>,
    val network: String,
    val addressLabel: String,
    val cloneFeatureEnabled: Boolean,
    val multiSigEnabled: Boolean,
    val backupEnabled: Boolean,
    val isClone: Boolean,
    val clonedFromId: String?,
    val createdAtMillis: Long
)

data class DefenseProtocol(
    val name: String,
    val description: String,
    val badge: String
)

data class SupportedVersionEntry(
    val versionRange: String,
    val supported: Boolean,
    val statusNote: String
)

object GenisisHubEndpoints {
    const val WEB_URL = "https://genisis-hub.com"
    const val APP_DEEP_LINK = "genisis-hub-app://connect"
    const val APP_WEB_FALLBACK = "https://genisis-hub.com/app"
    const val MORPHIUS_USD_URL = "https://morphiususd.base44.app"
    const val TECHBID_URL = "https://techbid.com"
    const val BTC_GENISIS_RPC = "https://rpc.btc.genisis-hub.com"
    const val ALGOFLOWS_APP_URL = "https://algoflows.app"
    const val WWW2_PORTAL = "https://www2.genisis-hub.com"
    const val W3_STANDARD_URL = "https://www.w3.org"
    const val POLYGON_RPC_URL = "https://polygon-rpc.com"
    const val UNISWAP_APP_URL = "https://app.uniswap.org"
    const val ALCHEMY_URL = "https://www.alchemy.com"
    const val AHREFS_DEV_URL = "https://ahrefs.com/api"
    const val TREASURY_API_URL = "https://api.fiscaldata.treasury.gov/services/api/fiscal_service/v2/accounting/od/avg_interest_rates?sort=-record_date&page[size]=10"
}

object VaultNetSecurityCatalog {
    const val POLICY_STANDARD = "VaultNet QSL-1.0"
    const val RESPONSE_SLA = "Within 4 hours"
    const val REPORT_CHANNEL = "security@qisdhm.io"
    const val AUDIT_METHOD = "token-layer.md + harmonic chain analysis"

    val defenseProtocols: List<DefenseProtocol> = listOf(
        DefenseProtocol(
            name = "Multisig Ownership Lock",
            description = "Critical contract functions gated behind multisig quorum",
            badge = "QUORUM"
        ),
        DefenseProtocol(
            name = "RDAP-based Identity Resolution",
            description = "Cross-chain node verification via .well-known/rdap.json",
            badge = "RDAP"
        ),
        DefenseProtocol(
            name = "Glyphproof Attestation",
            description = "All sovereign modules include hash-sealed glyph verification",
            badge = "SEALED"
        ),
        DefenseProtocol(
            name = "Signature Validation Layer",
            description = "Auth headers require signed origin from QISDHM node",
            badge = "QISDHM"
        ),
        DefenseProtocol(
            name = "Fork Nullifier Trigger",
            description = "Unauthorized forks invoke symbolic resonance and repo lockdown",
            badge = "GUARD"
        ),
        DefenseProtocol(
            name = "Genisis Hub Bridge Attestation",
            description = "Validates outbound connector handshakes to genisis-hub.com and genisis-hub-app",
            badge = "HUB-LINK"
        )
    )

    val supportedVersions: List<SupportedVersionEntry> = listOf(
        SupportedVersionEntry("5.1.x", true, "Active security updates"),
        SupportedVersionEntry("5.0.x", false, "End of life"),
        SupportedVersionEntry("4.0.x", true, "Active LTS support"),
        SupportedVersionEntry("< 4.0", false, "Unsupported legacy")
    )

    val zeroDayTargets: List<String> = listOf(
        "ISDH token transfer contracts",
        "Glyph-sealed VaultNet RPC endpoints",
        "Wallet UI mutation scripts",
        "Genisis Hub connector handshakes"
    )
}
