package com.aistudio.wamdasocial.krmqvx.domain.model

data class Post(
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorAvatarUrl: String = "",
    val caption: String = "",
    val imageUrl: String = "",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val likedBy: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val location: String = "",
    val allowComments: Boolean = true,
    val isReel: Boolean = false,
    val videoUrl: String = ""
)
