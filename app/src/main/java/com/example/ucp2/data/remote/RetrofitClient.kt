package com.example.ucp2.data.remote

import com.example.ucp2.data.local.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Factory manual Retrofit (pendekatan "The Lazy Way" tanpa Hilt/Koin).
 * Menggunakan alamat 10.0.2.2:3000 agar Android Emulator dapat mengakses localhost:3000 di PC.
 */
object RetrofitClient {

    /**
     * Base URL backend ternak-be untuk Android Emulator.
     * Ubah ke IP LAN PC jika nanti dijalankan langsung di perangkat fisik.
     */
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    /**
     * Membuat instance [ApiService] yang sudah dilengkapi AuthInterceptor (JWT)
     * dan HttpLoggingInterceptor untuk memudahkan inspeksi traffic saat pengembangan/demo.
     */
    fun create(sessionManager: SessionManager): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            // shortcut: logging BASIC agar token & password tidak tampil penuh di Logcat; ubah ke BODY jika butuh debug payload
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
