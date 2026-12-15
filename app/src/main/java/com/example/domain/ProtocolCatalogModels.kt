package com.example.domain

data class ChainSpec(
    val id: Long = 0L,
    val name: String,
    val symbol: String,
    val chainId: String,
    val family: String,
    val rpcUrl: String,
    val explorerUrl: String,
    val notes: String,
    val isCustom: Boolean = false
)

data class TokenStandardSpec(
    val code: String,
    val ecosystem: String,
    val category: String,
    val summary: String,
    val specUrl: String
)

data class WhitepaperEntry(
    val title: String,
    val authorOrOrg: String,
    val year: String,
    val topic: String,
    val summary: String,
    val url: String
)

data class ExternalPortalEntry(
    val name: String,
    val category: String,
    val url: String,
    val summary: String
)

data class BipSlipEntry(
    val code: String,
    val title: String,
    val layer: String,
    val derivationOrRule: String,
    val url: String
)

data class FaucetCarepackageEntry(
    val name: String,
    val network: String,
    val category: String,
    val claimNote: String,
    val url: String
)

data class AzDirectoryEntry(
    val name: String,
    val category: String,
    val identifier: String,
    val url: String,
    val notes: String
)

object ProtocolCatalogSeed {
    val defaultChains: List<ChainSpec> = listOf(
        ChainSpec(name = "Arbitrum One", symbol = "ETH", chainId = "42161", family = "EVM L2", rpcUrl = "https://arb1.arbitrum.io/rpc", explorerUrl = "https://arbiscan.io", notes = "Optimistic rollup scaling Ethereum."),
        ChainSpec(name = "Avalanche C-Chain", symbol = "AVAX", chainId = "43114", family = "EVM L1", rpcUrl = "https://api.avax.network/ext/bc/C/rpc", explorerUrl = "https://snowtrace.io", notes = "High-throughput Snowman consensus EVM chain."),
        ChainSpec(name = "Base", symbol = "ETH", chainId = "8453", family = "EVM L2", rpcUrl = "https://mainnet.base.org", explorerUrl = "https://basescan.org", notes = "OP Stack Ethereum Layer 2."),
        ChainSpec(name = "Bitcoin Genisis Hub RPC", symbol = "BTC", chainId = "bitcoin-genisis-rpc", family = "Bitcoin UTXO RPC", rpcUrl = "https://rpc.btc.genisis-hub.com", explorerUrl = "https://mempool.space", notes = "Genisis Hub dedicated Bitcoin RPC node connector."),
        ChainSpec(name = "Bitcoin Mainnet", symbol = "BTC", chainId = "bitcoin-mainnet", family = "UTXO", rpcUrl = "https://blockstream.info/api", explorerUrl = "https://mempool.space", notes = "SHA-256 Proof-of-Work UTXO ledger."),
        ChainSpec(name = "BNB Smart Chain", symbol = "BNB", chainId = "56", family = "EVM L1", rpcUrl = "https://bsc-dataseed.binance.org", explorerUrl = "https://bscscan.com", notes = "EVM-compatible PoSA network."),
        ChainSpec(name = "Cardano", symbol = "ADA", chainId = "cardano-mainnet", family = "eUTXO", rpcUrl = "https://cardano-mainnet.blockfrost.io/api/v0", explorerUrl = "https://cardanoscan.io", notes = "Ouroboros Proof-of-Stake extended UTXO."),
        ChainSpec(name = "Celo", symbol = "CELO", chainId = "42220", family = "EVM L2", rpcUrl = "https://forno.celo.org", explorerUrl = "https://celoscan.io", notes = "Mobile-focused Ethereum L2."),
        ChainSpec(name = "Cosmos Hub", symbol = "ATOM", chainId = "cosmoshub-4", family = "Cosmos SDK", rpcUrl = "https://cosmos-rpc.publicnode.com", explorerUrl = "https://www.mintscan.io/cosmos", notes = "IBC interchain hub using Tendermint/CometBFT."),
        ChainSpec(name = "Dogecoin", symbol = "DOGE", chainId = "dogecoin-mainnet", family = "UTXO", rpcUrl = "https://dogechain.info/api/v1", explorerUrl = "https://dogechain.info", notes = "Scrypt PoW UTXO network."),
        ChainSpec(name = "Ethereum Mainnet", symbol = "ETH", chainId = "1", family = "EVM L1", rpcUrl = "https://eth.llamarpc.com", explorerUrl = "https://etherscan.io", notes = "Primary EVM smart contract settlement layer."),
        ChainSpec(name = "Fantom Opera", symbol = "FTM", chainId = "250", family = "EVM L1", rpcUrl = "https://rpcapi.fantom.network", explorerUrl = "https://ftmscan.com", notes = "Lachesis aBFT EVM network."),
        ChainSpec(name = "Gnosis Chain", symbol = "xDAI", chainId = "100", family = "EVM L1", rpcUrl = "https://rpc.gnosischain.com", explorerUrl = "https://gnosisscan.io", notes = "Stable-fee EVM network."),
        ChainSpec(name = "ISD Universal Chain", symbol = "ISD", chainId = "7832", family = "ISD / EVM", rpcUrl = "https://rpc.isd-blockchain.net", explorerUrl = "https://genisis-hub.com", notes = "Default ISD Wallet Extension network configuration."),
        ChainSpec(name = "Linea", symbol = "ETH", chainId = "59144", family = "ZK Rollup", rpcUrl = "https://rpc.linea.build", explorerUrl = "https://lineascan.build", notes = "Type-2 zkEVM rollup."),
        ChainSpec(name = "OP Mainnet", symbol = "ETH", chainId = "10", family = "EVM L2", rpcUrl = "https://mainnet.optimism.io", explorerUrl = "https://optimistic.etherscan.io", notes = "Optimism Collective OP Stack rollup."),
        ChainSpec(name = "Polygon PoS", symbol = "POL", chainId = "137", family = "EVM Sidechain", rpcUrl = "https://polygon-rpc.com", explorerUrl = "https://polygonscan.com", notes = "High-throughput Ethereum sidechain."),
        ChainSpec(name = "Scroll", symbol = "ETH", chainId = "534352", family = "ZK Rollup", rpcUrl = "https://rpc.scroll.io", explorerUrl = "https://scrollscan.com", notes = "Bytecode-level zkEVM rollup."),
        ChainSpec(name = "Solana Mainnet", symbol = "SOL", chainId = "solana-mainnet", family = "SVM", rpcUrl = "https://api.mainnet-beta.solana.com", explorerUrl = "https://solscan.io", notes = "Proof-of-History high-throughput SVM runtime."),
        ChainSpec(name = "Starknet", symbol = "STRK", chainId = "SN_MAIN", family = "STARK Rollup", rpcUrl = "https://starknet-mainnet.public.blastapi.io", explorerUrl = "https://starkscan.co", notes = "Cairo validity rollup using STARK proofs."),
        ChainSpec(name = "Sui Mainnet", symbol = "SUI", chainId = "sui-mainnet", family = "Move", rpcUrl = "https://fullnode.mainnet.sui.io:443", explorerUrl = "https://suiscan.xyz", notes = "Object-centric Move execution layer."),
        ChainSpec(name = "TRON", symbol = "TRX", chainId = "728126428", family = "TVM", rpcUrl = "https://api.trongrid.io", explorerUrl = "https://tronscan.org", notes = "DPoS smart contract network."),
        ChainSpec(name = "Zcash", symbol = "ZEC", chainId = "zcash-mainnet", family = "UTXO / ZK", rpcUrl = "https://mainnet.lightwalletd.com", explorerUrl = "https://zcashblockexplorer.com", notes = "Zero-knowledge shielded UTXO protocol."),
        ChainSpec(name = "zkSync Era", symbol = "ETH", chainId = "324", family = "ZK Rollup", rpcUrl = "https://mainnet.era.zksync.io", explorerUrl = "https://explorer.zksync.io", notes = "ZK Stack validity rollup.")
    )

