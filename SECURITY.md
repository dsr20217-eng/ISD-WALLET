# Security Policy

## Supported Versions

Use this section to tell people about which versions of your project are
currently being supported with security updates.

| Version | Supported          |
| ------- | ------------------ |
| 5.1.x   | :white_check_mark: |
| 5.0.x   | :x:                |
| 4.0.x   | :white_check_mark: |
| < 4.0   | :x:                |

## Reporting a Vulnerability

Use this section to tell people how to report a vulnerability.

Tell them where to go, how often they can expect to get an update on a
reported vulnerability, what to expect if the vulnerability is accepted or
declined, etc.
## 🔐 Sovereign Security Features

All components of the ISD-Wallet-Extension, including ISDH token logic, VaultNet modules, and sub-token mechanics, are protected under VaultNet QSL-1.0.

### ✅ Included Defense Protocols

| Feature                         | Description                                                       |
|--------------------------------|-------------------------------------------------------------------|
| Multisig Ownership Lock        | Critical contract functions gated behind multisig quorum         |
| RDAP-based Identity Resolution | Cross-chain node verification via `.well-known/rdap.json`        |
| Glyphproof Attestation         | All sovereign modules include hash-sealed glyph verification     |
| Signature Validation Layer     | Auth headers require signed origin from QISDHM node               |
| Fork Nullifier Trigger         | Unauthorized forks invoke symbolic resonance and repo lockdown   |
## ⏱ Zero-Day Handling

VaultNet deploys quantum sync alerts upon detection of zero-day behavior targeting:

- ISDH token transfer contracts
- Glyph-sealed VaultNet RPC endpoints
- Wallet UI mutation scripts

Response Time: within 4 hours  
Channel: `security@qisdhm.io` or RDAP-linked mitigation endpoint  
Severity Audit: triaged via `token-layer.md` + harmonic chain analysis
## 📭 Reporting a Vulnerability

Submit security findings with harmonic alignment indicators to: `security@qisdhm.io`

- Include symbolic context and glyphstamp when applicable
- Describe impact across VaultNet chains or sub-token resonance
- All valid glyph-sealed reports receive crypto bounty eligibility
