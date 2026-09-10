package com.pe.losjardines.usecases.login

import com.pe.losjardines.domain.repository.AuthRepository

class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend fun invoke() = authRepository.logout()
}