    val tokenStandards: List<TokenStandardSpec> = listOf(
        TokenStandardSpec("BEP-20", "BNB Smart Chain", "Fungible Token", "ERC-20 compatible fungible asset interface for BNB Smart Chain.", "https://github.com/bnb-chain/BEPs/blob/master/BEP20.md"),
        TokenStandardSpec("BRC-20", "Bitcoin", "Ordinals / Inscription", "JSON-inscribed fungible token convention on Bitcoin satoshis.", "https://domo-2.gitbook.io/brc-20-experiment/"),
        TokenStandardSpec("CIP-25 / CIP-68", "Cardano", "NFT / Metadata", "Native asset metadata standard for Cardano NFTs and datum-linked tokens.", "https://cips.cardano.org/cip/CIP-0025"),
        TokenStandardSpec("ERC-20", "Ethereum / EVM", "Fungible Token", "Canonical fungible token interface defining transfer, approve, and balanceOf.", "https://eips.ethereum.org/EIPS/eip-20"),
        TokenStandardSpec("ERC-721", "Ethereum / EVM", "Non-Fungible (NFT)", "Unique non-fungible token interface for individual digital collectibles.", "https://eips.ethereum.org/EIPS/eip-721"),
        TokenStandardSpec("ERC-1155", "Ethereum / EVM", "Multi-Token (NFT/FT)", "Batch-transferable multi-token contract standard for fungible and NFT assets.", "https://eips.ethereum.org/EIPS/eip-1155"),
        TokenStandardSpec("ERC-4337", "Ethereum / EVM", "Account Abstraction", "EntryPoint smart account user-operation standard for gasless & 2FA wallets.", "https://eips.ethereum.org/EIPS/eip-4337"),
        TokenStandardSpec("ICS-20", "Cosmos IBC", "Cross-Chain Transfer", "Inter-Blockchain Communication fungible token packet specification.", "https://github.com/cosmos/ibc/tree/main/spec/app/ics-020-fungible-token-transfer"),
        TokenStandardSpec("NEP-141", "NEAR Protocol", "Fungible Token", "NEAR fungible token interface with storage management hooks.", "https://nomicon.io/Standards/Tokens/FungibleToken/Core"),
        TokenStandardSpec("SPL Token", "Solana", "Fungible & NFT", "Solana Program Library standard for minting and transferring SPL tokens & NFTs.", "https://spl.solana.com/token"),
        TokenStandardSpec("TRC-20", "TRON", "Fungible Token", "TRON Virtual Machine fungible token specification compatible with ERC-20.", "https://developers.tron.network/docs/trc20-contract-interaction")
    )

