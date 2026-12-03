package com.example.ucp2.data.remote.dto

/**
 * Payload request untuk endpoint POST /api/v1/auth/register.
 * Validasi backend (auth.validation.js): username min 3 karakter tanpa spasi,
 * email valid, dan password minimal 8 karakter.
 */
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

/**
 * Payload request untuk endpoint POST /api/v1/auth/login.
 */
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Data profil user yang dikembalikan oleh endpoint login maupun register.
 */
data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null
)

/**
 * Respons sukses dari endpoint POST /api/v1/auth/register (HTTP 201).
 */
data class RegisterResponse(
    val message: String,
    val data: UserDto? = null
)

/**
 * Respons sukses dari endpoint POST /api/v1/auth/login (HTTP 200).
 * Mengembalikan JWT token yang berlaku 1 hari (expiresIn: '1d') dan data user.
 */
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserDto
)
