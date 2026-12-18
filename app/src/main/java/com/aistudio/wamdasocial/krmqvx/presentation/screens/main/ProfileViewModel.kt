package com.aistudio.wamdasocial.krmqvx.presentation.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.wamdasocial.krmqvx.data.repository.AuthRepositoryImpl
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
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
}
