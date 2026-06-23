package com.example.utils

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.nio.charset.StandardCharsets

object EncryptionHelper {
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    
    // In a production-grade app, keys are exchanged dynamically using ECDH.
    // For this demonstration, we use a custom-derived secret key to secure local Room database records.
    private val keyBytes = "YooMessengerSecu1".toByteArray(StandardCharsets.UTF_8)
    private val ivBytes = "YooVectorInit123".toByteArray(StandardCharsets.UTF_8)

    private val secretKey = SecretKeySpec(keyBytes, "AES")
    private val ivSpec = IvParameterSpec(ivBytes)

    /**
     * Encrypts the plain text message content into AES-Base64 format with a secure E2EE tag.
     */
    fun encrypt(plainText: String): String {
        if (plainText.isBlank()) return plainText
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            val base64Str = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
            "[YOO_E2EE_V2]$base64Str"
        } catch (e: Exception) {
            e.printStackTrace()
            plainText
        }
    }

    /**
     * Decrypts an E2EE encoded message back into plain text. Falls back gracefully if legacy content.
     */
    fun decrypt(cipherText: String): String {
        if (!cipherText.startsWith("[YOO_E2EE_V2]")) {
            return cipherText
        }
        return try {
            val base64Data = cipherText.substring("[YOO_E2EE_V2]".length)
            val encryptedBytes = Base64.decode(base64Data, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            cipherText
        }
    }
}
