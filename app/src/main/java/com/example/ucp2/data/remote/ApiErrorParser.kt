package com.example.ucp2.data.remote

import com.google.gson.JsonParser

/**
 * Parser pesan error dari REST API ternak-be.
 * Menangani 3 format error berbeda di backend:
 * 1) express-validator (validate.middleware.js): { "success": false, "errors": [{ "msg": "..." }] }
 * 2) auth/middleware: { "message": "..." }
 * 3) hewan controller: { "success": false, "message": "..." }
 */
object ApiErrorParser {

    /**
     * Mengekstrak pesan error yang ramah pengguna dari body JSON error HTTP.
     * Mengembalikan [fallback] jika body kosong atau bukan JSON valid.
     */
    fun parse(errorBody: String?, fallback: String = "Terjadi kesalahan pada server"): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val root = JsonParser.parseString(errorBody).asJsonObject

            // Prioritas 1: Array error dari express-validator
            val errors = root.getAsJsonArray("errors")
            if (errors != null && errors.size() > 0) {
                val messages = errors.mapNotNull { elem ->
                    runCatching { elem.asJsonObject.get("msg")?.asString }.getOrNull()
                }.filter { it.isNotBlank() }
                if (messages.isNotEmpty()) return messages.joinToString("\n")
            }

            // Prioritas 2: Field "message" tunggal dari controller / authMiddleware
            val message = root.get("message")?.asString
            if (!message.isNullOrBlank()) message else fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