    val bipSlipSpecs: List<BipSlipEntry> = listOf(
        BipSlipEntry("BIP-32", "Hierarchical Deterministic Wallets", "Key Derivation", "Master xprv / xpub key tree derivation", "https://github.com/bitcoin/bips/blob/master/bip-0032.mediawiki"),
        BipSlipEntry("BIP-39", "Mnemonic Seed Phrases", "Recovery", "12/24-word wordlist entropy encoding to 512-bit seed", "https://github.com/bitcoin/bips/blob/master/bip-0039.mediawiki"),
        BipSlipEntry("BIP-44", "Multi-Account Hierarchy", "HD Path", "m / 44' / coin_type' / account' / change / index", "https://github.com/bitcoin/bips/blob/master/bip-0044.mediawiki"),
        BipSlipEntry("BIP-66", "Strict DER Signature Validation", "Consensus / Signatures", "Strict ECDSA DER encoding rule eliminating signature malleability", "https://github.com/bitcoin/bips/blob/master/bip-0066.mediawiki"),
        BipSlipEntry("BIP-84", "Native SegWit (Bech32 bc1q)", "Address Format", "m / 84' / 0' / 0' P2WPKH derivation", "https://github.com/bitcoin/bips/blob/master/bip-0084.mediawiki"),
        BipSlipEntry("BIP-340 / 341", "Schnorr Signatures & Taproot (bc1p)", "Taproot Consensus", "BIP-340 Schnorr + Taproot script trees", "https://github.com/bitcoin/bips/blob/master/bip-0341.mediawiki"),
        BipSlipEntry("SLIP-0044 (0')", "Bitcoin Coin Type 0", "SLIP-44 Registry", "m/84'/0'/0' · BTC Mainnet UTXO", "https://github.com/satoshilabs/slips/blob/master/slip-0044.md"),
        BipSlipEntry("SLIP-0044 (60')", "Ethereum Coin Type 60", "SLIP-44 Registry", "m/44'/60'/0'/0/0 · ETH / EVM / ERC-20", "https://github.com/satoshilabs/slips/blob/master/slip-0044.md"),
        BipSlipEntry("SLIP-0044 (501')", "Solana Coin Type 501", "SLIP-44 Registry", "m/44'/501'/0'/0' · Ed25519 SPL", "https://github.com/satoshilabs/slips/blob/master/slip-0044.md"),
        BipSlipEntry("SLIP-0044 (966')", "Polygon Coin Type 966", "SLIP-44 Registry", "EVM Chain 137 · POL / MATIC", "https://github.com/satoshilabs/slips/blob/master/slip-0044.md")
    )

