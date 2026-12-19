package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.wamdasocial.krmqvx.data.repository.AuthRepositoryImpl
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

class ProfileViewModel(
    private val repository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    private val _profileImageError = MutableStateFlow<String?>(null)
    val profileImageError: StateFlow<String?> = _profileImageError.asStateFlow()
    val user: StateFlow<User?> = _user.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.getCurrentUser().collect { resolvedUser ->
                    _user.value = resolvedUser
                }
            } catch (_: Exception) {
                _user.value = null
            }
        }
    }

    fun refresh(userId: String, onComplete: (() -> Unit)? = null) {
        if (userId.isBlank()) {
            onComplete?.invoke()
            return
        }
        FirebaseFirestore.getInstance().collection("users").document(userId)
            .get(Source.SERVER)
            .addOnSuccessListener { snapshot ->
                snapshot.toObject(User::class.java)?.let { _user.value = it.copy(id = snapshot.id) }
            }
            .addOnCompleteListener { onComplete?.invoke() }
    }

    fun updateProfileImage(imageBytes: ByteArray) {
        viewModelScope.launch {
            _profileImageError.value = null
            when (val result = repository.updateProfileImage(imageBytes)) {
                is Resource.Success -> _user.value = result.data
                is Resource.Error -> _profileImageError.value = result.message
                Resource.Loading -> Unit
            }
        }
    }

    fun clearProfileImageError() {
        _profileImageError.value = null
    }

    fun updatePreferences(privateAccount: Boolean? = null, activityStatus: Boolean? = null, notifications: Boolean? = null) {
        _user.value = _user.value?.copy(
            isPrivate = privateAccount ?: _user.value?.isPrivate ?: false,
            activityStatus = activityStatus ?: _user.value?.activityStatus ?: true,
            appNotifications = notifications ?: _user.value?.appNotifications ?: true
        )
    }

    suspend fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        specialty: String = "",
        website: String = "",
        contactNumber: String = ""
    ): String? {
        return when (val result = repository.updateProfile(displayName, username, bio, specialty, website, contactNumber)) {
            is Resource.Success -> {
                _user.value = result.data
                null
            }
            is Resource.Error -> result.message
            Resource.Loading -> "جارٍ حفظ البيانات"
        }
    }
}
