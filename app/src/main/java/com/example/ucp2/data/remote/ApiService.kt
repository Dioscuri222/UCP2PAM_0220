package com.example.ucp2.data.remote

import com.example.ucp2.data.remote.dto.BasicResponse
import com.example.ucp2.data.remote.dto.HewanDetailResponse
import com.example.ucp2.data.remote.dto.HewanListResponse
import com.example.ucp2.data.remote.dto.HewanRequest
import com.example.ucp2.data.remote.dto.LoginRequest
import com.example.ucp2.data.remote.dto.LoginResponse
import com.example.ucp2.data.remote.dto.RegisterRequest
import com.example.ucp2.data.remote.dto.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Kontrak RESTful API Retrofit yang terhubung ke backend ternak-be (/api/v1/).
 * Endpoint /auth bersifat publik; seluruh endpoint /hewan dilindungi JWT middleware.
 */
interface ApiService {

    // === AUTH (Public) ===

    /** Mendaftarkan akun pengguna baru ke tabel Accounts. */
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    /** Autentikasi pengguna untuk memperoleh JWT token (berlaku 1 hari). */
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // === HEWAN TERNAK (Protected - Bearer JWT) ===

    /** Mengambil seluruh daftar katalog hewan ternak (terbaru di atas). */
    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    /** Mengambil detail satu hewan ternak berdasarkan ID. */
    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanDetailResponse>

    /** Menambahkan data hewan ternak baru ke database MySQL. */
    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanDetailResponse>

    /** Memperbarui data hewan ternak berdasarkan ID. */
    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    /** Menghapus data hewan ternak berdasarkan ID. */
    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<BasicResponse>
}