    val faucetsAndCarepackages: List<FaucetCarepackageEntry> = listOf(
        FaucetCarepackageEntry("Alchemy Sepolia Faucet", "Ethereum Sepolia (11155111)", "Testnet Faucet", "Claim test ETH for smart contract & wallet QA", "https://www.alchemy.com/faucets/ethereum-sepolia"),
        FaucetCarepackageEntry("Polygon Amoy Faucet", "Polygon Amoy (80002)", "Testnet Faucet", "Claim test POL for Polygon contract testing", "https://faucet.polygon.technology/"),
        FaucetCarepackageEntry("Solana Devnet Faucet", "Solana Devnet", "Testnet Faucet", "Request devnet SOL airdrops via official Solana faucet", "https://faucet.solana.com/"),
        FaucetCarepackageEntry("Bitcoin Testnet4 / Signet Faucet", "Bitcoin Signet / Testnet4", "UTXO Faucet", "Mempool-backed sBTC / tBTC developer testing faucet", "https://mempool.space/testnet4/faucet"),
        FaucetCarepackageEntry("Uniswap Open Grants & Dev Kit", "Ethereum / L2", "Carepackage / SDK", "Open-source swap router contracts & SDK starter kit", "https://docs.uniswap.org/"),
        FaucetCarepackageEntry("Genisis Hub Builder Carepackage", "ISD Chain 7832", "Ecosystem Carepackage", "Schemas, RPC manifests, and starter connectors", "https://genisis-hub.com")
    )

