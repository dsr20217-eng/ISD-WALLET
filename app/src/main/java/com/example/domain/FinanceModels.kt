package com.example.domain

data class WalletAccount(
    val id: Long = 0L,
    val label: String,
    val address: String,
    val networkName: String,
    val chainId: String,
    val rpcUrl: String,
    val nativeSymbol: String,
    val contractAddress: String = "",
    val tokenDecimals: Int = 18,
    val lastKnownBalance: String = "Tap Sync to query live RPC",
    val isLocalKeyProtected: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class BankRailAccount(
    val id: Long = 0L,
    val institutionName: String,
    val railType: String,
    val accountLabel: String,
    val accountMask: String,
    val routingCode: String,
    val endpointUrl: String,
    val portalUrl: String,
    val currency: String = "USD",
    val lastStatus: String = "Ready",
    val isPrimaryRail: Boolean = false,
    val verificationStatus: String = "UNVERIFIED",
    val microDepositNote: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class RailOperationLog(
    val id: Long = 0L,
    val institutionName: String,
    val operationType: String,
    val amountUsd: String,
    val httpStatus: Int?,
    val responseSummary: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class PaymentLedgerEntry(
    val id: Long = 0L,
    val direction: String,
    val railOrNetwork: String,
    val counterparty: String,
    val amount: String,
    val currency: String,
    val skuCode: String,
    val serialNumber: String,
    val txHash: String,
    val receiptProofHash: String,
    val endpointUrl: String,
    val status: String,
    val responsePayload: String,
    val timestampMillis: Long
)

data class PipelineEntry(
    val id: Long = 0L,
    val name: String,
    val pipelineType: String,
    val targetUrl: String,
    val branchOrEnv: String,
    val lastStatus: String,
    val lastRunHash: String,
    val lastSummary: String,
    val updatedAtMillis: Long
)

data class MarketAssetTicker(
    val id: String,
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val change24hPct: Double,
    val marketCapUsd: Double,
    val volume24hUsd: Double,
    val rank: Int
)

data class RpcChainTelemetry(
    val chainName: String,
    val chainId: String,
    val rpcUrl: String,
    val blockNumber: String? = null,
    val pendingTxCount: String? = null,
    val gasPriceGwei: String? = null,
    val latencyMs: Long = 0L,
    val error: String? = null
)

data class MempoolRecentTx(
    val txId: String,
    val feeSats: Long,
    val vsize: Int,
    val valueSats: Long
)

data class BitcoinMempoolSnapshot(
    val unconfirmedCount: Int = 0,
    val vsizeBytes: Long = 0L,
    val totalFeeBtc: Double = 0.0,
    val fastestFeeSatVb: Int = 0,
    val halfHourFeeSatVb: Int = 0,
    val hourFeeSatVb: Int = 0,
    val recentTxs: List<MempoolRecentTx> = emptyList(),
    val fetchedAtMillis: Long = 0L,
    val error: String? = null
)

data class InstitutionTemplate(
    val name: String,
    val railType: String,
    val defaultEndpoint: String,
    val portalUrl: String,
    val description: String
)

data class ThirdPartyAppBridge(
    val name: String,
    val category: String,
    val deepLinkUri: String,
    val fallbackWebUrl: String,
    val summary: String
)

data class TokenAssetPreset(
    val symbol: String,
    val name: String,
    val networkName: String,
    val chainId: String,
    val rpcUrl: String,
    val contractAddress: String,
    val decimals: Int
)

object FinancialDirectoryCatalog {
    val coreTokenPresets: List<TokenAssetPreset> = listOf(
        TokenAssetPreset(
            symbol = "ETH",
            name = "Ethereum (ETH)",
            networkName = "Ethereum Mainnet",
            chainId = "1",
            rpcUrl = "https://eth.llamarpc.com",
            contractAddress = "",
            decimals = 18
        ),
        TokenAssetPreset(
            symbol = "USDC",
            name = "USD Coin (USDC)",
            networkName = "Ethereum Mainnet",
            chainId = "1",
            rpcUrl = "https://eth.llamarpc.com",
            contractAddress = "0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48",
            decimals = 6
        ),
        TokenAssetPreset(
            symbol = "USDT",
            name = "Tether USD (USDT)",
            networkName = "Ethereum Mainnet",
            chainId = "1",
            rpcUrl = "https://eth.llamarpc.com",
            contractAddress = "0xdAC17F958D2ee523a2206206994597C13D831ec7",
            decimals = 6
        ),
        TokenAssetPreset(
            symbol = "LINK",
            name = "Chainlink (LINK)",
            networkName = "Ethereum Mainnet",
            chainId = "1",
            rpcUrl = "https://eth.llamarpc.com",
            contractAddress = "0x514910771AF9Ca656af840dff83E8264EcF986CA",
            decimals = 18
        ),
        TokenAssetPreset(
            symbol = "BTC",
            name = "Bitcoin (BTC)",
            networkName = "Bitcoin Mainnet",
            chainId = "bitcoin-mainnet",
            rpcUrl = "https://blockstream.info/api",
            contractAddress = "",
            decimals = 8
        )
    )

    val institutionTemplates: List<InstitutionTemplate> = listOf(
        InstitutionTemplate(
            name = "Zelle Instant Bank Transfer",
            railType = "Zelle Transfer",
            defaultEndpoint = "https://www.zellepay.com",
            portalUrl = "https://www.zellepay.com",
            description = "Send & receive instant bank-to-bank Zelle transfers linked with U.S. Bank ••••7914."
        ),
        InstitutionTemplate(
            name = "U.S. Bank Primary ACH (123000220)",
            railType = "Bank ACH",
            defaultEndpoint = "https://production.plaid.com/link/token/create",
            portalUrl = "https://www.usbank.com",
            description = "Main Deposit & Withdraw rail · Routing 123000220 · BIC USBKU44IMT · Acct ••••7914."
        ),
        InstitutionTemplate(
            name = "U.S. Bank Wire / Treasury (091000220)",
            railType = "Bank ACH",
            defaultEndpoint = "https://api.stripe.com/v1/balance",
            portalUrl = "https://www.usbank.com",
            description = "Main Wire & Payroll settlement rail · Routing 091000220 · BIC USBKU44IMT · Acct ••••7914."
        ),
        InstitutionTemplate(
            name = "Plaid Link Production API",
            railType = "Plaid Link",
            defaultEndpoint = "https://production.plaid.com/link/token/create",
            portalUrl = "https://plaid.com",
            description = "Production bank account aggregation & ACH verification via PLAID_CLIENT_ID / PLAID_SECRET."
        ),
        InstitutionTemplate(
            name = "Stripe Treasury & Transfers",
            railType = "Stripe Rail",
            defaultEndpoint = "https://api.stripe.com/v1/balance",
            portalUrl = "https://dashboard.stripe.com",
            description = "Live balance & payment rail queries via STRIPE_API_KEY."
        ),
        InstitutionTemplate(
            name = "Chase Bank (JPMorgan)",
            railType = "Bank ACH",
            defaultEndpoint = "https://secure.chase.com",
            portalUrl = "https://www.chase.com",
            description = "Checking, wire/ACH routing & external portal connection."
        ),
        InstitutionTemplate(
            name = "Bank of America",
            railType = "Bank ACH",
            defaultEndpoint = "https://www.bankofamerica.com",
            portalUrl = "https://www.bankofamerica.com",
            description = "Commercial & personal ACH banking rail template."
        ),
        InstitutionTemplate(
            name = "Wells Fargo",
            railType = "Bank ACH",
            defaultEndpoint = "https://www.wellsfargo.com",
            portalUrl = "https://www.wellsfargo.com",
            description = "Treasury, ACH deposit/withdraw & portal connector."
        ),
        InstitutionTemplate(
            name = "Citibank",
            railType = "Bank ACH",
            defaultEndpoint = "https://www.citi.com",
            portalUrl = "https://www.citi.com",
            description = "Global banking & institutional settlement portal."
        ),
        InstitutionTemplate(
            name = "Capital One",
            railType = "Bank ACH",
            defaultEndpoint = "https://www.capitalone.com",
            portalUrl = "https://www.capitalone.com",
            description = "Checking & treasury account rail template."
        ),
        InstitutionTemplate(
            name = "Mercury Business Banking",
            railType = "Bank ACH",
            defaultEndpoint = "https://api.mercury.com/api/v1/accounts",
            portalUrl = "https://mercury.com",
            description = "Startup & API-first business treasury rail."
        ),
        InstitutionTemplate(
            name = "Gusto Payroll",
            railType = "Payroll Direct",
            defaultEndpoint = "https://api.gusto.com/v1/me",
            portalUrl = "https://gusto.com",
            description = "Direct deposit payroll dispatch & employee rail connector."
        ),
        InstitutionTemplate(
            name = "ADP Workforce Payroll",
            railType = "Payroll Direct",
            defaultEndpoint = "https://www.adp.com",
            portalUrl = "https://www.adp.com",
            description = "Enterprise payroll disbursement & portal connector."
        ),
        InstitutionTemplate(
            name = "Coinbase Exchange",
            railType = "Exchange Bridge",
            defaultEndpoint = "https://api.coinbase.com/v2/currencies",
            portalUrl = "https://www.coinbase.com",
            description = "Spot exchange & public currency reference connector."
        ),
        InstitutionTemplate(
            name = "Kraken Exchange",
            railType = "Exchange Bridge",
            defaultEndpoint = "https://api.kraken.com/0/public/SystemStatus",
            portalUrl = "https://www.kraken.com",
            description = "Institutional crypto exchange & public status API."
        ),
        InstitutionTemplate(
            name = "Gemini Exchange",
            railType = "Exchange Bridge",
            defaultEndpoint = "https://api.gemini.com/v1/symbols",
            portalUrl = "https://www.gemini.com",
            description = "Regulated digital asset exchange & symbol feed."
        ),
        InstitutionTemplate(
            name = "Federal Reserve FedNow / Fedwire",
            railType = "Federal Reserve Rail",
            defaultEndpoint = "https://www.frbservices.org",
            portalUrl = "https://www.frbservices.org",
            description = "U.S. Federal Reserve instant settlement & Fedwire directory reference."
        ),
        InstitutionTemplate(
            name = "U.S. TreasuryDirect & Fiscal Data",
            railType = "Treasury Market",
            defaultEndpoint = "https://api.fiscaldata.treasury.gov/services/api/fiscal_service/v2/accounting/od/avg_interest_rates?sort=-record_date&page[size]=10",
            portalUrl = "https://www.treasurydirect.gov",
            description = "Live U.S. Treasury average interest rates & securities portal."
        ),
        InstitutionTemplate(
            name = "Navy Federal Credit Union",
            railType = "Credit Union ACH",
            defaultEndpoint = "https://www.navyfederal.org",
            portalUrl = "https://www.navyfederal.org",
            description = "Federal credit union checking, ACH & wire routing rail."
        ),
        InstitutionTemplate(
            name = "PenFed Credit Union",
            railType = "Credit Union ACH",
            defaultEndpoint = "https://www.penfed.org",
            portalUrl = "https://www.penfed.org",
            description = "Member credit union deposit, loan & ACH transfer rail."
        ),
        InstitutionTemplate(
            name = "Alliant Credit Union",
            railType = "Credit Union ACH",
            defaultEndpoint = "https://www.alliantcreditunion.org",
            portalUrl = "https://www.alliantcreditunion.org",
            description = "Digital federal credit union high-yield ACH & wire rail."
        ),
        InstitutionTemplate(
            name = "Charles Schwab Brokerage",
            railType = "Stocks & Equities",
            defaultEndpoint = "https://www.schwab.com",
            portalUrl = "https://www.schwab.com",
            description = "Equities, ETFs, options, treasuries & bank brokerage portal."
        ),
        InstitutionTemplate(
            name = "Fidelity Investments",
            railType = "Stocks & Equities",
            defaultEndpoint = "https://www.fidelity.com",
            portalUrl = "https://www.fidelity.com",
            description = "Stocks, treasuries, institutional custody & crypto brokerage."
        ),
        InstitutionTemplate(
            name = "Interactive Brokers (IBKR)",
            railType = "Stocks & Futures",
            defaultEndpoint = "https://www.interactivebrokers.com",
            portalUrl = "https://www.interactivebrokers.com",
            description = "Global equities, futures, FX & commodities execution portal."
        ),
        InstitutionTemplate(
            name = "CME Group Futures & Commodities",
            railType = "Commodities & Futures",
            defaultEndpoint = "https://www.cmegroup.com",
            portalUrl = "https://www.cmegroup.com",
            description = "CME, CBOT, NYMEX, COMEX futures & commodities market rail."
        ),
        InstitutionTemplate(
            name = "Uniswap v3 DEX Router",
            railType = "DeFi / DEX",
            defaultEndpoint = "https://app.uniswap.org",
            portalUrl = "https://app.uniswap.org",
            description = "Decentralized AMM liquidity & EVM token swap portal."
        )
    ).sortedBy { it.name }

    val thirdPartyBridges: List<ThirdPartyAppBridge> = listOf(
        ThirdPartyAppBridge(
            name = "WalletConnect v2",
            category = "Wallet Bridge",
            deepLinkUri = "wc://",
            fallbackWebUrl = "https://walletconnect.com",
            summary = "Launch installed WalletConnect-compatible wallet or open portal."
        ),
        ThirdPartyAppBridge(
            name = "MetaMask",
            category = "Crypto Wallet App",
            deepLinkUri = "metamask://",
            fallbackWebUrl = "https://metamask.app.link/",
            summary = "Connect EVM accounts via MetaMask mobile app or universal link."
        ),
        ThirdPartyAppBridge(
            name = "Coinbase Wallet",
            category = "Crypto Wallet App",
            deepLinkUri = "cbwallet://",
            fallbackWebUrl = "https://go.cb-w.com/",
            summary = "Connect smart & self-custody accounts via Coinbase Wallet."
        ),
        ThirdPartyAppBridge(
            name = "Trust Wallet",
            category = "Crypto Wallet App",
            deepLinkUri = "trust://",
            fallbackWebUrl = "https://link.trustwallet.com/",
            summary = "Multi-chain wallet deep-link & universal app bridge."
        ),
        ThirdPartyAppBridge(
            name = "Phantom",
            category = "Crypto Wallet App",
            deepLinkUri = "phantom://",
            fallbackWebUrl = "https://phantom.app/",
            summary = "Solana, Bitcoin & EVM wallet app bridge."
        ),
        ThirdPartyAppBridge(
            name = "Genisis Hub App",
            category = "Hub App Bridge",
            deepLinkUri = "genisis-hub-app://connect",
            fallbackWebUrl = "https://genisis-hub.com/app",
            summary = "Launch genisis-hub-app companion or genisis-hub.com fallback."
        ),
        ThirdPartyAppBridge(
            name = "Genisis BTC RPC",
            category = "Bitcoin Node RPC",
            deepLinkUri = "https://rpc.btc.genisis-hub.com",
            fallbackWebUrl = "https://rpc.btc.genisis-hub.com",
            summary = "Direct Bitcoin Genisis Hub RPC node connector."
        ),
        ThirdPartyAppBridge(
            name = "AlgoFlows App Engine",
            category = "App Engine",
            deepLinkUri = "https://algoflows.app",
            fallbackWebUrl = "https://algoflows.app",
            summary = "AlgoFlows automation & trading engine web connector."
        ),
        ThirdPartyAppBridge(
            name = "Morphius USD",
            category = "Hub App Bridge",
            deepLinkUri = "https://morphiususd.base44.app",
            fallbackWebUrl = "https://morphiususd.base44.app",
            summary = "Open Morphius USD web connector."
        ),
        ThirdPartyAppBridge(
            name = "TechBid",
            category = "Commerce Bridge",
            deepLinkUri = "https://techbid.com",
            fallbackWebUrl = "https://techbid.com",
            summary = "Open TechBid service and payment settlement portal."
        ),
        ThirdPartyAppBridge(
            name = "Zelle",
            category = "Instant Bank P2P",
            deepLinkUri = "zelle://",
            fallbackWebUrl = "https://www.zellepay.com",
            summary = "Send & receive instant bank-to-bank USD transfers via Zelle."
        ),
        ThirdPartyAppBridge(
            name = "Cash App",
            category = "Payment App",
            deepLinkUri = "cashme://",
            fallbackWebUrl = "https://cash.app",
            summary = "Open Cash App peer/ACH settlement app or web portal."
        ),
        ThirdPartyAppBridge(
            name = "PayPal",
            category = "Payment App",
            deepLinkUri = "paypal://",
            fallbackWebUrl = "https://www.paypal.com",
            summary = "Open PayPal settlement app or web portal."
        ),
        ThirdPartyAppBridge(
            name = "Venmo",
            category = "Payment App",
            deepLinkUri = "venmo://",
            fallbackWebUrl = "https://venmo.com",
            summary = "Open Venmo payment rail app or web portal."
        ),
        ThirdPartyAppBridge(
            name = "Uniswap DEX",
            category = "DeFi / Web3",
            deepLinkUri = "https://app.uniswap.org",
            fallbackWebUrl = "https://app.uniswap.org",
            summary = "Decentralized token swaps across Ethereum & Polygon."
        ),
        ThirdPartyAppBridge(
            name = "Alchemy Web3",
            category = "RPC Infrastructure",
            deepLinkUri = "https://www.alchemy.com",
            fallbackWebUrl = "https://www.alchemy.com",
            summary = "Multi-chain EVM/Rollup RPC & developer dashboard."
        ),
        ThirdPartyAppBridge(
            name = "Cloudflare DNS & Zero Trust",
            category = "DNS & Edge",
            deepLinkUri = "https://dash.cloudflare.com",
            fallbackWebUrl = "https://dash.cloudflare.com",
            summary = "Manage DNS records, DoH resolvers & edge tunnels."
        ),
        ThirdPartyAppBridge(
            name = "Namecheap / GoDaddy",
            category = "Domain Registrar",
            deepLinkUri = "https://www.namecheap.com",
            fallbackWebUrl = "https://www.godaddy.com",
            summary = "Domain registration, WHOIS & nameserver portals."
        )
    )
}
