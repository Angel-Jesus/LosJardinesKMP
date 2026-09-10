package com.pe.losjardines.firebase.auth

import com.pe.losjardines.firebase.auth.model.AuthResponse
import com.pe.losjardines.firebase.auth.model.toAuthResponse
import dev.gitlive.firebase.auth.FirebaseAuth

class LoginService(private val firebaseAuth: FirebaseAuth) {

    fun isLoggedIn(): Boolean = firebaseAuth.currentUser != null

    suspend fun login(email: String, password: String): AuthResponse =
        firebaseAuth.signInWithEmailAndPassword(email, password).toAuthResponse()

    suspend fun logout() = firebaseAuth.signOut()
}
