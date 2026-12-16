package com.example.data

import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

object SecurityUtils {
    private const val ITERATIONS = 12_000
    private const val KEY_LENGTH_BITS = 256
    private val random = SecureRandom()

    @OptIn(ExperimentalEncodingApi::class)
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.encode(bytes)
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun hashPassword(password: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return Base64.encode(hash)
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun verifyPassword(password: String, saltBase64: String, expectedHashBase64: String): Boolean {
        return try {
            val actual = Base64.decode(hashPassword(password, saltBase64))
            val expected = Base64.decode(expectedHashBase64)
            MessageDigest.isEqual(actual, expected)
        } catch (_: Exception) {
            false
        }
    }

    fun generateVerificationCode(): String {
        val code = 100000 + random.nextInt(900000)
        return code.toString()
    }

    fun generatePersonalReferralCode(fullName: String): String {
        val prefix = fullName
            .uppercase()
            .replace(Regex("[^A-Z]"), "")
            .take(4)
            .padEnd(4, 'S')
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = buildString {
            repeat(4) {
                append(chars[random.nextInt(chars.length)])
            }
        }
        return "$prefix$suffix"
    }

    fun generateId(prefix: String): String {
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
        val token = buildString {
            repeat(10) {
                append(chars[random.nextInt(chars.length)])
            }
        }
        return "${prefix}_${System.currentTimeMillis()}_$token"
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.length in 5..120 &&
            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(trimmed)
    }

    fun validatePublicSocialUrl(platform: SocialPlatform, rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.length > 400) {
            return "Please enter a valid public URL (under 400 characters)."
        }
        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return "Malformed URL format."
        }
        val scheme = uri.scheme?.lowercase()
        if (scheme != "https") {
            return "Only secure https:// public profile or post URLs are allowed."
        }
        val host = uri.host?.lowercase()?.removePrefix("www.")?.removePrefix("m.") ?: ""
        if (host.isBlank() || host == "localhost" || host.startsWith("127.") ||
            host.startsWith("10.") || host.startsWith("192.168.") || host == "169.254.169.254"
        ) {
            return "Private or local network URLs are not permitted."
        }
        val allowedHosts = when (platform) {
            SocialPlatform.INSTAGRAM -> listOf("instagram.com", "instagr.am")
            SocialPlatform.YOUTUBE -> listOf("youtube.com", "youtu.be", "studio.youtube.com")
            SocialPlatform.FACEBOOK -> listOf("facebook.com", "fb.com", "fb.watch")
            SocialPlatform.TIKTOK -> listOf("tiktok.com", "vm.tiktok.com")
            SocialPlatform.TELEGRAM -> listOf("t.me", "telegram.me", "telegram.dog")
        }
        val matchesHost = allowedHosts.any { allowed -> host == allowed || host.endsWith(".$allowed") }
        if (!matchesHost) {
            return "URL must belong to ${platform.displayName} (${allowedHosts.first()})."
        }
        return null
    }
}
