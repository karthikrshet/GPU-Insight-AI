package com.example.domain

import java.security.MessageDigest

object AuditHashChain {
    fun computeHash(
        previousHash: String,
        eventType: String,
        userId: String,
        action: String,
        timestamp: Long
    ): String = sha256("$previousHash|$eventType|$userId|$action|$timestamp")

    private fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    /** Each event must have its own hash and must start with the hash of the event before it. */
    fun verifyChain(events: List<String>, hashes: List<String>): Boolean {
        if (events.size != hashes.size) return false
        return events.indices.all { i ->
            val continuesTheChain = i == 0 || events[i].startsWith("${hashes[i - 1]}|")
            continuesTheChain && sha256(events[i]) == hashes[i]
        }
    }
}
