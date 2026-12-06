package com.example.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedPayload(
    val ciphertext: String,
    val iv: String
)

object E2eeCrypto {
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val IV_BYTES = 12

    private fun deriveRoomKey(roomId: String, participantUids: List<String>): SecretKeySpec {
        val sortedSeed = (participantUids.sorted().joinToString(":") + "|$roomId|VixerMovieE2EE_v1").toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(sortedSeed)
        return SecretKeySpec(digest, "AES")
    }

    fun fingerprintForUser(uid: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest("VixerE2EE:$uid".toByteArray(Charsets.UTF_8))
        return digest.take(8).joinToString(":") { "%02X".format(it) }
    }

    fun encrypt(plaintext: String, roomId: String, participantUids: List<String>): EncryptedPayload {
        val key = deriveRoomKey(roomId, participantUids)
        val iv = ByteArray(IV_BYTES).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return EncryptedPayload(
            ciphertext = Base64.encodeToString(cipherBytes, Base64.NO_WRAP),
            iv = Base64.encodeToString(iv, Base64.NO_WRAP)
        )
    }

    fun decrypt(ciphertextB64: String, ivB64: String, roomId: String, participantUids: List<String>): String {
        return try {
            val key = deriveRoomKey(roomId, participantUids)
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val cipherBytes = Base64.decode(ciphertextB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } catch (_: Exception) {
            "[Encrypted message]"
        }
    }
}

object InputSanitizer {
    fun escapeText(raw: String, maxLen: Int = 120): String {
        return raw.trim()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
            .take(maxLen)
    }

    fun unescapeDisplay(escaped: String): String {
        return escaped
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
    }

    fun isSafeWebUrl(url: String): Boolean {
        val trimmed = url.trim().lowercase()
        if (trimmed.isEmpty()) return false
        if (trimmed.startsWith("javascript:") || trimmed.startsWith("data:") || trimmed.startsWith("file:")) {
            return false
        }
        return trimmed.startsWith("https://") || trimmed.startsWith("http://")
    }

    fun isDirectVideoStream(url: String): Boolean {
        val lower = url.trim().lowercase().substringBefore("?")
        return lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".m3u8")
    }
}
