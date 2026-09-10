package com.pe.losjardines.domain.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.AuthSession

/** Sesion del usuario del hotel. El dominio no sabe que proveedor la respalda. */
interface AuthRepository {
    fun isLoggedIn(): Boolean
    suspend fun login(email: String, password: String): Either<Failure, AuthSession>
    suspend fun logout()
}
