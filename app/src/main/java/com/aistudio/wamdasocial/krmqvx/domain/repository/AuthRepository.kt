package com.aistudio.wamdasocial.krmqvx.domain.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun loginWithEmail(email: String, password: String): Flow<Resource<User>>
    fun registerUser(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): Flow<Resource<User>>
    fun resetPassword(email: String): Flow<Resource<Unit>>
    fun getCurrentUser(): Flow<User?>
    suspend fun updateProfileImage(imageBytes: ByteArray): Resource<User>
    suspend fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        specialty: String = "",
        website: String = "",
        contactNumber: String = ""
    ): Resource<User>
    suspend fun logout()
}
