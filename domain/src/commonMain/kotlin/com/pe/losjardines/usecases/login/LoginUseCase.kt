package com.pe.losjardines.usecases.login

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.AuthSession
import com.pe.losjardines.domain.repository.AuthRepository
import kotlin.coroutines.cancellation.CancellationException

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(email: String, password: String): AuthSession =
        authRepository.login(email, password).getOrThrow()
}
