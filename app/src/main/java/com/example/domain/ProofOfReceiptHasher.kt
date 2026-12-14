package com.example.domain

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ProofOfReceiptHasher {
    fun generateSerialNumber(timestampMillis: Long): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(timestampMillis))
        val suffix = (timestampMillis % 1_000_000L).toString().padStart(6, '0')
        return "SN-$datePart-$suffix"
    }

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun computeReceiptProofHash(
        serialNumber: String,
        txHash: String,
        skuCode: String,
        direction: String,
        railOrNetwork: String,
        counterparty: String,
        amount: String,
        currency: String,
        timestampMillis: Long
    ): String {
        val canonical = listOf(
            serialNumber.trim(),
            txHash.trim(),
            skuCode.trim(),
            direction.trim(),
            railOrNetwork.trim(),
            counterparty.trim(),
            amount.trim(),
            currency.trim(),
            timestampMillis.toString()
        ).joinToString("|")
        return sha256Hex(canonical)
    }

    fun verifyEntry(entry: PaymentLedgerEntry): Boolean {
        val expected = computeReceiptProofHash(
            serialNumber = entry.serialNumber,
            txHash = entry.txHash,
            skuCode = entry.skuCode,
            direction = entry.direction,
            railOrNetwork = entry.railOrNetwork,
            counterparty = entry.counterparty,
            amount = entry.amount,
            currency = entry.currency,
            timestampMillis = entry.timestampMillis
        )
        return expected.equals(entry.receiptProofHash, ignoreCase = true)
    }
}
