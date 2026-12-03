package com.example.ucp2.data.remote

import com.example.ucp2.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor sebagai Layer Authorization pada sisi client.
 * Secara otomatis menyisipkan header `Authorization: Bearer <JWT>` pada setiap request
 * terproteksi jika token tersimpan di SessionManager, agar lolos authMiddleware backend.
 */
class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.getToken()

        // Jika belum ada token (mis. saat login/register), teruskan request tanpa header Authorization
        if (token.isNullOrBlank()) {
            return chain.proceed(original)
        }

        val authorizedRequest = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authorizedRequest)
    }
}
