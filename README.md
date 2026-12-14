# ISD Extension (Android)

Android Kotlin & Jetpack Compose rewrite of `ISD-Wallet-Extension`.

## Features Ported

- **USD Services Directory**: Local Room-backed service registry (`UsdService`) with search, protocol filtering, endpoint reachability probing, external URI launching, and metadata validation (`UsdMetadataValidator` enforcing required `name`, `description`, and valid URI `endpoint`).
- **ISD Config Profiles & Cloner**: Inspector for the ISD Universal configuration profile (`chainId: 7832`, `https://rpc.isd-blockchain.net`, multi-sig and backup flags) with local `clone-<timestamp>` profile cloning and management.
- **VaultNet QSL-1.0 Security Inspector**: Interactive reference for defense protocols, supported version matrix (`5.1.x`, `4.0.x`), zero-day triage targets, and vulnerability reporting channel (`security@qisdhm.io`).

## Notes & Scope

- Legacy Express/Mongoose backend endpoints were replaced with local Room database persistence (`AppDatabase`).
- Configuration profiles operate strictly as metadata-only sandbox manifests with no live cryptocurrency custody, transfers, or exchanges.