    val azMasterDirectory: List<AzDirectoryEntry> = listOf(
        AzDirectoryEntry("ADP Workforce Payroll", "Payroll & HR", "DIRECT-ACH", "https://www.adp.com", "Enterprise direct deposit & payroll clearing"),
        AzDirectoryEntry("Ahrefs Developer API", "Web3 / SEO Data", "WW2-DEV", "https://ahrefs.com/api", "Web crawl, domain authority & link index API"),
        AzDirectoryEntry("Alchemy Web3 Platform", "Web3 RPC Engine", "EVM/L2", "https://www.alchemy.com", "Ethereum, Polygon, Arbitrum, Optimism & Base RPCs"),
        AzDirectoryEntry("AlgoFlows App Engine", "App Engine / CI-CD", "ALGOFLOWS", "https://algoflows.app", "Primary algorithmic workflow & app engine connector"),
        AzDirectoryEntry("Alliant Credit Union", "Credit Union", "NCUA-CU", "https://www.alliantcreditunion.org", "Credit union ACH & high-yield settlement"),
        AzDirectoryEntry("Amazon Pay / Commerce", "Shopping & POS", "MERCHANT", "https://pay.amazon.com", "Checkout, SKU billing & merchant settlement"),
        AzDirectoryEntry("Bank of America", "Mainstream Bank", "ACH/WIRE", "https://www.bankofamerica.com", "Retail, corporate treasury & ACH portal"),
        AzDirectoryEntry("Bitcoin Genisis Hub RPC", "Blockchain Node", "BTC-RPC", "https://rpc.btc.genisis-hub.com", "Genisis Hub Bitcoin RPC endpoint"),
        AzDirectoryEntry("Charles Schwab", "Stock Exchange / Broker", "FINRA/SIPC", "https://www.schwab.com", "Equities, ETFs, options & Treasury bills"),
        AzDirectoryEntry("Chase Bank (JPMorgan)", "Mainstream Bank", "ACH/ZELLE", "https://www.chase.com", "Consumer & commercial Zelle/ACH rail"),
        AzDirectoryEntry("Citibank", "Mainstream Bank", "SWIFT/ACH", "https://www.citi.com", "Cross-border clearing & institutional treasury"),
        AzDirectoryEntry("Cloudflare DNS & Tunnels", "Web1/2/3 & DNS", "DOH-1.1.1.1", "https://dash.cloudflare.com", "DNS routing, DoH resolver & Cloudflare Tunnels"),
        AzDirectoryEntry("CME Group Futures", "Futures & Commodities", "CME/NYMEX", "https://www.cmegroup.com", "Crude oil, gold, S&P 500 & Bitcoin futures"),
        AzDirectoryEntry("Coinbase Exchange", "Crypto Exchange", "SPOT/CUSTODY", "https://www.coinbase.com", "USD <-> USDC/BTC/ETH spot liquidity"),
        AzDirectoryEntry("Federal Reserve (FedNow)", "Federal Reserve", "FEDWIRE", "https://www.frbservices.org", "Federal Reserve real-time gross & instant settlement"),
        AzDirectoryEntry("Fidelity Investments", "Stocks & Treasuries", "BROKERAGE", "https://www.fidelity.com", "Equities, mutual funds, Treasuries & crypto"),
        AzDirectoryEntry("Genisis Hub Portal", "ISD App Engine", "CHAIN-7832", "https://genisis-hub.com", "Primary ISD ecosystem web & deep-link bridge"),
        AzDirectoryEntry("GitHub Actions & Repos", "CI/CD & Code", "GIT-CI", "https://github.com", "Repositories, GitHub Actions CI/CD & BIP specs"),
        AzDirectoryEntry("GoDaddy Domains", "Registrar / DNS", "ICANN-REG", "https://www.godaddy.com", "Domain DNS management & SSL routing"),
        AzDirectoryEntry("ICANN RDAP Registry", "WHOIS / RDAP", "RFC-7483", "https://lookup.icann.org", "Authoritative domain ownership & registrar RDAP"),
        AzDirectoryEntry("Interactive Brokers", "Stocks & Futures", "GLOBAL-EX", "https://www.interactivebrokers.com", "Multi-asset equities, commodities & FX commissions"),
        AzDirectoryEntry("Kraken Exchange", "Crypto Exchange", "SPOT/FUTURES", "https://www.kraken.com", "Spot orderbooks, BTC/ETH staking & futures"),
        AzDirectoryEntry("Morphius USD", "ISD Stablecoin App", "BASE44", "https://morphiususd.base44.app", "Morphius USD web orchestration app"),
        AzDirectoryEntry("Namecheap Domains", "Registrar / DNS", "ICANN-REG", "https://www.namecheap.com", "Domain registration, DNSSEC & TLS"),
        AzDirectoryEntry("Nasdaq Stock Market", "Stock Exchange", "EQUITIES", "https://www.nasdaq.com", "Equities market listings & index feeds"),
        AzDirectoryEntry("Navy Federal Credit Union", "Federal Credit Union", "FED-CU", "https://www.navyfederal.org", "Federal credit union checking & ACH transfers"),
        AzDirectoryEntry("NYSE / ICE Exchange", "Stock & Commodity Exch", "EQUITIES", "https://www.nyse.com", "New York Stock Exchange & Intercontinental Exchange"),
        AzDirectoryEntry("OpenSea NFT Marketplace", "NFT Market", "ERC-721/1155", "https://opensea.io", "Multi-chain NFT collectibles marketplace"),
        AzDirectoryEntry("PenFed Credit Union", "Federal Credit Union", "FED-CU", "https://www.penfed.org", "Credit union ACH, cards & treasury products"),
        AzDirectoryEntry("Polygon PoS & zkEVM", "Web3 Network", "CHAIN-137", "https://polygon.technology", "Polygon EVM settlement & Alchemy bridge"),
        AzDirectoryEntry("Shopify / TechBid Commerce", "Shopping & SKUs", "POS/SKU", "https://techbid.com", "Commerce storefronts, invoices & SKU checkout"),
        AzDirectoryEntry("Stripe Billing & Treasury", "Merchant Rail", "API-V1", "https://dashboard.stripe.com", "Card processing, ACH debits & merchant payouts"),
        AzDirectoryEntry("Uniswap Protocol", "DEX / AMM", "ERC-20-SWAP", "https://app.uniswap.org", "Decentralized token swaps across EVM chains"),
        AzDirectoryEntry("U.S. Bank Primary (••••7914)", "Mainstream Bank", "123000220", "https://www.usbank.com", "Routing 123000220 / 091000220 · BIC USBKU44IMT"),
        AzDirectoryEntry("U.S. Treasury Fiscal Data", "U.S. Treasuries", "TREASURY-GOV", "https://fiscaldata.treasury.gov", "Live federal securities & average interest rates"),
        AzDirectoryEntry("W3C Web Standards", "Web1/Web2/Web3", "W3C-SPEC", "https://www.w3.org", "Canonical HTTP, HTML, DID & Web3 standards"),
        AzDirectoryEntry("Zelle Network", "Instant P2P Bank", "ZELLE-P2P", "https://www.zellepay.com", "Real-time bank-to-bank USD person & business transfers")
    ).sortedBy { it.name }

