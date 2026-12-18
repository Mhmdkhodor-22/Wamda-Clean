package com.aistudio.wamdasocial.krmqvx.domain.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Comment
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun observeFeed(): Flow<Resource<List<Post>>>
    suspend fun createPost(post: Post, mediaBytes: ByteArray? = null, isVideo: Boolean = false): Resource<Post>
    suspend fun toggleLike(postId: String, userId: String): Resource<Boolean>
    fun observeComments(postId: String): Flow<Resource<List<Comment>>>
    suspend fun addComment(postId: String, comment: Comment): Resource<Comment>
}
