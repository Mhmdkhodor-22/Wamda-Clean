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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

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

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            try {
                val auth = FirebaseAuth.getInstance()
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                val firebaseUser = result.user
                    ?: throw IllegalStateException("تعذر تحديد حساب Google")
                val uid = firebaseUser.uid
                val firestore = FirebaseFirestore.getInstance()
                val userRef = firestore.collection("users").document(uid)
                val snapshot = userRef.get().await()

                val email = firebaseUser.email.orEmpty()
                val username = snapshot.getString("username")
                    ?: email.substringBefore('@').lowercase().replace(Regex("[^a-z0-9._]"), "")
                        .ifBlank { "wamda${uid.take(6)}" }
                val displayName = snapshot.getString("displayName")
                    ?: firebaseUser.displayName?.ifBlank { null }
                    ?: username
                val photoUrl = snapshot.getString("profileImageUrl")
                    ?: firebaseUser.photoUrl?.toString().orEmpty()

                if (!snapshot.exists()) {
                    userRef.set(
                        mapOf(
                            "id" to uid,
                            "name" to displayName,
                            "displayName" to displayName,
                            "username" to username,
                            "email" to email,
                            "photoUrl" to firebaseUser.photoUrl?.toString().orEmpty(),
                            "profileImageUrl" to firebaseUser.photoUrl?.toString().orEmpty(),
                            "bio" to "",
                            "createdAt" to System.currentTimeMillis()
                        )
                    ).await()
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentUser = User(
                            id = uid,
                            username = username,
                            displayName = displayName,
                            profileImageUrl = photoUrl,
                            bio = snapshot.getString("bio").orEmpty()
                        ),
                        isAuthChecked = true,
                        errorMessage = null
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "تعذر تسجيل الدخول باستخدام Google. تحقق من إعدادات الحساب وحاول مرة أخرى"
                    )
                }
            }
        }
    }

    fun setGoogleSignInError(message: String) {
        _uiState.update {
            it.copy(isLoading = false, errorMessage = message)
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