    val whitepapers: List<WhitepaperEntry> = listOf(
        WhitepaperEntry(
            title = "Bitcoin: A Peer-to-Peer Electronic Cash System",
            authorOrOrg = "Satoshi Nakamoto",
            year = "2008",
            topic = "UTXO / PoW",
            summary = "Original specification introducing SHA-256 Proof-of-Work and decentralized timestamped UTXO consensus.",
            url = "https://bitcoin.org/bitcoin.pdf"
        ),
        WhitepaperEntry(
            title = "Ethereum: A Next-Generation Smart Contract Platform",
            authorOrOrg = "Vitalik Buterin",
            year = "2014",
            topic = "EVM / Smart Contracts",
            summary = "Foundational architecture for Turing-complete state transitions and EVM execution.",
            url = "https://ethereum.org/en/whitepaper/"
        ),
        WhitepaperEntry(
            title = "Uniswap v3 Core Whitepaper",
            authorOrOrg = "Adams, Zinsmeister, Salem, Keefer",
            year = "2021",
            topic = "AMM / Concentrated Liquidity",
            summary = "Concentrated liquidity invariant and non-fungible LP positions.",
            url = "https://uniswap.org/whitepaper-v3.pdf"
        ),
        WhitepaperEntry(
            title = "Polygon PoS & AggLayer Architecture",
            authorOrOrg = "Polygon Labs",
            year = "2024",
            topic = "L2 / Aggregated ZK",
            summary = "Aggregated zero-knowledge proof settlement across EVM chains.",
            url = "https://polygon.technology/papers"
        ),
        WhitepaperEntry(
            title = "BIP-360: Pay to Merkle Root (P2MR)",
            authorOrOrg = "Bitcoin BIP Draft",
            year = "2025",
            topic = "Post-Quantum Defense",
            summary = "Quantum-resistant output format removing vulnerable Taproot key-path spends.",
            url = "https://github.com/bitcoin/bips"
        ),
        WhitepaperEntry(
            title = "Solana: A New Architecture for a High Performance Blockchain",
            authorOrOrg = "Anatoly Yakovenko",
            year = "2017",
            topic = "Proof of History",
            summary = "Cryptographic clock design enabling parallelized transaction verification.",
            url = "https://solana.com/solana-whitepaper.pdf"
        ),
        WhitepaperEntry(
            title = "ISD Universal & VaultNet QSL-1.0 Spec",
            authorOrOrg = "QISDHM / ISD Extension",
            year = "2026",
            topic = "Extension & RDAP",
            summary = "Chain 7832 configuration schema, RDAP identity resolution, and Glyphproof attestation.",
            url = "https://genisis-hub.com"
        )
    )

