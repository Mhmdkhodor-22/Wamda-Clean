package com.aistudio.wamdasocial.krmqvx.domain.model

data class Story(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val userAvatarUrl: String = "",
    val mediaUrl: String = "",
    val createdAt: Long = 0L,
    val expiresAt: Long = createdAt + 24 * 60 * 60 * 1000L,
    val caption: String = "",
    val textOverlay: String = "",
    val filter: String = "original",
    val viewersList: List<String> = emptyList()
)
