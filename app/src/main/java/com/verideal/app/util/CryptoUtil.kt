package com.verideal.app.util

import java.security.MessageDigest

object CryptoUtil {

    fun calculateSha256(input: String): String {
        return calculateSha256(input.toByteArray(Charsets.UTF_8))
    }

    fun calculateSha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(bytes)
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun generateSimulatedOtp(): String {
        val randomNum = (100000..999999).random()
        return randomNum.toString()
    }
}
