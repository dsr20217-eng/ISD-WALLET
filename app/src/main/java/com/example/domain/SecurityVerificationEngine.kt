package com.example.domain

import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.pow

data class IdentityKycProfile(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val country: String = "US",
    val documentType: String = "Passport / Gov ID",
    val documentRefLast4: String = "",
    val kycStatus: String = "NOT_SUBMITTED",
    val updatedAtMillis: Long = 0L
)

data class FraudProtectionConfig(
    val maxSingleTxUsd: String = "25000.00",
    val maxDailyUsd: String = "100000.00",
    val maxAccountBalanceUsd: String = "10000000.00",
    val uncappedMaxTransfers: Boolean = false,
    val require2FaAboveUsd: String = "1000.00",
    val requireVerifiedBankForAch: Boolean = false,
    val allowlistOnlyExternal: Boolean = false,
    val fraudWebhookUrl: String = ""
)

data class TwoFactorConfig(
    val totpEnabled: Boolean = false,
    val totpSecretBase32: String = "",
    val biometricLockEnabled: Boolean = false,
    val preferredLoginMethod: String = "Passkey / Biometric + 2FA TOTP",
    val lastVerifiedMillis: Long = 0L
)

data class TreasuryRateEntry(
    val recordDate: String,
    val securityDesc: String,
    val securityTypeDesc: String,
    val avgInterestRatePct: String
)

data class RdapDomainRecord(
    val domain: String,
    val handle: String = "",
    val registrarName: String = "",
    val statuses: List<String> = emptyList(),
    val nameservers: List<String> = emptyList(),
    val dnsARecords: List<String> = emptyList(),
    val dnsTxtRecords: List<String> = emptyList(),
    val rdapUrl: String = "",
    val fetchedAtMillis: Long = System.currentTimeMillis(),
    val error: String? = null
)

sealed interface TransferPolicyDecision {
    data object Allowed : TransferPolicyDecision
    data class Requires2Fa(val reason: String) : TransferPolicyDecision
    data class Blocked(val reason: String) : TransferPolicyDecision
}

object SecurityVerificationEngine {
    private const val BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun generateBase32Secret(numBytes: Int = 20): String {
        val bytes = ByteArray(numBytes)
        SecureRandom().nextBytes(bytes)
        val out = StringBuilder((numBytes * 8 + 4) / 5)
        var buffer = 0
        var bitsLeft = 0
        for (b in bytes) {
            buffer = (buffer shl 8) or (b.toInt() and 0xFF)
            bitsLeft += 8
            while (bitsLeft >= 5) {
                val index = (buffer shr (bitsLeft - 5)) and 0x1F
                bitsLeft -= 5
                out.append(BASE32_ALPHABET[index])
            }
        }
        if (bitsLeft > 0) {
            val index = (buffer shl (5 - bitsLeft)) and 0x1F
            out.append(BASE32_ALPHABET[index])
        }
        return out.toString()
    }

    fun decodeBase32(input: String): ByteArray {
        val clean = input.uppercase().filter { it in BASE32_ALPHABET }
        if (clean.isEmpty()) return ByteArray(0)
        val result = ArrayList<Byte>(clean.length * 5 / 8)
        var buffer = 0
        var bitsLeft = 0
        for (c in clean) {
            val value = BASE32_ALPHABET.indexOf(c)
            if (value < 0) continue
            buffer = (buffer shl 5) or value
            bitsLeft += 5
            if (bitsLeft >= 8) {
                result.add(((buffer shr (bitsLeft - 8)) and 0xFF).toByte())
                bitsLeft -= 8
            }
        }
        return result.toByteArray()
    }

    fun generateTotpCode(
        secretBase32: String,
        timeMillis: Long = System.currentTimeMillis(),
        stepSeconds: Long = 30L,
        digits: Int = 6
    ): String {
        val keyBytes = decodeBase32(secretBase32)
        if (keyBytes.isEmpty()) return "000000"
        val counter = (timeMillis / 1000L) / stepSeconds
        val msg = ByteBuffer.allocate(8).putLong(counter).array()
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(keyBytes, "HmacSHA1"))
        val hash = mac.doFinal(msg)
        val offset = hash[hash.size - 1].toInt() and 0x0F
        val binary = ((hash[offset].toInt() and 0x7F) shl 24) or
            ((hash[offset + 1].toInt() and 0xFF) shl 16) or
            ((hash[offset + 2].toInt() and 0xFF) shl 8) or
            (hash[offset + 3].toInt() and 0xFF)
        val mod = 10.0.pow(digits.toDouble()).toInt()
        return (binary % mod).toString().padStart(digits, '0')
    }

    fun verifyTotpCode(
        secretBase32: String,
        code: String,
        timeMillis: Long = System.currentTimeMillis(),
        windowSteps: Int = 1
    ): Boolean {
        val clean = code.trim()
        if (clean.length != 6 || !clean.all { it.isDigit() }) return false
        for (offset in -windowSteps..windowSteps) {
            val candidateTime = timeMillis + offset * 30_000L
            if (generateTotpCode(secretBase32, candidateTime) == clean) {
                return true
            }
        }
        return false
    }

    fun buildOtpAuthUri(accountLabel: String, secretBase32: String): String {
        val safeLabel = accountLabel.trim().ifBlank { "isd-account" }.replace(" ", "_")
        return "otpauth://totp/ISDExtension:$safeLabel?secret=$secretBase32&issuer=ISDExtension&algorithm=SHA1&digits=6&period=30"
    }

    fun evaluateTransferPolicy(
        amountText: String,
        currency: String,
        isVerifiedBankRail: Boolean,
        fraud: FraudProtectionConfig,
        twoFactor: TwoFactorConfig
    ): TransferPolicyDecision {
        val amount = amountText.trim().replace(",", "").toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            return TransferPolicyDecision.Blocked("Enter a valid positive transfer amount.")
        }
        if (fraud.requireVerifiedBankForAch && !isVerifiedBankRail && currency.equals("USD", ignoreCase = true)) {
            return TransferPolicyDecision.Blocked(
                "Fraud policy requires micro-deposit verification on the bank rail before USD transfers."
            )
        }
        val singleLimit = fraud.maxSingleTxUsd.trim().replace(",", "").toDoubleOrNull() ?: 25000.0
        if (!fraud.uncappedMaxTransfers && currency.equals("USD", ignoreCase = true) && amount > singleLimit) {
            return TransferPolicyDecision.Blocked(
                "Blocked by Fraud Policy: $$amount exceeds single-tx cap of $$singleLimit."
            )
        }
        val stepUpThreshold = fraud.require2FaAboveUsd.trim().replace(",", "").toDoubleOrNull() ?: 1000.0
        val recentlyVerified = (System.currentTimeMillis() - twoFactor.lastVerifiedMillis) < 5 * 60_000L
        if (twoFactor.totpEnabled && currency.equals("USD", ignoreCase = true) && amount >= stepUpThreshold && !recentlyVerified) {
            return TransferPolicyDecision.Requires2Fa(
                "2-Step Verification required for transfers ≥ $$stepUpThreshold."
            )
        }
        return TransferPolicyDecision.Allowed
    }
}
