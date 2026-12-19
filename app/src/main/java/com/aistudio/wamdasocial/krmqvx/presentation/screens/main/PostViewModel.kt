package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Comment
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.PostRepository
import com.aistudio.wamdasocial.krmqvx.data.repository.PostRepositoryImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostUiState(
    val posts: List<Post> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val isLoading: Boolean = false,
    val isPublishing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class PostViewModel(
    private val repository: PostRepository = PostRepositoryImpl()
) : ViewModel() {
    private val _uiState = MutableStateFlow(PostUiState())
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()
    private var commentsJob: Job? = null
    private var feedJob: Job? = null

    init {
        observeFeed()
    }

    fun observeFeed(onFirstResult: (() -> Unit)? = null) {
        feedJob?.cancel()
        feedJob = viewModelScope.launch {
            var refreshCompleted = false
            repository.observeFeed().collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(posts = resource.data, isLoading = false, errorMessage = null)
                        }
                        if (!refreshCompleted) {
                            refreshCompleted = true
                            onFirstResult?.invoke()
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(isLoading = false, errorMessage = resource.message) }
                        if (!refreshCompleted) {
                            refreshCompleted = true
                            onFirstResult?.invoke()
                        }
                    }
                }
            }
        }
    }

    fun refresh(onComplete: (() -> Unit)? = null) = observeFeed(onComplete)

    fun createPost(
        caption: String,
        mediaBytes: ByteArray?,
        user: User,
        location: String = "",
        allowComments: Boolean = true,
        isReel: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isPublishing = true, errorMessage = null, successMessage = null) }
            val post = Post(
                authorId = user.id,
                authorName = user.displayName.ifBlank { "مستخدم ومضة" },
                authorUsername = user.username,
                authorAvatarUrl = user.profileImageUrl,
                caption = caption.trim(),
                location = location.trim(),
                allowComments = allowComments,
                isReel = isReel
            )
            when (val result = repository.createPost(post, mediaBytes, isReel)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isPublishing = false, successMessage = "تم نشر الومضة")
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isPublishing = false, errorMessage = result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun toggleLike(postId: String, userId: String) {
        viewModelScope.launch {
            when (val result = repository.toggleLike(postId, userId)) {
                is Resource.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                else -> Unit
            }
        }
    }

    fun observeComments(postId: String) {
        commentsJob?.cancel()
        commentsJob = viewModelScope.launch {
            repository.observeComments(postId).collect { resource ->
                when (resource) {
                    is Resource.Success -> _uiState.update { it.copy(comments = resource.data) }
                    is Resource.Error -> _uiState.update { it.copy(errorMessage = resource.message) }
                    Resource.Loading -> Unit
                }
            }
        }
    }

    fun addComment(postId: String, text: String, user: User) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val comment = Comment(
                postId = postId,
                authorId = user.id,
                authorName = user.displayName.ifBlank { "مستخدم ومضة" },
                authorUsername = user.username,
                authorAvatarUrl = user.profileImageUrl,
                text = trimmed
            )
            when (val result = repository.addComment(postId, comment)) {
                is Resource.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                else -> Unit
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
