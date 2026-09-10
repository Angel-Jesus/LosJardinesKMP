package com.pe.losjardines.usecases.login

import com.pe.losjardines.domain.repository.AuthRepository

class CheckSessionUseCase(
    private val authRepository: AuthRepository
) {
    fun invoke(): Boolean = authRepository.isLoggedIn()
}
