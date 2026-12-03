package com.example.ucp2.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State UI tunggal untuk layar Login dan Register (pola unidirectional data flow MVVM).
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loginSuccess: Boolean = false,
    val registerSuccess: Boolean = false
)

/**
 * ViewModel fitur autentikasi (Login & Register).
 * Melakukan validasi client-side yang selaras dengan ternak-be/src/validations/auth.validation.js
 * sebelum memanggil REST API agar respon error langsung terlihat tanpa membebani jaringan.
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /** Memproses login user dan menyimpan JWT ke SessionManager melalui AuthRepository. */
    fun login(email: String, password: String) {
        val validationError = validateLogin(email, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.login(email, password)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, loginSuccess = true) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Login gagal")
                    }
                }
        }
    }

    /** Memproses pendaftaran akun baru ke POST /api/v1/auth/register. */
    fun register(username: String, email: String, password: String) {
        val validationError = validateRegister(username, email, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.register(username, email, password)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = msg,
                            registerSuccess = true
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Registrasi gagal")
                    }
                }
        }
    }

    /** Menghapus pesan error/sukses saat user mulai mengetik ulang atau berpindah layar. */
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    /** Mengonsumsi event navigasi sekali pakai agar tidak terpicu ulang saat rekomposisi. */
    fun consumeNavigationEvents() {
        _uiState.update { it.copy(loginSuccess = false, registerSuccess = false) }
    }

    companion object {
        // Regex email murni Kotlin agar mudah diuji lewat JUnit tanpa ketergantungan Android framework
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        /** Validasi input login di sisi client. */
        fun validateLogin(email: String, password: String): String? {
            val cleanEmail = email.trim()
            return when {
                cleanEmail.isEmpty() -> "Email wajib diisi"
                !EMAIL_REGEX.matches(cleanEmail) -> "Format email tidak valid"
                password.isBlank() -> "Kata sandi wajib diisi"
                else -> null
            }
        }

        /** Validasi input register sesuai aturan backend auth.validation.js. */
        fun validateRegister(username: String, email: String, password: String): String? {
            val cleanUsername = username.trim()
            val cleanEmail = email.trim()
            return when {
                cleanUsername.isEmpty() -> "Username wajib diisi"
                cleanUsername.length < 3 -> "Username minimal 3 karakter"
                cleanUsername.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
                cleanEmail.isEmpty() -> "Email wajib diisi"
                !EMAIL_REGEX.matches(cleanEmail) -> "Format email salah"
                password.length < 8 -> "Password minimal 8 karakter"
                else -> null
            }
        }

        /** Factory manual untuk membuat AuthViewModel tanpa Hilt/Koin. */
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
