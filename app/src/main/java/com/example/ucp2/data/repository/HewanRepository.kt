package com.example.ucp2.data.repository

import com.example.ucp2.data.local.SessionManager
import com.example.ucp2.data.remote.ApiErrorParser
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.data.remote.dto.HewanDto
import com.example.ucp2.data.remote.dto.HewanRequest
import java.io.IOException

/**
 * Exception khusus saat backend mengembalikan HTTP 401 (token tidak ada)
 * atau HTTP 403 (token tidak valid / kedaluwarsa), agar UI langsung mengarahkan ke Login.
 */
class SessionExpiredException(message: String) : Exception(message)

/**
 * Repository manajemen katalog hewan ternak (Model dalam MVVM).
 * Seluruh endpoint otomatis membawa Bearer JWT melalui AuthInterceptor.
 */
class HewanRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    /** Mengambil seluruh daftar hewan dari GET /api/v1/hewan. */
    suspend fun getAllHewan(): Result<List<HewanDto>> = safeCall {
        val response = apiService.getAllHewan()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body.data)
        } else {
            Result.failure(mapHttpError(response.code(), response.errorBody()?.string(), "Gagal memuat katalog hewan"))
        }
    }

    /** Mengambil detail satu hewan dari GET /api/v1/hewan/:id. */
    suspend fun getHewanById(id: Int): Result<HewanDto> = safeCall {
        val response = apiService.getHewanById(id)
        val data = response.body()?.data
        if (response.isSuccessful && data != null) {
            Result.success(data)
        } else {
            Result.failure(mapHttpError(response.code(), response.errorBody()?.string(), "Data hewan tidak ditemukan"))
        }
    }

    /** Menambahkan data hewan baru melalui POST /api/v1/hewan. */
    suspend fun createHewan(request: HewanRequest): Result<HewanDto> = safeCall {
        val response = apiService.createHewan(request)
        val data = response.body()?.data
        if (response.isSuccessful && data != null) {
            Result.success(data)
        } else {
            Result.failure(mapHttpError(response.code(), response.errorBody()?.string(), "Gagal menambahkan hewan"))
        }
    }

    /** Memperbarui data hewan melalui PUT /api/v1/hewan/:id. */
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<HewanDto> = safeCall {
        val response = apiService.updateHewan(id, request)
        val data = response.body()?.data
        if (response.isSuccessful && data != null) {
            Result.success(data)
        } else {
            Result.failure(mapHttpError(response.code(), response.errorBody()?.string(), "Gagal memperbarui data hewan"))
        }
    }

    /** Menghapus data hewan melalui DELETE /api/v1/hewan/:id. */
    suspend fun deleteHewan(id: Int): Result<String> = safeCall {
        val response = apiService.deleteHewan(id)
        if (response.isSuccessful) {
            Result.success(response.body()?.message ?: "Data hewan berhasil dihapus")
        } else {
            Result.failure(mapHttpError(response.code(), response.errorBody()?.string(), "Gagal menghapus data hewan"))
        }
    }

    /** Pembungkus panggilan jaringan agar error koneksi/timeout tertangani seragam. */
    private suspend fun <T> safeCall(block: suspend () -> Result<T>): Result<T> {
        return try {
            block()
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend ternak-be aktif."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tak terduga"))
        }
    }

    /** Memetakan error HTTP dan otomatis menghapus sesi lokal bila token ditolak (401/403). */
    private fun mapHttpError(code: Int, errorBody: String?, fallback: String): Exception {
        val parsed = ApiErrorParser.parse(errorBody, fallback)
        return if (code == 401 || code == 403) {
            sessionManager.clearSession()
            SessionExpiredException(parsed)
        } else {
            Exception(parsed)
        }
    }
}
