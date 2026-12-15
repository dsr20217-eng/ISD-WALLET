package com.example.data

import com.example.domain.BankRailAccount
import com.example.domain.BitcoinMempoolSnapshot
import com.example.domain.ChainSpec
import com.example.domain.EndpointProbeState
import com.example.domain.GenisisHubEndpoints
import com.example.domain.MarketAssetTicker
import com.example.domain.PaymentLedgerEntry
import com.example.domain.PipelineEntry
import com.example.domain.ProofOfReceiptHasher
import com.example.domain.ProtocolCatalogSeed
import com.example.domain.RailOperationLog
import com.example.domain.RdapDomainRecord
import com.example.domain.RpcChainTelemetry
import com.example.domain.TreasuryRateEntry
import com.example.domain.UsdMetadataValidator
import com.example.domain.UsdService
import com.example.domain.UsdValidationResult
import com.example.domain.WalletAccount
import com.example.domain.WalletConfigProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExtensionRepository(
    private val usdServiceDao: UsdServiceDao,
    private val walletConfigDao: WalletConfigDao,
    private val chainSpecDao: ChainSpecDao,
    private val walletAccountDao: WalletAccountDao,
    private val bankRailDao: BankRailDao,
    private val railOperationLogDao: RailOperationLogDao,
    private val paymentLedgerDao: PaymentLedgerDao,
    private val pipelineDao: PipelineDao
) {
    val services: Flow<List<UsdService>> =
        usdServiceDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val profiles: Flow<List<WalletConfigProfile>> =
        walletConfigDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val chainSpecs: Flow<List<ChainSpec>> =
        chainSpecDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val walletAccounts: Flow<List<WalletAccount>> =
        walletAccountDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val bankRails: Flow<List<BankRailAccount>> =
        bankRailDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val railLogs: Flow<List<RailOperationLog>> =
        railOperationLogDao.observeRecent().map { rows -> rows.map { it.toDomain() } }

    val ledgerEntries: Flow<List<PaymentLedgerEntry>> =
        paymentLedgerDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    val pipelines: Flow<List<PipelineEntry>> =
        pipelineDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun ensureSeeded(primaryKeystoreAddress: String) {
        val now = System.currentTimeMillis()
        if (walletConfigDao.count() == 0) {
            walletConfigDao.insert(
                WalletConfigEntity(
                    id = "isd-universal-primary",
                    name = "ISD Universal Wallet",
                    chainId = 7832,
                    rpcSerialized = "https://rpc.isd-blockchain.net",
                    network = "ISD",
                    addressLabel = primaryKeystoreAddress,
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

        val existingWalletLabels = walletAccountDao.getAllLabels().toSet()
        val missingTokenWallets = buildList {
            if ("ISD KeyStore ETH" !in existingWalletLabels && "ISD Universal Reference" !in existingWalletLabels) {
                add(
                    WalletAccountEntity(
                        label = "ISD KeyStore ETH",
                        address = primaryKeystoreAddress,
                        networkName = "Ethereum Mainnet",
                        chainId = "1",
                        rpcUrl = "https://eth.llamarpc.com",
                        nativeSymbol = "ETH",
                        contractAddress = "",
                        tokenDecimals = 18,
                        lastKnownBalance = "Live RPC · Tap Sync",
                        isLocalKeyProtected = true,
                        createdAtMillis = now
                    )
                )
            }
            if ("USDC Settlement Watch" !in existingWalletLabels) {
                add(
                    WalletAccountEntity(
                        label = "USDC Settlement Watch",
                        address = primaryKeystoreAddress,
                        networkName = "Ethereum Mainnet",
                        chainId = "1",
                        rpcUrl = "https://eth.llamarpc.com",
                        nativeSymbol = "USDC",
                        contractAddress = "0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48",
                        tokenDecimals = 6,
                        lastKnownBalance = "ERC-20 · Live RPC",
                        isLocalKeyProtected = true,
                        createdAtMillis = now - 100L
                    )
                )
            }
            if ("Tether (USDT) Watch" !in existingWalletLabels) {
                add(
                    WalletAccountEntity(
                        label = "Tether (USDT) Watch",
                        address = primaryKeystoreAddress,
                        networkName = "Ethereum Mainnet",
                        chainId = "1",
                        rpcUrl = "https://eth.llamarpc.com",
                        nativeSymbol = "USDT",
                        contractAddress = "0xdAC17F958D2ee523a2206206994597C13D831ec7",
                        tokenDecimals = 6,
                        lastKnownBalance = "ERC-20 · Live RPC",
                        isLocalKeyProtected = true,
                        createdAtMillis = now - 200L
                    )
                )
            }
            if ("Chainlink (LINK) Watch" !in existingWalletLabels) {
                add(
                    WalletAccountEntity(
                        label = "Chainlink (LINK) Watch",
                        address = primaryKeystoreAddress,
                        networkName = "Ethereum Mainnet",
                        chainId = "1",
                        rpcUrl = "https://eth.llamarpc.com",
                        nativeSymbol = "LINK",
                        contractAddress = "0x514910771AF9Ca656af840dff83E8264EcF986CA",
                        tokenDecimals = 18,
                        lastKnownBalance = "ERC-20 · Live RPC",
                        isLocalKeyProtected = true,
                        createdAtMillis = now - 300L
                    )
                )
            }
        }
        missingTokenWallets.forEach { walletAccountDao.insert(it) }

        val existingRoutingCodes = bankRailDao.getAllRoutingCodes().toSet()
        if ("123000220 · USBKU44IMT" !in existingRoutingCodes) {
            bankRailDao.insert(
                BankRailEntity(
                    institutionName = "U.S. Bank Primary Deposit & Withdraw",
                    railType = "Bank ACH",
                    accountLabel = "Main Deposit & Withdraw Account",
                    accountMask = "7914",
                    routingCode = "123000220 · USBKU44IMT",
                    endpointUrl = "https://production.plaid.com/link/token/create",
                    portalUrl = "https://www.usbank.com",
                    currency = "USD",
                    lastStatus = "Production ACH Rail · Set Secrets to execute",
                    isPrimaryRail = true,
                    updatedAtMillis = now
                )
            )
        }
        if ("091000220 · USBKU44IMT" !in existingRoutingCodes) {
            bankRailDao.insert(
                BankRailEntity(
                    institutionName = "U.S. Bank Treasury & Wire",
                    railType = "Bank ACH",
                    accountLabel = "Secondary Wire & Payroll Settlement",
                    accountMask = "7914",
                    routingCode = "091000220 · USBKU44IMT",
                    endpointUrl = "https://api.stripe.com/v1/balance",
                    portalUrl = "https://www.usbank.com",
                    currency = "USD",
                    lastStatus = "Production Wire / Stripe · Set Secrets to execute",
                    isPrimaryRail = false,
                    updatedAtMillis = now - 500L
                )
            )
        }
        if ("ZELLE-USBANK" !in existingRoutingCodes) {
            bankRailDao.insert(
                BankRailEntity(
                    institutionName = "Zelle P2P & Bank Transfer",
                    railType = "Zelle Transfer",
                    accountLabel = "Instant Send & Receive (U.S. Bank ••••7914)",
                    accountMask = "7914",
                    routingCode = "ZELLE-USBANK",
                    endpointUrl = "https://www.zellepay.com",
                    portalUrl = "https://www.usbank.com/online-and-mobile-banking/zelle.html",
                    currency = "USD",
                    lastStatus = "Production Zelle Portal & Ledger Ready",
                    isPrimaryRail = false,
                    updatedAtMillis = now - 600L
                )
            )
        }
        if (bankRailDao.count() <= 3) {
            if ("PLAID-PROD" !in existingRoutingCodes && "PLAID-SANDBOX" !in existingRoutingCodes) {
                bankRailDao.insert(
                    BankRailEntity(
                        institutionName = "Plaid Production Link API",
                        railType = "Plaid Link",
                        accountLabel = "Production Bank Aggregation",
                        accountMask = "LINK",
                        routingCode = "PLAID-PROD",
                        endpointUrl = "https://production.plaid.com/link/token/create",
                        portalUrl = "https://plaid.com",
                        currency = "USD",
                        lastStatus = "Production Ready (Secrets Panel)",
                        updatedAtMillis = now - 800L
                    )
                )
            }
            if ("STRIPE-V1" !in existingRoutingCodes) {
                bankRailDao.insert(
                    BankRailEntity(
                        institutionName = "Stripe Treasury & Transfers",
                        railType = "Stripe Rail",
                        accountLabel = "Merchant & Payroll Balance",
                        accountMask = "ACCT",
                        routingCode = "STRIPE-V1",
                        endpointUrl = "https://api.stripe.com/v1/balance",
                        portalUrl = "https://dashboard.stripe.com",
                        currency = "USD",
                        lastStatus = "Ready (Secrets Panel)",
                        updatedAtMillis = now - 1_000L
                    )
                )
            }
            if ("COINBASE-V2" !in existingRoutingCodes) {
                bankRailDao.insert(
                    BankRailEntity(
                        institutionName = "Coinbase Exchange",
                        railType = "Exchange Bridge",
                        accountLabel = "Spot Currency Reference",
                        accountMask = "PUB",
                        routingCode = "COINBASE-V2",
                        endpointUrl = "https://api.coinbase.com/v2/currencies",
                        portalUrl = "https://www.coinbase.com",
                        currency = "USD",
                        lastStatus = "Public API Ready",
                        updatedAtMillis = now - 2_000L
                    )
                )
            }
        }

        val existingPipelineTargets = pipelineDao.getAllTargets().toSet()
        val missingPipelines = buildList {
            if ("https://api.github.com/repos/dsr20217-eng/ISD-Wallet-Extension/actions/runs" !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "GitHub Actions · ISD-Wallet-Extension",
                        pipelineType = "GITHUB_ACTIONS",
                        targetUrl = "https://api.github.com/repos/dsr20217-eng/ISD-Wallet-Extension/actions/runs",
                        branchOrEnv = "main",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex("github-actions-isd").take(16),
                        lastSummary = "Fetch latest workflow runs from GitHub Actions API",
                        updatedAtMillis = now
                    )
                )
            }
            if (GenisisHubEndpoints.WEB_URL !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "Genisis Hub Tunnel Bridge",
                        pipelineType = "TUNNEL_BRIDGE",
                        targetUrl = GenisisHubEndpoints.WEB_URL,
                        branchOrEnv = "production",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex(GenisisHubEndpoints.WEB_URL).take(16),
                        lastSummary = "Verify HTTPS tunnel latency & bridge availability",
                        updatedAtMillis = now - 1_000L
                    )
                )
            }
            if (GenisisHubEndpoints.MORPHIUS_USD_URL !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "Morphius USD Tunnel",
                        pipelineType = "TUNNEL_BRIDGE",
                        targetUrl = GenisisHubEndpoints.MORPHIUS_USD_URL,
                        branchOrEnv = "production",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex(GenisisHubEndpoints.MORPHIUS_USD_URL).take(16),
                        lastSummary = "Verify morphiususd.base44.app tunnel connectivity",
                        updatedAtMillis = now - 1_500L
                    )
                )
            }
            if (GenisisHubEndpoints.TECHBID_URL !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "TechBid Service Tunnel",
                        pipelineType = "TUNNEL_BRIDGE",
                        targetUrl = GenisisHubEndpoints.TECHBID_URL,
                        branchOrEnv = "production",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex(GenisisHubEndpoints.TECHBID_URL).take(16),
                        lastSummary = "Verify techbid.com tunnel & service endpoint",
                        updatedAtMillis = now - 1_800L
                    )
                )
            }
            if ("local://manifest-verifier" !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "Local SHA-256 Manifest Verification",
                        pipelineType = "LOCAL_VERIFY",
                        targetUrl = "local://manifest-verifier",
                        branchOrEnv = "release",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex("local-verify").take(16),
                        lastSummary = "Verify active ISD config, connectors, and SHA-256 ledger digests",
                        updatedAtMillis = now - 2_000L
                    )
                )
            }
            if (GenisisHubEndpoints.ALGOFLOWS_APP_URL !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "AlgoFlows App Engine Pipeline",
                        pipelineType = "TUNNEL_BRIDGE",
                        targetUrl = GenisisHubEndpoints.ALGOFLOWS_APP_URL,
                        branchOrEnv = "production",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex(GenisisHubEndpoints.ALGOFLOWS_APP_URL).take(16),
                        lastSummary = "Verify algoflows.app execution engine & HTTPS connectivity",
                        updatedAtMillis = now - 2_200L
                    )
                )
            }
            if (GenisisHubEndpoints.BTC_GENISIS_RPC !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "Genisis Bitcoin RPC Tunnel",
                        pipelineType = "TUNNEL_BRIDGE",
                        targetUrl = GenisisHubEndpoints.BTC_GENISIS_RPC,
                        branchOrEnv = "mainnet",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex(GenisisHubEndpoints.BTC_GENISIS_RPC).take(16),
                        lastSummary = "Verify rpc.btc.genisis-hub.com node reachability",
                        updatedAtMillis = now - 2_400L
                    )
                )
            }
            if ("https://dns.google/resolve?name=genisis-hub.com&type=A" !in existingPipelineTargets) {
                add(
                    PipelineEntity(
                        name = "DNS-over-HTTPS / ICANN RDAP Tunnel",
                        pipelineType = "TUNNEL_BRIDGE",
                        targetUrl = "https://dns.google/resolve?name=genisis-hub.com&type=A",
                        branchOrEnv = "dns-live",
                        lastStatus = "READY",
                        lastRunHash = ProofOfReceiptHasher.sha256Hex("doh-rdap").take(16),
                        lastSummary = "Live DNS resolution for genisis-hub.com across Web1/Web2/Web3",
                        updatedAtMillis = now - 2_600L
                    )
                )
            }
        }
        if (missingPipelines.isNotEmpty()) {
            pipelineDao.insertAll(missingPipelines)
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
            if (GenisisHubEndpoints.MORPHIUS_USD_URL !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "Morphius USD (base44.app)",
                        description = "Morphius USD production web app connector linked to ISD Chain 7832 & banking rails.",
                        endpoint = GenisisHubEndpoints.MORPHIUS_USD_URL,
                        fallbackUrl = null,
                        protocolsSerialized = "Morphius-USD|HTTPS|USD-v1",
                        connectorKind = UsdService.CONNECTOR_GENISIS_WEB,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_200L
                    )
                )
            }
            if (GenisisHubEndpoints.TECHBID_URL !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "TechBid Commerce Connector",
                        description = "TechBid marketplace, SKU settlement, and payment receipt connector.",
                        endpoint = GenisisHubEndpoints.TECHBID_URL,
                        fallbackUrl = null,
                        protocolsSerialized = "TechBid|HTTPS|SKU-Receipts",
                        connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_400L
                    )
                )
            }
            if (GenisisHubEndpoints.BTC_GENISIS_RPC !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "Genisis Hub Bitcoin RPC",
                        description = "Dedicated Bitcoin JSON-RPC connector at rpc.btc.genisis-hub.com.",
                        endpoint = GenisisHubEndpoints.BTC_GENISIS_RPC,
                        fallbackUrl = "https://blockstream.info/api",
                        protocolsSerialized = "Bitcoin-RPC|Genisis-Hub|HTTPS",
                        connectorKind = UsdService.CONNECTOR_GENISIS_WEB,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_500L
                    )
                )
            }
            if (GenisisHubEndpoints.ALGOFLOWS_APP_URL !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "AlgoFlows App Engine",
                        description = "AlgoFlows automation, Web1/2/3 execution & CI/CD orchestration portal.",
                        endpoint = GenisisHubEndpoints.ALGOFLOWS_APP_URL,
                        fallbackUrl = null,
                        protocolsSerialized = "AlgoFlows|AppEngine|HTTPS",
                        connectorKind = UsdService.CONNECTOR_GENISIS_WEB,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_600L
                    )
                )
            }
            if (GenisisHubEndpoints.POLYGON_RPC_URL !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "Polygon PoS & Uniswap Web3",
                        description = "Public Polygon EVM RPC paired with Uniswap v3 DEX & Alchemy infrastructure.",
                        endpoint = GenisisHubEndpoints.POLYGON_RPC_URL,
                        fallbackUrl = GenisisHubEndpoints.UNISWAP_APP_URL,
                        protocolsSerialized = "Polygon|Uniswap|Web3-RPC",
                        connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_700L
                    )
                )
            }
            if (GenisisHubEndpoints.TREASURY_API_URL !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "U.S. Treasury Fiscal Data API",
                        description = "Live U.S. Treasury average interest rates & public securities JSON API.",
                        endpoint = GenisisHubEndpoints.TREASURY_API_URL,
                        fallbackUrl = "https://fiscaldata.treasury.gov",
                        protocolsSerialized = "Treasury|REST|Fed-Data",
                        connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_800L
                    )
                )
            }
            if ("https://rdap.org/domain/genisis-hub.com" !in existingEndpoints) {
                add(
                    UsdServiceEntity(
                        name = "ICANN RDAP & DNS Infrastructure",
                        description = "Live ICANN RDAP domain lookups, Cloudflare DoH, GoDaddy & Namecheap DNS routing.",
                        endpoint = "https://rdap.org/domain/genisis-hub.com",
                        fallbackUrl = "https://www.w3.org",
                        protocolsSerialized = "ICANN-RDAP|DNS|Web1-Web2-Web3",
                        connectorKind = UsdService.CONNECTOR_USD_SERVICE,
                        linkedProfileId = "isd-universal-primary",
                        lastUpdatedMillis = now - 1_900L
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

    suspend fun createLedgerDraft(
        direction: String = "OUTBOX",
        railOrNetwork: String,
        counterparty: String,
        amount: String,
        currency: String,
        skuCode: String,
        endpointUrl: String
    ): PaymentLedgerEntry {
        val now = System.currentTimeMillis()
        val cleanDirection = if (direction.equals("INBOX", ignoreCase = true)) "INBOX" else "OUTBOX"
        val serial = ProofOfReceiptHasher.generateSerialNumber(now)
        val cleanSku = skuCode.trim().ifBlank { "SKU-ISD-001" }
        val txHash = "0x" + ProofOfReceiptHasher.sha256Hex("$serial|$cleanSku|$counterparty|$amount|$now")
        val proofHash = ProofOfReceiptHasher.computeReceiptProofHash(
            serialNumber = serial,
            txHash = txHash,
            skuCode = cleanSku,
            direction = cleanDirection,
            railOrNetwork = railOrNetwork.trim(),
            counterparty = counterparty.trim(),
            amount = amount.trim(),
            currency = currency.trim().ifBlank { "USD" },
            timestampMillis = now
        )
        val entity = PaymentLedgerEntity(
            direction = cleanDirection,
            railOrNetwork = railOrNetwork.trim(),
            counterparty = counterparty.trim(),
            amount = amount.trim(),
            currency = currency.trim().ifBlank { "USD" },
            skuCode = cleanSku,
            serialNumber = serial,
            txHash = txHash,
            receiptProofHash = proofHash,
            endpointUrl = endpointUrl.trim(),
            status = "DRAFT",
            responsePayload = "Saved to $cleanDirection with SHA-256 receipt proof",
            timestampMillis = now
        )
        val id = paymentLedgerDao.insert(entity)
        return entity.copy(id = id).toDomain()
    }

    suspend fun dispatchOutboxEntry(entry: PaymentLedgerEntry): Pair<Boolean, String> {
        val (ok, responseText) = NetworkClient.dispatchPaymentReceipt(entry)
        val updatedEntry = PaymentLedgerEntity(
            id = entry.id,
            direction = entry.direction,
            railOrNetwork = entry.railOrNetwork,
            counterparty = entry.counterparty,
            amount = entry.amount,
            currency = entry.currency,
            skuCode = entry.skuCode,
            serialNumber = entry.serialNumber,
            txHash = entry.txHash,
            receiptProofHash = entry.receiptProofHash,
            endpointUrl = entry.endpointUrl,
            status = when {
                !ok -> "FAILED"
                entry.direction == "INBOX" -> "REQUESTED"
                else -> "DISPATCHED"
            },
            responsePayload = responseText,
            timestampMillis = entry.timestampMillis
        )
        paymentLedgerDao.insert(updatedEntry)

        if (entry.direction == "OUTBOX") {
            // Record corresponding Inbox receipt trace
            val inboxNow = System.currentTimeMillis()
            val inboxSerial = ProofOfReceiptHasher.generateSerialNumber(inboxNow)
            val inboxTxHash = "0x" + ProofOfReceiptHasher.sha256Hex("${entry.txHash}|$responseText|$inboxNow")
            val inboxProof = ProofOfReceiptHasher.computeReceiptProofHash(
                serialNumber = inboxSerial,
                txHash = inboxTxHash,
                skuCode = entry.skuCode,
                direction = "INBOX",
                railOrNetwork = entry.railOrNetwork,
                counterparty = entry.counterparty,
                amount = entry.amount,
                currency = entry.currency,
                timestampMillis = inboxNow
            )
            paymentLedgerDao.insert(
                PaymentLedgerEntity(
                    direction = "INBOX",
                    railOrNetwork = entry.railOrNetwork,
                    counterparty = entry.counterparty,
                    amount = entry.amount,
                    currency = entry.currency,
                    skuCode = entry.skuCode,
                    serialNumber = inboxSerial,
                    txHash = inboxTxHash,
                    receiptProofHash = inboxProof,
                    endpointUrl = entry.endpointUrl,
                    status = if (ok) "CONFIRMED" else "FAILED",
                    responsePayload = responseText,
                    timestampMillis = inboxNow
                )
            )
        }
        return ok to responseText
    }

    suspend fun deleteLedgerEntry(id: Long) {
        paymentLedgerDao.deleteById(id)
    }

    suspend fun savePipeline(
        name: String,
        pipelineType: String,
        targetUrl: String,
        branchOrEnv: String
    ) {
        val now = System.currentTimeMillis()
        pipelineDao.insert(
            PipelineEntity(
                name = name.trim(),
                pipelineType = pipelineType,
                targetUrl = targetUrl.trim(),
                branchOrEnv = branchOrEnv.trim().ifBlank { "main" },
                lastStatus = "READY",
                lastRunHash = ProofOfReceiptHasher.sha256Hex("$name|$targetUrl|$now").take(16),
                lastSummary = "Configured and ready to run",
                updatedAtMillis = now
            )
        )
    }

    suspend fun executePipeline(pipeline: PipelineEntry, manifestContext: String): String {
        val (status, runHash, summary) = NetworkClient.runPipeline(pipeline, manifestContext)
        pipelineDao.updateRun(
            id = pipeline.id,
            status = status,
            runHash = runHash,
            summary = summary,
            updatedAt = System.currentTimeMillis()
        )
        return "$status: $summary"
    }

    suspend fun deletePipeline(id: Long) {
        pipelineDao.deleteById(id)
    }

    suspend fun saveWalletAccount(wallet: WalletAccount) {
        walletAccountDao.insert(
            WalletAccountEntity(
                id = wallet.id,
                label = wallet.label.trim(),
                address = wallet.address.trim(),
                networkName = wallet.networkName.trim(),
                chainId = wallet.chainId.trim(),
                rpcUrl = wallet.rpcUrl.trim(),
                nativeSymbol = wallet.nativeSymbol.trim(),
                contractAddress = wallet.contractAddress.trim(),
                tokenDecimals = wallet.tokenDecimals,
                lastKnownBalance = wallet.lastKnownBalance,
                isLocalKeyProtected = wallet.isLocalKeyProtected,
                createdAtMillis = wallet.createdAtMillis
            )
        )
    }

    suspend fun syncWalletBalance(wallet: WalletAccount): String {
        val balance = NetworkClient.queryWalletBalance(wallet)
        walletAccountDao.updateBalance(wallet.id, balance)
        return balance
    }

    suspend fun deleteWalletAccount(id: Long) {
        walletAccountDao.deleteById(id)
    }

    suspend fun saveBankRail(rail: BankRailAccount) {
        bankRailDao.insert(
            BankRailEntity(
                id = rail.id,
                institutionName = rail.institutionName.trim(),
                railType = rail.railType.trim(),
                accountLabel = rail.accountLabel.trim(),
                accountMask = rail.accountMask.trim().takeLast(4).ifBlank { "0000" },
                routingCode = rail.routingCode.trim(),
                endpointUrl = rail.endpointUrl.trim(),
                portalUrl = rail.portalUrl.trim(),
                currency = rail.currency.trim().ifBlank { "USD" },
                lastStatus = rail.lastStatus,
                isPrimaryRail = rail.isPrimaryRail,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setPrimaryBankRail(id: Long) {
        bankRailDao.setPrimaryRail(id)
    }

    suspend fun deleteBankRail(id: Long) {
        bankRailDao.deleteById(id)
    }

    suspend fun executeRailAction(
        rail: BankRailAccount,
        operationType: String,
        amountUsd: String
    ): String {
        val (statusCode, summary) = NetworkClient.executeBankRailOperation(rail, operationType, amountUsd)
        val now = System.currentTimeMillis()
        bankRailDao.updateStatus(rail.id, summary, now)
        railOperationLogDao.insert(
            RailOperationLogEntity(
                institutionName = rail.institutionName,
                operationType = operationType,
                amountUsd = amountUsd.ifBlank { "0.00" },
                httpStatus = statusCode,
                responseSummary = summary,
                timestampMillis = now
            )
        )
        // Also record in Payment Ledger with SHA-256 proof hash & serial number
        val serial = ProofOfReceiptHasher.generateSerialNumber(now)
        val sku = "SKU-${rail.railType.uppercase().replace(" ", "-")}"
        val txHash = "0x" + ProofOfReceiptHasher.sha256Hex("$serial|${rail.institutionName}|$operationType|$amountUsd|$now")
        val proof = ProofOfReceiptHasher.computeReceiptProofHash(
            serialNumber = serial,
            txHash = txHash,
            skuCode = sku,
            direction = if (operationType == "WITHDRAW") "OUTBOX" else "INBOX",
            railOrNetwork = rail.institutionName,
            counterparty = "${rail.railType} ••••${rail.accountMask}",
            amount = amountUsd.ifBlank { "0.00" },
            currency = rail.currency,
            timestampMillis = now
        )
        paymentLedgerDao.insert(
            PaymentLedgerEntity(
                direction = if (operationType == "WITHDRAW") "OUTBOX" else "INBOX",
                railOrNetwork = rail.institutionName,
                counterparty = "${rail.railType} ••••${rail.accountMask}",
                amount = amountUsd.ifBlank { "0.00" },
                currency = rail.currency,
                skuCode = sku,
                serialNumber = serial,
                txHash = txHash,
                receiptProofHash = proof,
                endpointUrl = rail.endpointUrl,
                status = if (statusCode != null && statusCode in 200..299) "CONFIRMED" else "LOGGED",
                responsePayload = summary,
                timestampMillis = now
            )
        )
        return summary
    }

    suspend fun initiateMicroDepositVerification(rail: BankRailAccount): String {
        val now = System.currentTimeMillis()
        // Deterministic two small-cent challenge values for manual verification tracking
        val c1 = (11 + (rail.id.toInt().coerceAtLeast(1) * 7) % 39)
        val c2 = (17 + (rail.id.toInt().coerceAtLeast(1) * 11) % 41)
        val formatted1 = "0.%02d".format(c1)
        val formatted2 = "0.%02d".format(c2)
        val note = "$formatted1|$formatted2"
        val statusMsg = "Micro-deposit verification initiated · Enter $$formatted1 & $$formatted2 (or Plaid Auth amounts)"
        bankRailDao.updateVerification(
            id = rail.id,
            verificationStatus = "PENDING_MICRO_DEPOSIT",
            note = note,
            status = statusMsg,
            updatedAt = now
        )
        return "Micro-deposit challenge created ($$formatted1, $$formatted2)"
    }

    suspend fun verifyMicroDepositAmounts(
        rail: BankRailAccount,
        cent1Input: String,
        cent2Input: String
    ): Pair<Boolean, String> {
        val now = System.currentTimeMillis()
        val norm1 = normalizeCentAmount(cent1Input)
        val norm2 = normalizeCentAmount(cent2Input)
        if (norm1 == null || norm2 == null || norm1 <= 0.0 || norm2 <= 0.0 || norm1 >= 1.0 || norm2 >= 1.0) {
            return false to "Enter two valid small deposit amounts under $1.00 (e.g. 0.18 and 0.28)"
        }
        val expectedParts = rail.microDepositNote.split("|")
        val matchesChallenge = if (expectedParts.size == 2) {
            val e1 = expectedParts[0].toDoubleOrNull()
            val e2 = expectedParts[1].toDoubleOrNull()
            e1 != null && e2 != null &&
                ((kotlin.math.abs(norm1 - e1) < 0.001 && kotlin.math.abs(norm2 - e2) < 0.001) ||
                    (kotlin.math.abs(norm1 - e2) < 0.001 && kotlin.math.abs(norm2 - e1) < 0.001))
        } else {
            true
        }
        if (!matchesChallenge) {
            return false to "Entered micro-deposit amounts do not match expected ${rail.microDepositNote.replace("|", " & ")}"
        }
        val statusMsg = "MICRO-DEPOSIT VERIFIED ($%.2f & $%.2f)".format(norm1, norm2)
        bankRailDao.updateVerification(
            id = rail.id,
            verificationStatus = "VERIFIED",
            note = "$%.2f|$%.2f".format(norm1, norm2),
            status = statusMsg,
            updatedAt = now
        )
        val serial = ProofOfReceiptHasher.generateSerialNumber(now)
        val txHash = "0x" + ProofOfReceiptHasher.sha256Hex("$serial|MICRO_VERIFY|${rail.routingCode}|$now")
        val proof = ProofOfReceiptHasher.computeReceiptProofHash(
            serialNumber = serial,
            txHash = txHash,
            skuCode = "SKU-MICRO-VERIFY",
            direction = "INBOX",
            railOrNetwork = rail.institutionName,
            counterparty = "Acct ••••${rail.accountMask}",
            amount = "$%.2f+$%.2f".format(norm1, norm2),
            currency = rail.currency,
            timestampMillis = now
        )
        paymentLedgerDao.insert(
            PaymentLedgerEntity(
                direction = "INBOX",
                railOrNetwork = rail.institutionName,
                counterparty = "Micro-Deposit Verify ••••${rail.accountMask}",
                amount = "$%.2f".format(norm1 + norm2),
                currency = rail.currency,
                skuCode = "SKU-MICRO-VERIFY",
                serialNumber = serial,
                txHash = txHash,
                receiptProofHash = proof,
                endpointUrl = rail.endpointUrl,
                status = "VERIFIED",
                responsePayload = statusMsg,
                timestampMillis = now
            )
        )
        return true to "${rail.institutionName} verified successfully"
    }

    private fun normalizeCentAmount(raw: String): Double? {
        val cleaned = raw.trim().removePrefix("$").replace(",", "")
        val parsed = cleaned.toDoubleOrNull() ?: return null
        return if (parsed >= 1.0 && parsed < 100.0 && !cleaned.contains(".")) parsed / 100.0 else parsed
    }

    suspend fun fetchLiveMarkets(): Result<List<MarketAssetTicker>> = NetworkClient.fetchLiveMarkets()

    suspend fun fetchBitcoinMempool(): BitcoinMempoolSnapshot = NetworkClient.fetchBitcoinMempool()

    suspend fun fetchTreasuryRates(): Result<List<TreasuryRateEntry>> = NetworkClient.fetchTreasuryRates()

    suspend fun lookupRdapAndDns(domain: String): RdapDomainRecord = NetworkClient.lookupRdapAndDns(domain)

    suspend fun queryChainTelemetry(spec: ChainSpec): RpcChainTelemetry =
        NetworkClient.queryRpcTelemetry(spec)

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
        NetworkClient.probeEndpoint(endpoint, fallbackUrl)
}
