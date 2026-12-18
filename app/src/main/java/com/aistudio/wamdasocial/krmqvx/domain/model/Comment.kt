package com.aistudio.wamdasocial.krmqvx.domain.model

data class Comment(
    val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val text: String = "",
    val createdAtMillis: Long = 0L
)
