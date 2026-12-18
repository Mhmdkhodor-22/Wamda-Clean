package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Story
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class UserRepositoryImpl : UserRepository {
    override suspend fun getUser(userId: String): Resource<User> =
        Resource.Success(User(id = userId))

    override suspend fun updateUser(user: User): Resource<User> =
        Resource.Success(user)

    override fun observeStories(): Flow<Resource<List<Story>>> =
        flowOf(Resource.Success(emptyList()))
}
