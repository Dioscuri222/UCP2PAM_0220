package com.example.ucp2.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Model data hewan ternak yang merepresentasikan tabel `Hewans` pada backend Sequelize
 * (ternak-be/src/models/Hewan.model.js).
 */
data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * Payload request untuk POST /api/v1/hewan (Create) dan PUT /api/v1/hewan/:id (Update).
 * Status mengikuti ENUM backend: "tersedia" atau "terjual".
 */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Long,
    val status: String = "tersedia"
)

/**
 * Respons GET /api/v1/hewan (daftar seluruh katalog hewan diurutkan terbaru).
 */
data class HewanListResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: List<HewanDto> = emptyList()
)

/**
 * Respons GET /api/v1/hewan/:id, POST /api/v1/hewan, dan PUT /api/v1/hewan/:id.
 */
data class HewanDetailResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: HewanDto? = null
)

/**
 * Respons dasar untuk operasi DELETE /api/v1/hewan/:id.
 */
data class BasicResponse(
    val success: Boolean = false,
    val message: String = ""
)