    val externalPortals: List<ExternalPortalEntry> = listOf(
        ExternalPortalEntry("AlgoFlows App Engine", "App Engine", "https://algoflows.app", "AlgoFlows automation, pipelines & trading engine portal."),
        ExternalPortalEntry("Genisis Hub Portal", "Ecosystem Hub", "https://genisis-hub.com", "Primary Genisis Hub web portal for ISD Extension metadata and connectors."),
        ExternalPortalEntry("Genisis BTC RPC", "Bitcoin Node", "https://rpc.btc.genisis-hub.com", "Dedicated Genisis Hub Bitcoin RPC endpoint."),
        ExternalPortalEntry("Morphius USD (base44.app)", "Ecosystem Hub", "https://morphiususd.base44.app", "Morphius USD web connector & service orchestration portal."),
        ExternalPortalEntry("TechBid Portal", "Commerce & Shopping", "https://techbid.com", "TechBid service marketplace and invoice/SKU connector portal."),
        ExternalPortalEntry("Uniswap Web App", "DEX / Swaps", "https://app.uniswap.org", "Official Uniswap decentralized token swap interface."),
        ExternalPortalEntry("Alchemy Web3 Dashboard", "RPC Infrastructure", "https://www.alchemy.com", "Multi-chain EVM, Polygon & Arbitrum node management."),
        ExternalPortalEntry("Polygon Portal", "Web3 L2", "https://portal.polygon.technology", "Polygon PoS / zkEVM bridge, staking & explorer."),
        ExternalPortalEntry("U.S. Treasury Fiscal Data", "Treasuries", "https://fiscaldata.treasury.gov", "Official U.S. Treasury debt, yield & interest rate datasets."),
        ExternalPortalEntry("CME Group Markets", "Futures & Commodities", "https://www.cmegroup.com", "Live commodities, FX, gold, oil & equity index futures."),
        ExternalPortalEntry("Nasdaq / NYSE Markets", "Stock Exchanges", "https://www.nasdaq.com", "Public U.S. equities & ETF market data portals."),
        ExternalPortalEntry("CoinGecko Public Market Index", "Market Explorer", "https://www.coingecko.com", "Read-only market prices, market cap, and token reference portal in browser."),
        ExternalPortalEntry("Mempool.space Explorer", "Chain Explorer", "https://mempool.space", "Public Bitcoin mempool, fee estimator, and block explorer."),
        ExternalPortalEntry("Etherscan Reference Explorer", "Chain Explorer", "https://etherscan.io", "Public Ethereum block, contract, and ERC token explorer."),
        ExternalPortalEntry("ICANN RDAP Lookup", "Registry / WHOIS", "https://lookup.icann.org", "Official ICANN Registration Data Access Protocol domain registry lookup."),
        ExternalPortalEntry("Cloudflare & DNS", "DNS / Web Edge", "https://dash.cloudflare.com", "Authoritative DNS, 1.1.1.1 DoH & tunnel routing."),
        ExternalPortalEntry("GoDaddy Domains", "Domain Registrar", "https://www.godaddy.com", "Domain registration, DNS routing, and management portal."),
        ExternalPortalEntry("Namecheap Domains", "Domain Registrar", "https://www.namecheap.com", "Domain management, WHOIS privacy & DNS routing."),
        ExternalPortalEntry("GitHub Platform", "CI/CD & Open Source", "https://github.com", "Git repositories, Actions pipelines & BIP/EIP registries."),
        ExternalPortalEntry("Ahrefs Developer Portal", "Web Analytics", "https://ahrefs.com/api", "Domain index & backlink analytics API portal."),
        ExternalPortalEntry("W3C Standards", "Web1/Web2/Web3", "https://www.w3.org", "Canonical WWW & Web3 specification consortium."),
        ExternalPortalEntry("Stripe Developer Portal", "Payments Portal", "https://dashboard.stripe.com", "Opens the official Stripe web portal externally; no credentials stored in-app."),
        ExternalPortalEntry("Plaid Portal", "Banking Portal", "https://plaid.com", "Opens the official Plaid portal in browser; configure Secrets in AI Studio."),
        ExternalPortalEntry("Visa / Mastercard / Discover", "Card Networks", "https://developer.visa.com", "Global card payment network developer and integration portal.")
    )
}
