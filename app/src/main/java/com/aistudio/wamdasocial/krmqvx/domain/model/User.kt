package com.aistudio.wamdasocial.krmqvx.domain.model

data class User(
    val id: String = "",
    val username: String = "",
    val displayName: String = "",
    val profileImageUrl: String = "",
    val bio: String = "",
    val specialty: String = "",
    val website: String = "",
    val contactNumber: String = "",
    val isOnline: Boolean = false,
    val lastSeenAt: Long = 0L,
    val isPrivate: Boolean = false,
    val activityStatus: Boolean = true,
    val appNotifications: Boolean = true,
    val isDeactivated: Boolean = false
)
