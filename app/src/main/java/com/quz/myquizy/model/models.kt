package com.quz.myquizy.model

import kotlinx.serialization.Serializable

@Serializable
data class SignupRequest(
    val fullName: String,
    val email: String,
    val username: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class UserResponse(
    val id: String,
    val fullName: String,
    val email: String,
    val username: String,
    val avatar: String? = null,
    val bio: String? = null,
    val followers: Int = 0,
    val following: Int = 0
)

@Serializable
data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    val token: String? = null,
    val user: UserResponse? = null,
    val isSuccessful: Boolean
)