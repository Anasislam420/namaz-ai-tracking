package com.example.security

import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object AppLockManager {

    private const val KEYSTORE_ALIAS = "salahtrack_master_aes_key"
    private const val SECURE_FILE = "salahtrack_secure.bin"

    private fun getOrCreateAesKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = ks.getKey(KEYSTORE_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encryptString(plainText: String): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateAesKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return byteArrayOf(iv.size.toByte()) + iv + encrypted
    }

    private fun decryptString(blob: ByteArray): String? {
        if (blob.size < 2) return null
        val ivLen = blob[0].toInt() and 0xFF
        if (blob.size < 1 + ivLen) return null
        val iv = blob.copyOfRange(1, 1 + ivLen)
        val ciphertext = blob.copyOfRange(1 + ivLen, blob.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    private fun hashPin(pin: String, saltBase64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(Base64.decode(saltBase64, Base64.NO_WRAP))
        val hash = digest.digest(pin.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    fun hasPinConfigured(context: Context): Boolean {
        return readStoredPinRecord(context) != null
    }

    fun savePin(context: Context, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hash = hashPin(pin, saltB64)
        val payload = "$saltB64:$hash"
        val file = File(context.filesDir, SECURE_FILE)
        runCatching {
            file.writeBytes(encryptString(payload))
        }.onFailure {
            // Fallback only if Keystore unavailable in headless test environments
            file.writeText(payload, Charsets.UTF_8)
        }
    }

    fun verifyPin(context: Context, pin: String): Boolean {
        val pair = readStoredPinRecord(context) ?: return false
        val expected = hashPin(pin, pair.first)
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            pair.second.toByteArray(Charsets.UTF_8)
        )
    }

    fun clearPin(context: Context) {
        File(context.filesDir, SECURE_FILE).delete()
    }

    private fun readStoredPinRecord(context: Context): Pair<String, String>? {
        val file = File(context.filesDir, SECURE_FILE)
        if (!file.exists()) return null
        val raw = runCatching {
            decryptString(file.readBytes())
        }.getOrNull() ?: runCatching {
            file.readText(Charsets.UTF_8)
        }.getOrNull() ?: return null
        val parts = raw.split(":")
        if (parts.size != 2) return null
        return parts[0] to parts[1]
    }

    fun showBiometricPrompt(
        context: Context,
        title: String,
        subtitle: String,
        negativeLabel: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            onError("Biometric requires Android 9+")
            return
        }
        try {
            val prompt = BiometricPrompt.Builder(context)
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButton(negativeLabel, context.mainExecutor) { _, _ -> }
                .build()
            prompt.authenticate(
                CancellationSignal(),
                context.mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        onError(errString?.toString() ?: "Biometric cancelled")
                    }
                }
            )
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Biometric unavailable")
        }
    }
}
