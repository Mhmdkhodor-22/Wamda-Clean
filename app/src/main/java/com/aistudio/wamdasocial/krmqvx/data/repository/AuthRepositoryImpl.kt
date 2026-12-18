package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.net.UnknownHostException

class AuthRepositoryImpl : AuthRepository {
    override fun loginWithEmail(email: String, password: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading)
        try {
            val firebaseAuth = getFirebaseAuth()
                ?: throw IllegalStateException("Firebase Auth غير جاهز")
            val credential = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
            val uid = credential.user?.uid
                ?: throw IllegalStateException("تعذر تحديد حساب المستخدم")
            emit(Resource.Success(fetchUser(uid)))
        } catch (error: Exception) {
            emit(Resource.Error(mapAuthError(error)))
        }
    }

    override fun registerUser(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): Flow<Resource<User>> = flow {
        emit(Resource.Loading)
        val normalizedUsername = username.trim().lowercase()
        try {
            val firebaseAuth = getFirebaseAuth()
                ?: throw IllegalStateException("Firebase Auth غير جاهز")
            val firestore = getFirestore()
                ?: throw IllegalStateException("Firebase Firestore غير جاهز")
            val existing = firestore.collection("users")
                .whereEqualTo("username", normalizedUsername)
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) {
                emit(Resource.Error("اسم المستخدم مستخدم بالفعل"))
                return@flow
            }

            val result = firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).await()
            val uid = result.user?.uid
            if (uid == null) {
                emit(Resource.Error("تعذر إنشاء الحساب"))
                return@flow
            }

            val user = User(
                id = uid,
                username = normalizedUsername,
                displayName = fullName.trim()
            )
            try {
                firestore.collection("users").document(uid).set(
                    mapOf(
                        "id" to user.id,
                        "username" to user.username,
                        "displayName" to user.displayName,
                        "profileImageUrl" to "",
                        "bio" to ""
                    )
                ).await()
                emit(Resource.Success(user))
            } catch (error: Exception) {
                result.user?.delete()?.await()
                emit(Resource.Error("تعذر حفظ بيانات الملف الشخصي. حاول مرة أخرى"))
            }
        } catch (error: Exception) {
            emit(Resource.Error(mapAuthError(error)))
        }
    }

    override fun resetPassword(email: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val firebaseAuth = getFirebaseAuth()
                ?: throw IllegalStateException("Firebase Auth غير جاهز")
            firebaseAuth.sendPasswordResetEmail(email.trim()).await()
            emit(Resource.Success(Unit))
        } catch (error: Exception) {
            emit(Resource.Error(mapAuthError(error)))
        }
    }

    override fun getCurrentUser(): Flow<User?> = callbackFlow {
        try {
            val firebaseAuth = getFirebaseAuth()
            val firestore = getFirestore()
            if (firebaseAuth == null || firestore == null) {
                trySend(null)
                close()
                return@callbackFlow
            }

            val authListener = FirebaseAuth.AuthStateListener { auth ->
                val firebaseUser = auth.currentUser
                val uid = firebaseUser?.uid
                if (uid == null) {
                    trySend(null)
                } else {
                    val emailPrefix = firebaseUser.email
                        ?.substringBefore('@')
                        ?.ifBlank { "wamda" }
                        ?: "wamda"
                    val fallbackName = firebaseUser.displayName
                        ?.ifBlank { null }
                        ?: emailPrefix
                    val fallback = User(
                        id = uid,
                        username = emailPrefix,
                        displayName = fallbackName,
                        profileImageUrl = firebaseUser.photoUrl?.toString().orEmpty()
                    )
                    trySend(fallback)

                    try {
                        val document = firestore.collection("users").document(uid)
                        document.get()
                            .addOnSuccessListener { snapshot ->
                                val fireUser = snapshot.toObject(User::class.java)
                                val fullName = fireUser?.displayName
                                    ?.ifBlank { null }
                                    ?: snapshot.getString("fullName")
                                        ?.ifBlank { null }
                                    ?: fallback.displayName
                                val username = fireUser?.username
                                    ?.ifBlank { null }
                                    ?: snapshot.getString("username")
                                        ?.ifBlank { null }
                                    ?: emailPrefix
                                val avatar = fireUser?.profileImageUrl
                                    ?.ifBlank { null }
                                    ?: snapshot.getString("profileImageUrl")
                                        ?.ifBlank { null }
                                    ?: fallback.profileImageUrl
                                val user = fallback.copy(
                                    displayName = fullName,
                                    username = username,
                                    profileImageUrl = avatar,
                                    bio = fireUser?.bio?.ifBlank { null }
                                        ?: snapshot.getString("bio").orEmpty()
                                )

                                if (!snapshot.exists()) {
                                    document.set(mapOf(
                                        "id" to uid,
                                        "username" to user.username,
                                        "displayName" to user.displayName,
                                        "profileImageUrl" to user.profileImageUrl,
                                        "bio" to user.bio
                                    ))
                                }
                                trySend(user)
                            }
                            .addOnFailureListener {
                                trySend(fallback)
                            }
                    } catch (_: Exception) {
                        trySend(fallback)
                    }
                }
            }
            firebaseAuth.addAuthStateListener(authListener)
            awaitClose { firebaseAuth.removeAuthStateListener(authListener) }
        } catch (error: Exception) {
            trySend(null)
            close(error)
        }
    }

    override suspend fun logout() {
        getFirebaseAuth()?.signOut()
    }

    private suspend fun fetchUser(uid: String): User {
        val firestore = getFirestore()
            ?: throw IllegalStateException("Firebase Firestore غير جاهز")
        val snapshot = firestore.collection("users").document(uid).get().await()
        return snapshot.toObject(User::class.java) ?: User(id = uid)
    }

    private fun getFirebaseAuth(): FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    private fun getFirestore(): FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }

    private fun mapAuthError(error: Exception): String = when (error) {
        is FirebaseAuthWeakPasswordException -> "كلمة المرور ضعيفة جدًا. استخدم 6 أحرف على الأقل"
        is FirebaseAuthUserCollisionException -> "هذا البريد الإلكتروني مسجل بالفعل"
        is FirebaseAuthInvalidCredentialsException ->
            "البريد الإلكتروني أو كلمة المرور غير صحيحة"
        is FirebaseAuthInvalidUserException -> "لا يوجد حساب مرتبط بهذا البريد الإلكتروني"
        is UnknownHostException -> "تحقق من اتصالك بالإنترنت وحاول مرة أخرى"
        else -> when {
            error.message?.contains("password is invalid", ignoreCase = true) == true ->
                "البريد الإلكتروني أو كلمة المرور غير صحيحة"
            error.message?.contains("network", ignoreCase = true) == true ->
                "تعذر الاتصال بالإنترنت"
            else -> "حدث خطأ غير متوقع. يرجى المحاولة مرة أخرى"
        }
    }
}
