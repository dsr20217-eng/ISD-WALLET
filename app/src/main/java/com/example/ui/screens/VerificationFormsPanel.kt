package com.example.ui.screens

import android.content.Intent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.domain.FraudProtectionConfig
import com.example.domain.IdentityKycProfile
import com.example.domain.SecurityVerificationEngine
import com.example.ui.GovernanceUiState

@Composable
fun VerificationFormsPanel(
    governanceState: GovernanceUiState,
    onUpdateKyc: ((IdentityKycProfile) -> IdentityKycProfile) -> Unit,
    onSubmitKyc: () -> Unit,
    onUpdateFraud: ((FraudProtectionConfig) -> FraudProtectionConfig) -> Unit,
    onSaveFraud: () -> Unit,
    onGenerateTotpSecret: () -> Unit,
    onUpdateTotpInput: (String) -> Unit,
    onVerifyTotp: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onSelectLoginMethod: (String) -> Unit,
    onBiometricVerified: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val kyc = governanceState.kycProfile
    val fraud = governanceState.fraudConfig
    val twoFa = governanceState.twoFactorConfig

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Identity & KYC Verification Form
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Identity & KYC Verification", style = MaterialTheme.typography.titleMedium)
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (kyc.kycStatus != "NOT_SUBMITTED") {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Text(
                            text = kyc.kycStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (kyc.kycStatus != "NOT_SUBMITTED") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "Auto-saved locally for Banking Statements, ACH compliance & KYC attestation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = kyc.fullName,
                    onValueChange = { v -> onUpdateKyc { it.copy(fullName = v) } },
                    label = { Text("Full Legal Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kyc.email,
                        onValueChange = { v -> onUpdateKyc { it.copy(email = v) } },
                        label = { Text("Verified Email") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kyc.phone,
                        onValueChange = { v -> onUpdateKyc { it.copy(phone = v) } },
                        label = { Text("Phone") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kyc.country,
                        onValueChange = { v -> onUpdateKyc { it.copy(country = v) } },
                        label = { Text("Country") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                    OutlinedTextField(
                        value = kyc.documentRefLast4,
                        onValueChange = { v -> onUpdateKyc { it.copy(documentRefLast4 = v.take(6)) } },
                        label = { Text("ID / Tax Ref Last 4") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                Button(
                    onClick = onSubmitKyc,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("save_kyc_button")
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save & Attest Identity Profile")
                }
            }
        }

        // 2. 2-Step Verification (TOTP + Biometric Login Methods)
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("2-Step Verification & Login", style = MaterialTheme.typography.titleMedium)
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (twoFa.totpEnabled) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = if (twoFa.totpEnabled) "2FA ACTIVE" else "SETUP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (twoFa.totpEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text("Preferred Login & Signing Method", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Passkey / Biometric + 2FA TOTP",
                        "Hardware KeyStore + TOTP",
                        "Email / Phone + Micro-Deposit"
                    ).forEach { method ->
                        FilterChip(
                            selected = twoFa.preferredLoginMethod == method,
                            onClick = { onSelectLoginMethod(method) },
                            label = { Text(method) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric / Device Credential Lock", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Require Android BiometricPrompt for sensitive actions",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = twoFa.biometricLockEnabled,
                        onCheckedChange = onToggleBiometric,
                        modifier = Modifier.testTag("biometric_lock_switch")
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            triggerDeviceBiometricPrompt(
                                activity = context as? FragmentActivity,
                                onSuccess = onBiometricVerified,
                                onError = onShowMessage
                            )
                        },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("test_biometric_button")
                    ) {
                        Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verify Biometric", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onGenerateTotpSecret,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("generate_totp_secret_button")
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New TOTP Secret", maxLines = 1)
                    }
                }

                if (twoFa.totpSecretBase32.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Secret (Base32): ${twoFa.totpSecretBase32}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Current 30s Code: ${governanceState.totpCurrentPreview}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = governanceState.totpVerificationInput,
                            onValueChange = onUpdateTotpInput,
                            label = { Text("6-Digit Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("totp_code_input")
                        )
                        Button(
                            onClick = onVerifyTotp,
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("verify_totp_button")
                        ) {
                            Text("Activate 2FA")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val otpUri = SecurityVerificationEngine.buildOtpAuthUri(
                                accountLabel = kyc.email.ifBlank { "ISD-Wallet" },
                                secretBase32 = twoFa.totpSecretBase32
                            )
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, otpUri)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Export 2FA Authenticator URI"))
                            }.onFailure { onShowMessage("Unable to open share sheet") }
                        },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share otpauth:// Authenticator Link")
                    }
                }
            }
        }

        // 3. Fraud Protection Rules & Limits
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.GppGood, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Text("App-Wide Fraud Protection", style = MaterialTheme.typography.titleMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Uncapped / Max Transfer Mode", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Removes single-tx and balance ceiling blocks appwide",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = fraud.uncappedMaxTransfers,
                        onCheckedChange = { checked -> onUpdateFraud { it.copy(uncappedMaxTransfers = checked) } }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fraud.maxSingleTxUsd,
                        onValueChange = { v -> onUpdateFraud { it.copy(maxSingleTxUsd = v) } },
                        label = { Text("Max Single Tx ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fraud.maxDailyUsd,
                        onValueChange = { v -> onUpdateFraud { it.copy(maxDailyUsd = v) } },
                        label = { Text("Max Daily ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fraud.maxAccountBalanceUsd,
                        onValueChange = { v -> onUpdateFraud { it.copy(maxAccountBalanceUsd = v) } },
                        label = { Text("Max Balance Cap ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fraud.require2FaAboveUsd,
                        onValueChange = { v -> onUpdateFraud { it.copy(require2FaAboveUsd = v) } },
                        label = { Text("2FA Step-Up ≥ ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Require Micro-Deposit Verified Bank", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Block outbound ACH/Bank ops until small deposits verified",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = fraud.requireVerifiedBankForAch,
                        onCheckedChange = { checked -> onUpdateFraud { it.copy(requireVerifiedBankForAch = checked) } }
                    )
                }
                OutlinedTextField(
                    value = fraud.fraudWebhookUrl,
                    onValueChange = { v -> onUpdateFraud { it.copy(fraudWebhookUrl = v) } },
                    label = { Text("Fraud Alert Webhook URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onSaveFraud,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("save_fraud_config_button")
                ) {
                    Text("Apply App-Wide Balance & Fraud Policy")
                }
            }
        }
    }
}

private fun triggerDeviceBiometricPrompt(
    activity: FragmentActivity?,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    if (activity == null) {
        onError("Device credential prompt requires FragmentActivity host")
        return
    }
    val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL
    val manager = BiometricManager.from(activity)
    if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
        onError("No device PIN, pattern, or biometric enrolled on this emulator/device")
        return
    }
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onError("Biometric check: $errString")
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("ISD Extension Identity Verification")
        .setSubtitle("Verify device biometric or screen lock credential")
        .setAllowedAuthenticators(authenticators)
        .build()
    prompt.authenticate(info)
}
