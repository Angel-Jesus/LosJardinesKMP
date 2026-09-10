package com.pe.losjardines.repository.auth

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.firebase.base.BaseClient
import com.pe.losjardines.firebase.auth.LoginService
import com.pe.losjardines.domain.repository.AuthRepository
import com.pe.losjardines.repository.auth.mapper.toData
import com.pe.losjardines.domain.model.AuthSession
import com.pe.losjardines.utils.NetworkChecker

class AuthRepositoryImpl(
    private val loginService: LoginService,
    networkChecker: NetworkChecker
): BaseClient(networkChecker), AuthRepository {

    override fun isLoggedIn(): Boolean{
        return loginService.isLoggedIn()
    }

    override suspend fun login(email: String, password: String): Either<Failure, AuthSession>{
        return callAuth {
            loginService.login(email, password).toData()
        }
    }

    override suspend fun logout(){
        loginService.logout()
    }
}