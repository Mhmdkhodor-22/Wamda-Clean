package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Comment
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class PostRepositoryImpl : PostRepository {
    override fun observeFeed(): Flow<Resource<List<Post>>> =
        flowOf(Resource.Success(emptyList()))

    override suspend fun createPost(post: Post): Resource<Post> =
        Resource.Error("Post creation is ready for Phase 1")

    override suspend fun observeComments(postId: String): Flow<Resource<List<Comment>>> =
        flowOf(Resource.Success(emptyList()))
}
