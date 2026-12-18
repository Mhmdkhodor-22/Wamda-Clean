package com.aistudio.wamdasocial.krmqvx.domain.model

data class Comment(
    val commentId: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorAvatarUrl: String = "",
    val text: String = "",
    val createdAt: Long = 0L
)
