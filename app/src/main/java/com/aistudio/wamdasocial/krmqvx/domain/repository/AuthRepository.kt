package com.aistudio.wamdasocial.krmqvx.domain.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.User

interface AuthRepository {
    val currentUserId: String?
    suspend fun signIn(email: String, password: String): Resource<User>
    suspend fun signUp(email: String, password: String, displayName: String): Resource<User>
    suspend fun signOut()
}
