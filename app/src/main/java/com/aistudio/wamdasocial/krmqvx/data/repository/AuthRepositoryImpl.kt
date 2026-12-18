package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth

class AuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {
    override val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    override suspend fun signIn(email: String, password: String): Resource<User> =
        Resource.Error("Authentication setup is ready for Phase 1")

    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): Resource<User> = Resource.Error("Authentication setup is ready for Phase 1")

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }
}
