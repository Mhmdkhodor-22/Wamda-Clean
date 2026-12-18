package com.aistudio.wamdasocial.krmqvx.domain.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Comment
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun observeFeed(): Flow<Resource<List<Post>>>
    suspend fun createPost(post: Post): Resource<Post>
    suspend fun observeComments(postId: String): Flow<Resource<List<Comment>>>
}
