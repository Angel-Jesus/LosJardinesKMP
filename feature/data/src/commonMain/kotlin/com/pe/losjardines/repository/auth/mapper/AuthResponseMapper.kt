package com.pe.losjardines.repository.auth.mapper

import com.pe.losjardines.firebase.auth.model.AuthResponse
import com.pe.losjardines.domain.model.AuthSession

fun AuthResponse.toData(): AuthSession = AuthSession(
    uid = this.uid,
    isEmailVerified = this.isEmailVerified,
    providerId = this.providerId
)