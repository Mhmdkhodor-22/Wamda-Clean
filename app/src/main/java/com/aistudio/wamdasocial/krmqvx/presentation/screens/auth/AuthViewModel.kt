package com.aistudio.wamdasocial.krmqvx.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.data.repository.AuthRepositoryImpl
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val currentUser: User? = null,
    val isAuthChecked: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.getCurrentUser().collect { user ->
                    _uiState.update {
                        it.copy(
                            currentUser = user,
                            isAuthChecked = true
                        )
                    }
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        currentUser = null,
                        isAuthChecked = true,
                        errorMessage = "تعذر التحقق من جلسة تسجيل الدخول"
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            repository.loginWithEmail(email, password).collect { resource ->
                handleResource(resource)
            }
        }
    }

    fun register(fullName: String, username: String, email: String, password: String) {
        viewModelScope.launch {
            repository.registerUser(fullName, username, email, password).collect { resource ->
                handleResource(resource)
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            repository.resetPassword(email).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update {
                        it.copy(isLoading = true, errorMessage = null, successMessage = null)
                    }
                    is Resource.Success -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "تم إرسال رابط إعادة تعيين كلمة المرور"
                        )
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = resource.message)
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update { AuthUiState(isAuthChecked = true) }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun handleResource(resource: Resource<User>) {
        when (resource) {
            is Resource.Loading -> _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            is Resource.Success -> _uiState.update {
                it.copy(
                    isLoading = false,
                    currentUser = resource.data,
                    isAuthChecked = true
                )
            }
            is Resource.Error -> _uiState.update {
                it.copy(isLoading = false, errorMessage = resource.message)
            }
        }
    }
}
