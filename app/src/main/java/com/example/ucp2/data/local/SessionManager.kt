package com.example.ucp2.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Pengelola sesi login lokal (Layer Authentication) menggunakan SharedPreferences.
 * Menyimpan JWT token serta data user aktif agar pengguna tetap login saat aplikasi dibuka kembali.
 *
 * shortcut: token disimpan di SharedPreferences plain-text (MODE_PRIVATE), upgrade ke
 * EncryptedSharedPreferences / DataStore jika aplikasi dirilis ke produksi.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Menyimpan JWT token dan profil singkat user setelah login berhasil. */
    fun saveSession(token: String, userId: String, username: String, email: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    /** Mengambil JWT token yang akan disisipkan oleh AuthInterceptor ke header Authorization. */
    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    /** Mengambil ID user yang sedang login. */
    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    /** Mengambil username untuk ditampilkan di header katalog TernakKU. */
    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)

    /** Mengambil email user yang sedang login. */
    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    /** Mengecek apakah user memiliki token sesi aktif (menentukan startDestination NavGraph). */
    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    /** Menghapus seluruh sesi lokal saat user logout atau token kedaluwarsa (HTTP 401/403). */
    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "ternakku_session_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
    }
}
