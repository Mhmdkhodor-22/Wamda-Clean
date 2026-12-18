package com.aistudio.wamdasocial.krmqvx.domain.model

data class Post(
    val id: String = "",
    val authorId: String = "",
    val mediaUrl: String = "",
    val caption: String = "",
    val likeCount: Int = 0,
    val createdAtMillis: Long = 0L
)
