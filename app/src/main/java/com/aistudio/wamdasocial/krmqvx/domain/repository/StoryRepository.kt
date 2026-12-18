package com.aistudio.wamdasocial.krmqvx.domain.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Story
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import kotlinx.coroutines.flow.Flow

interface StoryRepository {
    fun observeStories(): Flow<Resource<List<Story>>>
    suspend fun createStory(story: Story, imageBytes: ByteArray): Resource<Story>
    suspend fun markViewed(storyId: String, userId: String): Resource<Unit>
}
