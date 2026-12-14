package com.example.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.spec.ECGenParameterSpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

object LocalWalletKeyManager {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "isd_wallet_aes_master_key"
    private const val PREFS_NAME = "isd_encrypted_wallet_vault"

    fun getOrCreatePrimaryAddress(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString("primary_keystore_address", null)
        if (!existing.isNullOrBlank()) return existing
        val generated = generateProtectedEvmAddress(context)
        prefs.edit().putString("primary_keystore_address", generated).apply()
        return generated
    }

    fun generateProtectedEvmAddress(context: Context): String {
        val keyPairGen = KeyPairGenerator.getInstance("EC")
        keyPairGen.initialize(ECGenParameterSpec("secp256r1"))
        val pair = keyPairGen.generateKeyPair()

        val pubHash = MessageDigest.getInstance("SHA-256").digest(pair.public.encoded)
        val addressBytes = pubHash.copyOfRange(pubHash.size - 20, pubHash.size)
        val address = "0x" + addressBytes.joinToString("") { "%02x".format(it) }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateMasterKey())
        val encryptedPriv = cipher.doFinal(pair.private.encoded)
        val iv = cipher.iv

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("key_$address", Base64.encodeToString(encryptedPriv, Base64.NO_WRAP))
            .putString("iv_$address", Base64.encodeToString(iv, Base64.NO_WRAP))
            .apply()

        return address
    }

    private fun getOrCreateMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGen.init(spec)
        return keyGen.generateKey()
    }
}
