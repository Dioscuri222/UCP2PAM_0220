package com.example.ucp2.data.repository

import com.example.ucp2.data.local.SessionManager
import com.example.ucp2.data.remote.ApiErrorParser
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.data.remote.dto.LoginRequest
import com.example.ucp2.data.remote.dto.LoginResponse
import com.example.ucp2.data.remote.dto.RegisterRequest
import java.io.IOException

/**
 * Repository autentikasi (bagian Model dalam arsitektur MVVM).
 * Menjembatani AuthViewModel dengan REST API /auth dan penyimpanan sesi JWT lokal.
 */
class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    /**
     * Mendaftarkan akun baru ke backend.
     * Mengembalikan pesan sukses jika HTTP 201, atau failure dengan pesan validasi backend.
     */
    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Registrasi Berhasil")
            } else {
                val msg = ApiErrorParser.parse(response.errorBody()?.string(), "Registrasi gagal")
                Result.failure(Exception(msg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend ternak-be aktif."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat registrasi"))
        }
    }

    /**
     * Melakukan login ke backend dan menyimpan JWT token ke SessionManager saat berhasil.
     */
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val cleanEmail = email.trim()
            val response = apiService.login(LoginRequest(email = cleanEmail, password = password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                // Simpan token JWT agar otomatis dikirim oleh AuthInterceptor pada request /hewan
                sessionManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username,
                    email = cleanEmail
                )
                Result.success(body)
            } else {
                val msg = ApiErrorParser.parse(response.errorBody()?.string(), "Email atau password salah")
                Result.failure(Exception(msg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend ternak-be aktif."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat login"))
        }
    }

    /** Mengecek status login aktif dari SessionManager. */
    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    /** Mengambil username user yang sedang login. */
    fun getUsername(): String = sessionManager.getUsername() ?: "Peternak"

    /** Mengambil email user yang sedang login. */
    fun getEmail(): String = sessionManager.getEmail() ?: ""

    /** Menghapus token JWT lokal saat user keluar dari aplikasi. */
    fun logout() {
        sessionManager.clearSession()
    }
}
