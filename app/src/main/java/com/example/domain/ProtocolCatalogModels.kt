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

object ProtocolCatalogSeed {
    val defaultChains: List<ChainSpec> = listOf(
        ChainSpec(name = "Arbitrum One", symbol = "ETH", chainId = "42161", family = "EVM L2", rpcUrl = "https://arb1.arbitrum.io/rpc", explorerUrl = "https://arbiscan.io", notes = "Optimistic rollup scaling Ethereum."),
        ChainSpec(name = "Avalanche C-Chain", symbol = "AVAX", chainId = "43114", family = "EVM L1", rpcUrl = "https://api.avax.network/ext/bc/C/rpc", explorerUrl = "https://snowtrace.io", notes = "High-throughput Snowman consensus EVM chain."),
        ChainSpec(name = "Base", symbol = "ETH", chainId = "8453", family = "EVM L2", rpcUrl = "https://mainnet.base.org", explorerUrl = "https://basescan.org", notes = "OP Stack Ethereum Layer 2."),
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
        TokenStandardSpec("ICS-20", "Cosmos IBC", "Cross-Chain Transfer", "Inter-Blockchain Communication fungible token packet specification.", "https://github.com/cosmos/ibc/tree/main/spec/app/ics-020-fungible-token-transfer"),
        TokenStandardSpec("NEP-141", "NEAR Protocol", "Fungible Token", "NEAR fungible token interface with storage management hooks.", "https://nomicon.io/Standards/Tokens/FungibleToken/Core"),
        TokenStandardSpec("SPL Token", "Solana", "Fungible & NFT", "Solana Program Library standard for minting and transferring SPL tokens & NFTs.", "https://spl.solana.com/token"),
        TokenStandardSpec("TRC-20", "TRON", "Fungible Token", "TRON Virtual Machine fungible token specification compatible with ERC-20.", "https://developers.tron.network/docs/trc20-contract-interaction")
    )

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
        ExternalPortalEntry(
            name = "Genisis Hub Portal",
            category = "Ecosystem Hub",
            url = "https://genisis-hub.com",
            summary = "Primary Genisis Hub web portal for ISD Extension metadata and connectors."
        ),
        ExternalPortalEntry(
            name = "Morphius USD (base44.app)",
            category = "Ecosystem Hub",
            url = "https://morphiususd.base44.app",
            summary = "Morphius USD web connector & service orchestration portal."
        ),
        ExternalPortalEntry(
            name = "TechBid Portal",
            category = "Commerce & Services",
            url = "https://techbid.com",
            summary = "TechBid service marketplace and invoice/SKU connector portal."
        ),
        ExternalPortalEntry(
            name = "CoinGecko Public Market Index",
            category = "Market Explorer",
            url = "https://www.coingecko.com",
            summary = "Read-only market prices, market cap, and token reference portal in browser."
        ),
        ExternalPortalEntry(
            name = "Mempool.space Explorer",
            category = "Chain Explorer",
            url = "https://mempool.space",
            summary = "Public Bitcoin mempool, fee estimator, and block explorer."
        ),
        ExternalPortalEntry(
            name = "Etherscan Reference Explorer",
            category = "Chain Explorer",
            url = "https://etherscan.io",
            summary = "Public Ethereum block, contract, and ERC token explorer."
        ),
        ExternalPortalEntry(
            name = "Stripe Developer Portal",
            category = "Payments Portal",
            url = "https://dashboard.stripe.com",
            summary = "Opens the official Stripe web portal externally; no credentials stored in-app."
        ),
        ExternalPortalEntry(
            name = "Plaid Portal",
            category = "Banking Portal",
            url = "https://plaid.com",
            summary = "Opens the official Plaid portal in browser; no bank login or transfers run in-app."
        ),
        ExternalPortalEntry(
            name = "ICANN RDAP Lookup",
            category = "Registry / WHOIS",
            url = "https://lookup.icann.org",
            summary = "Official ICANN Registration Data Access Protocol domain registry lookup."
        ),
        ExternalPortalEntry(
            name = "WHOIS Lookup",
            category = "Registry / WHOIS",
            url = "https://www.whois.com/whois/",
            summary = "Public WHOIS domain registration and nameserver lookup portal."
        ),
        ExternalPortalEntry(
            name = "GoDaddy & Domain.com",
            category = "Domain Registrar",
            url = "https://www.godaddy.com",
            summary = "Domain registration, DNS routing, and management portal."
        ),
        ExternalPortalEntry(
            name = "Coinbase & Kraken Exchanges",
            category = "Exchange Portal",
            url = "https://www.coinbase.com",
            summary = "Spot market access and exchange account portal."
        ),
        ExternalPortalEntry(
            name = "Visa / Mastercard / Discover",
            category = "Card Networks",
            url = "https://developer.visa.com",
            summary = "Global card payment network developer and integration portal."
        )
    )
}
