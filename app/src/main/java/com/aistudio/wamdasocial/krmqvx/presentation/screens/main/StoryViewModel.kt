package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.data.repository.StoryRepositoryImpl
import com.aistudio.wamdasocial.krmqvx.domain.model.Story
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.StoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

data class StoryUiState(
    val stories: List<Story> = emptyList(),
    val isLoading: Boolean = false,
    val isPublishing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class StoryViewModel(
    private val repository: StoryRepository = StoryRepositoryImpl()
) : ViewModel() {
    private val _uiState = MutableStateFlow(StoryUiState())
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()
    private var storiesJob: Job? = null

    init {
        refresh()
    }

    fun refresh(onComplete: (() -> Unit)? = null) {
        storiesJob?.cancel()
        storiesJob = viewModelScope.launch {
            var refreshCompleted = false
            repository.observeStories().collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> {
                        _uiState.update { it.copy(stories = resource.data, isLoading = false, errorMessage = null) }
                        if (!refreshCompleted) {
                            refreshCompleted = true
                            onComplete?.invoke()
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(isLoading = false, errorMessage = resource.message) }
                        if (!refreshCompleted) {
                            refreshCompleted = true
                            onComplete?.invoke()
                        }
                    }
                }
            }
        }
    }

    fun createStory(user: User, imageBytes: ByteArray, caption: String = "", textOverlay: String = "", filter: String = "original") {
        viewModelScope.launch {
            _uiState.update { it.copy(isPublishing = true, errorMessage = null, successMessage = null) }
            val story = Story(
                userId = user.id,
                username = user.username,
                userAvatarUrl = user.profileImageUrl,
                caption = caption,
                textOverlay = textOverlay,
                filter = filter
            )
            when (val result = repository.createStory(story, imageBytes)) {
                is Resource.Success -> _uiState.update { it.copy(isPublishing = false, successMessage = "تم نشر اللحظة") }
                is Resource.Error -> _uiState.update { it.copy(isPublishing = false, errorMessage = result.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun markViewed(story: Story, userId: String) {
        viewModelScope.launch { repository.markViewed(story.id, userId) }
    }
}
