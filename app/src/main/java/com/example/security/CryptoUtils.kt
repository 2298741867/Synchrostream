package com.example.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoUtils {
    private const val AES_KEY_STRING = "SynchroStreamSecureKeyVault2026!" // 256-bit AES demo key
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128

    fun maskKey(rawKey: String): String {
        if (rawKey.length <= 8) return "••••••••"
        val prefix = rawKey.take(4)
        val suffix = rawKey.takeLast(4)
        return "$prefix••••••••$suffix"
    }

    fun encryptPayload(plainText: String): String {
        return try {
            val keyBytes = AES_KEY_STRING.toByteArray(Charsets.UTF_8).copyOf(32)
            val secretKey = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val iv = ByteArray(GCM_IV_LENGTH)
            SecureRandom().nextBytes(iv)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec)
            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = iv + cipherText
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            // Fallback base64 encoding if device GCM provider differs
            Base64.encodeToString(plainText.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        }
    }

    fun decryptPayload(encryptedBase64: String): String {
        return try {
            val combined = Base64.decode(encryptedBase64, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LENGTH) return "DECRYPT_ERROR"
            val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
            val cipherText = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
            val keyBytes = AES_KEY_STRING.toByteArray(Charsets.UTF_8).copyOf(32)
            val secretKey = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        } catch (e: Exception) {
            try {
                String(Base64.decode(encryptedBase64, Base64.NO_WRAP), Charsets.UTF_8)
            } catch (ignored: Exception) {
                "Unable to decrypt key"
            }
        }
    }

    fun generateRotatedKey(provider: String): String {
        val randomHex = (1..16).map { "0123456789ABCDEF".random() }.joinToString("")
        return when (provider.uppercase()) {
            "AWS" -> "AKIA$randomHex"
            "GCP" -> "AIzaSy$randomHex"
            "AZURE" -> "az-sec-$randomHex"
            "CLOUDFLARE" -> "cf-token-$randomHex"
            else -> "key-$randomHex"
        }
    }

    fun calculateProofHash(data: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(data.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }.take(16)
    }

    fun generateVoucherCode(serviceName: String): String {
        val prefix = when (serviceName.uppercase()) {
            "SPOTIFY_PREMIUM" -> "SPOT"
            "YOUTUBE_PREMIUM" -> "YTP"
            "AMAZON_MUSIC_UNLIMITED" -> "AMZN"
            "CLOUD_CREDITS" -> "CLD"
            "NETFLIX" -> "NFLX"
            else -> "PASS"
        }
        val randomChars = (1..8).map { "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".random() }.joinToString("")
        return "$prefix-$randomChars"
    }
}
