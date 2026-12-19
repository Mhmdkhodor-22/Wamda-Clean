package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.aistudio.wamdasocial.krmqvx.core.utils.Constants
import kotlinx.coroutines.Dispatchers
import android.net.Uri
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.net.UnknownHostException
import java.io.BufferedReader
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.withContext
import org.json.JSONObject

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
                                if (snapshot.getBoolean("isDeactivated") == true) {
                                    auth.signOut()
                                    trySend(null)
                                    return@addOnSuccessListener
                                }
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
                                        ?: snapshot.getString("bio").orEmpty(),
                                    specialty = fireUser?.specialty?.ifBlank { null }
                                        ?: snapshot.getString("title").orEmpty(),
                                    website = fireUser?.website.orEmpty(),
                                    contactNumber = fireUser?.contactNumber?.ifBlank { null }
                                        ?: snapshot.getString("phone").orEmpty(),
                                    isOnline = fireUser?.isOnline ?: false,
                                    lastSeenAt = fireUser?.lastSeenAt ?: 0L,
                                    isPrivate = snapshot.getBoolean("isPrivate") ?: false,
                                    activityStatus = snapshot.getBoolean("activityStatus") ?: true,
                                    appNotifications = snapshot.getBoolean("appNotifications") ?: true,
                                    isDeactivated = snapshot.getBoolean("isDeactivated") ?: false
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

    override suspend fun updateProfileImage(imageBytes: ByteArray): Resource<User> {
        return try {
            val firebaseAuth = getFirebaseAuth()
                ?: return Resource.Error("خدمة الحساب غير متاحة")
            val firestore = getFirestore()
                ?: return Resource.Error("خدمة الملف الشخصي غير متاحة")
            val uid = firebaseAuth.currentUser?.uid
                ?: return Resource.Error("يرجى تسجيل الدخول مرة أخرى")
            val imageUrl = uploadAvatar(imageBytes)
                ?: return Resource.Error("تعذر رفع صورة الحساب")

            firebaseAuth.currentUser?.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setPhotoUri(Uri.parse(imageUrl))
                    .build()
            )?.await()
            firestore.collection("users").document(uid)
                .set(mapOf("id" to uid, "profileImageUrl" to imageUrl), com.google.firebase.firestore.SetOptions.merge()).await()

            fetchUser(uid).copy(profileImageUrl = imageUrl).let { Resource.Success(it) }
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر تحديث صورة الحساب")
        }
    }

    override suspend fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        specialty: String,
        website: String,
        contactNumber: String
    ): Resource<User> {
        return try {
            val firebaseAuth = getFirebaseAuth()
                ?: return Resource.Error("خدمة الحساب غير متاحة")
            val firestore = getFirestore()
                ?: return Resource.Error("خدمة الملف الشخصي غير متاحة")
            val uid = firebaseAuth.currentUser?.uid
                ?: return Resource.Error("يرجى تسجيل الدخول مرة أخرى")
            val cleanUsername = username.trim().removePrefix("@").lowercase()
            if (cleanUsername.isBlank() || !cleanUsername.matches(Regex("^[a-z0-9._]{3,24}$"))) {
                return Resource.Error("اسم المستخدم يجب أن يكون 3-24 حرفاً ويحتوي أحرفاً أو أرقاماً أو . أو _ فقط")
            }
            val conflicts = firestore.collection("users")
                .whereEqualTo("username", cleanUsername)
                .limit(2)
                .get()
                .await()
            if (conflicts.documents.any { it.id != uid }) {
                return Resource.Error("اسم المستخدم مستخدم بالفعل")
            }
            val updates = mapOf(
                "id" to uid,
                "displayName" to displayName.trim(),
                "username" to cleanUsername,
                "bio" to bio.trim(),
                "specialty" to specialty.trim(),
                "title" to specialty.trim(),
                "website" to website.trim(),
                "phone" to contactNumber.trim(),
                "contactNumber" to contactNumber.trim()
            )
            firestore.collection("users").document(uid).set(updates, com.google.firebase.firestore.SetOptions.merge()).await()
            firebaseAuth.currentUser?.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build()
            )?.await()
            Resource.Success(fetchUser(uid).copy(specialty = specialty.trim(), website = website.trim(), contactNumber = contactNumber.trim()))
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر حفظ الملف الشخصي")
        }
    }

    private suspend fun uploadAvatar(bytes: ByteArray): String? = withContext(Dispatchers.IO) {
        val cloudName = Constants.CLOUDINARY_CLOUD_NAME.trim()
        val uploadPreset = Constants.CLOUDINARY_UPLOAD_PRESET.trim()
        if (cloudName.isEmpty() || uploadPreset.isEmpty()) {
            throw IllegalStateException("إعداد Cloudinary غير مكتمل: تحقق من Cloud Name و Upload Preset")
        }
        val boundary = "WamdaAvatar${System.currentTimeMillis()}"
        val connection = (URL("https://api.cloudinary.com/v1_1/$cloudName/image/upload").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        try {
            DataOutputStream(connection.outputStream).use { output ->
                output.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"upload_preset\"\r\n\r\n$uploadPreset\r\n")
                output.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"eager\"\r\n\r\n")
                output.writeBytes("c_fill,w_400,h_400,g_face,q_auto:good,f_jpg\r\n")
                output.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"wamda-avatar.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n")
                output.write(bytes)
                output.writeBytes("\r\n--$boundary--\r\n")
                output.flush()
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (code !in 200..299) {
                val cloudinaryMessage = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty().ifBlank { body.take(500) }
                throw IllegalStateException("Cloudinary HTTP $code: ${cloudinaryMessage.ifBlank { "فشل رفع الملف" }}")
            } else {
                val json = JSONObject(body)
                json.optJSONArray("eager")
                    ?.optJSONObject(0)
                    ?.optString("secure_url")
                    ?.ifBlank { null }
                    ?: json.optString("secure_url").ifBlank { null }
                    ?: throw IllegalStateException("Cloudinary لم يُرجع رابط الملف بعد نجاح الرفع")
            }
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun fetchUser(uid: String): User {
        val firestore = getFirestore()
            ?: throw IllegalStateException("Firebase Firestore غير جاهز")
        val snapshot = firestore.collection("users").document(uid).get().await()
        if (snapshot.getBoolean("isDeactivated") == true) {
            getFirebaseAuth()?.signOut()
            throw IllegalStateException("هذا الحساب معطل مؤقتاً")
        }
        return snapshot.toObject(User::class.java)?.copy(id = uid) ?: User(id = uid)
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
