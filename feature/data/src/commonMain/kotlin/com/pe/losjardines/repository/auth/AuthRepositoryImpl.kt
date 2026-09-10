package com.pe.losjardines.repository.auth

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.firebase.base.BaseClient
import com.pe.losjardines.firebase.auth.LoginManager
import com.pe.losjardines.domain.repository.AuthRepository
import com.pe.losjardines.repository.auth.mapper.toData
import com.pe.losjardines.domain.model.AuthSession
import com.pe.losjardines.utils.NetworkChecker

class AuthRepositoryImpl(
    private val loginManager: LoginManager,
    networkChecker: NetworkChecker
): BaseClient(networkChecker), AuthRepository {

    override fun isLoggedIn(): Boolean{
        return loginManager.isLoggedIn()
    }
    override suspend fun login(email: String, password: String): Either<Failure, AuthSession>{
        return callAuth {
           loginManager.login(email, password).toData()
        }
    }

    override suspend fun logout(){
        loginManager.logout()
    }
}