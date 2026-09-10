package com.pe.losjardines.domain.model

data class AuthSession(
    val uid: String,
    val isEmailVerified: Boolean,
    val providerId: String
)
