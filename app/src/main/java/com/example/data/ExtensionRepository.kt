package com.example.data

import com.example.domain.ChainSpec
import com.example.domain.EndpointProbeState
import com.example.domain.GenisisHubEndpoints
import com.example.domain.ProtocolCatalogSeed
import com.example.domain.UsdMetadataValidator
import com.example.domain.UsdService
import com.example.domain.UsdValidationResult
import com.example.domain.WalletConfigProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class ExtensionRepository(
    private val usdServiceDao: UsdServiceDao,
    private val walletConfigDao: WalletConfigDao,
    private val chainSpecDao: ChainSpecDao
) {
    val services: Flow<List<UsdService>> =
        usdServiceDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val profiles: Flow<List<WalletConfigProfile>> =
        walletConfigDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val chainSpecs: Flow<List<ChainSpec>> =
        chainSpecDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()
        if (walletConfigDao.count() == 0) {
            walletConfigDao.insert(
                WalletConfigEntity(
                    id = "isd-universal-primary",
                    name = "ISD Universal Wallet",
                    chainId = 7832,
                    rpcSerialized = "https://rpc.isd-blockchain.net",
                    network = "ISD",
                    addressLabel = "0x123456789abcdef",
                    cloneFeatureEnabled = true,
                    multiSigEnabled = true,
                    backupEnabled = true,
                    isClone = false,
                    clonedFromId = null,
                    createdAtMillis = now
                )
            )
        }

        if (chainSpecDao.count() == 0) {
            chainSpecDao.insertAll(
                ProtocolCatalogSeed.defaultChains.map { spec ->
                    ChainSpecEntity(
                        name = spec.name,
                        symbol = spec.symbol,
                        chainId = spec.chainId,
                        family = spec.family,
                        rpcUrl = spec.rpcUrl,
                        explorerUrl = spec.explorerUrl,
                        notes = spec.notes,
                        isCustom = false
                    )
                }
            )
        }

        val existingEndpoints = usdServiceDao.getAllEndpoints().toSet()
        val missingSeedEntities = buildList {
            if (GenisisHubEndpoints.WEB_URL !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "Genisis Hub Web Connector",
                        description = "Primary web bridge to genisis-hub.com for USD service discovery and ISD profile sync.",
                        endpoint = GenisisHubEndpoints.WEB_URL,
                        fallbackUrl = null,
                        protocolsSerialized = "Genisis-Hub|HTTPS|USD-v1",
                        connectorKind = UsdService.CONNECTOR_GENISIS_WEB,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now
                    )
                )
            }
            if (GenisisHubEndpoints.APP_DEEP_LINK !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "Genisis Hub App Connector",
                        description = "Native companion bridge to genisis-hub-app with automatic genisis-hub.com fallback.",
                        endpoint = GenisisHubEndpoints.APP_DEEP_LINK,
                        fallbackUrl = GenisisHubEndpoints.APP_WEB_FALLBACK,
                        protocolsSerialized = "genisis-hub-app|DeepLink|USD-v1",
                        connectorKind = UsdService.CONNECTOR_GENISIS_APP,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_000L
                    )
                )
            }
            if ("https://rpc.isd-blockchain.net" !in existingEndpoints && usdServiceDao.count() == 0) {
                add(
                    UsdServiceEntity(
                        name = "ISD Universal RPC Gateway",
                        description = "Primary ISD Chain 7832 metadata and JSON-RPC service endpoint.",
                        endpoint = "https://rpc.isd-blockchain.net",
                        fallbackUrl = null,
                        protocolsSerialized = "JSON-RPC|HTTPS|USD-v1",
                        connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 60_000L
                    )
                )
                add(
                    UsdServiceEntity(
                        name = "VaultNet RDAP Identity Resolver",
                        description = "Cross-chain node verification endpoint via .well-known/rdap.json.",
                        endpoint = "https://rdap.qisdhm.io/.well-known/rdap.json",
                        fallbackUrl = null,
                        protocolsSerialized = "RDAP|REST|QSL-1.0",
                        connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 3_600_000L
                    )
                )
                add(
                    UsdServiceEntity(
                        name = "QISDHM Glyphproof Attestation",
                        description = "Signed origin verification and hash-sealed glyph attestation service.",
                        endpoint = "https://attest.qisdhm.io/v1/glyphproof",
                        fallbackUrl = null,
                        protocolsSerialized = "QISDHM|Glyphproof|HTTPS",
                        connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 7_200_000L
                    )
                )
            }
        }
        if (missingSeedEntities.isNotEmpty()) {
            usdServiceDao.insertAll(missingSeedEntities)
        }
    }

    suspend fun saveChainSpec(spec: ChainSpec) {
        chainSpecDao.insert(
            ChainSpecEntity(
                id = spec.id,
                name = spec.name.trim(),
                symbol = spec.symbol.trim(),
                chainId = spec.chainId.trim(),
                family = spec.family.trim(),
                rpcUrl = spec.rpcUrl.trim(),
                explorerUrl = spec.explorerUrl.trim(),
                notes = spec.notes.trim(),
                isCustom = spec.isCustom || spec.id == 0L
            )
        )
    }

    suspend fun deleteChainSpec(id: Long) {
        chainSpecDao.deleteById(id)
    }

    suspend fun addChainAsConnector(spec: ChainSpec, activeProfileId: String?): Boolean {
        if (!UsdMetadataValidator.isValidUri(spec.rpcUrl)) return false
        val existing = usdServiceDao.getAllEndpoints()
        if (spec.rpcUrl in existing) return false
        usdServiceDao.insert(
            UsdServiceEntity(
                name = "${spec.name} RPC",
                description = "${spec.family} (${spec.symbol}) · Chain ID ${spec.chainId}. ${spec.notes}".trim(),
                endpoint = spec.rpcUrl,
                fallbackUrl = spec.explorerUrl.takeIf { UsdMetadataValidator.isValidUri(it) },
                protocolsSerialized = "${spec.family}|Chain-${spec.chainId}|HTTPS",
                connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                linkedProfileId = activeProfileId,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun addService(
        rawName: String,
        rawDescription: String,
        rawEndpoint: String,
        rawProtocols: String,
        activeProfileId: String?
    ): UsdValidationResult {
        val validation = UsdMetadataValidator.validate(
            rawName = rawName,
            rawDescription = rawDescription,
            rawEndpoint = rawEndpoint,
            rawProtocols = rawProtocols
        )
        if (validation is UsdValidationResult.Valid) {
            val connectorKind = when {
                validation.endpoint.startsWith("genisis-hub-app://", ignoreCase = true) ->
                    UsdService.CONNECTOR_GENISIS_APP
                validation.endpoint.contains("genisis-hub.com", ignoreCase = true) ->
                    UsdService.CONNECTOR_GENISIS_WEB
                else -> UsdService.CONNECTOR_USD_SERVICE
            }
            val fallback = if (connectorKind == UsdService.CONNECTOR_GENISIS_APP) {
                GenisisHubEndpoints.APP_WEB_FALLBACK
            } else {
                null
            }
            usdServiceDao.insert(
                UsdServiceEntity(
                    name = validation.name,
                    description = validation.description,
                    endpoint = validation.endpoint,
                    fallbackUrl = fallback,
                    protocolsSerialized = validation.protocols.joinToString("|"),
                    connectorKind = connectorKind,
                    linkedProfileId = activeProfileId,
                    lastUpdatedMillis = System.currentTimeMillis()
                )
            )
        }
        return validation
    }

    suspend fun linkServiceToProfile(serviceId: Long, profileId: String?) {
        usdServiceDao.updateLinkedProfile(
            serviceId = serviceId,
            profileId = profileId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun linkAllToProfile(profileId: String) {
        usdServiceDao.linkAllToProfile(
            profileId = profileId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteService(id: Long) {
        usdServiceDao.deleteById(id)
    }

    suspend fun cloneProfile(source: WalletConfigProfile): WalletConfigProfile {
        val timestamp = System.currentTimeMillis()
        val cloned = WalletConfigEntity(
            id = "clone-$timestamp",
            name = "${source.name} (Clone)",
            chainId = source.chainId,
            rpcSerialized = source.rpcEndpoints.joinToString("|"),
            network = source.network,
            addressLabel = source.addressLabel,
            cloneFeatureEnabled = source.cloneFeatureEnabled,
            multiSigEnabled = source.multiSigEnabled,
            backupEnabled = source.backupEnabled,
            isClone = true,
            clonedFromId = source.id,
            createdAtMillis = timestamp
        )
        walletConfigDao.insert(cloned)
        return cloned.toDomain()
    }

    suspend fun deleteClone(id: String) {
        walletConfigDao.deleteCloneById(id)
    }

    suspend fun probeEndpoint(endpoint: String, fallbackUrl: String? = null): EndpointProbeState =
        withContext(Dispatchers.IO) {
            if (!UsdMetadataValidator.isValidUri(endpoint)) {
                return@withContext EndpointProbeState.Unreachable("Invalid endpoint URI")
            }
            if (endpoint.startsWith("genisis-hub-app://", ignoreCase = true)) {
                if (!fallbackUrl.isNullOrBlank()) {
                    val webProbe = probeHttp(fallbackUrl)
                    if (webProbe is EndpointProbeState.Reachable) {
                        return@withContext EndpointProbeState.LinkedReady(
                            "App deep-link + genisis-hub.com ready (HTTP ${webProbe.statusCode} · ${webProbe.latencyMs}ms)"
                        )
                    }
                }
                return@withContext EndpointProbeState.LinkedReady("App deep-link connector ready (fallback: genisis-hub.com)")
            }
            if (endpoint.startsWith("ws://") || endpoint.startsWith("wss://")) {
                return@withContext EndpointProbeState.LinkedReady("WebSocket URI validated")
            }
            probeHttp(endpoint)
        }

    private fun probeHttp(urlText: String): EndpointProbeState {
        val start = System.currentTimeMillis()
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlText).openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 4500
                readTimeout = 4500
                instanceFollowRedirects = true
            }
            var code = connection.responseCode
            if (code == HttpURLConnection.HTTP_BAD_METHOD) {
                connection.disconnect()
                connection = (URL(urlText).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4500
                    readTimeout = 4500
                    instanceFollowRedirects = true
                }
                code = connection.responseCode
            }
            val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            EndpointProbeState.Reachable(statusCode = code, latencyMs = latency)
        } catch (e: Exception) {
            EndpointProbeState.Unreachable(e.localizedMessage ?: "Host unreachable")
        } finally {
            connection?.disconnect()
        }
    }
}
