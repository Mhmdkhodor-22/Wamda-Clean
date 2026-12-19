package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Story
import com.aistudio.wamdasocial.krmqvx.domain.model.User
import com.aistudio.wamdasocial.krmqvx.domain.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : UserRepository {

    override suspend fun getUser(userId: String): Resource<User> = try {
        val snapshot = firestore.collection("users").document(userId).get().await()
        if (!snapshot.exists()) Resource.Error("المستخدم غير موجود")
        else Resource.Success(snapshot.toObject(User::class.java)?.copy(id = snapshot.id) ?: User(id = userId))
    } catch (error: Exception) {
        Resource.Error(error.message ?: "تعذر تحميل بيانات المستخدم")
    }

    override suspend fun updateUser(user: User): Resource<User> {
        return try {
        if (user.id.isBlank()) return Resource.Error("معرّف المستخدم غير صالح")
        val cleanUsername = user.username.trim().removePrefix("@").lowercase()
        if (cleanUsername.isBlank() || !cleanUsername.matches(Regex("^[a-z0-9._]{3,24}$"))) {
            return Resource.Error("اسم المستخدم غير صالح")
        }
        val matches = firestore.collection("users")
            .whereEqualTo("username", cleanUsername)
            .limit(2)
            .get()
            .await()
        if (matches.documents.any { it.id != user.id }) {
            return Resource.Error("اسم المستخدم مستخدم بالفعل")
        }
        val values = mapOf(
            "id" to user.id,
            "username" to cleanUsername,
            "displayName" to user.displayName.trim(),
            "profileImageUrl" to user.profileImageUrl,
            "bio" to user.bio.trim(),
            "specialty" to user.specialty.trim(),
            "title" to user.specialty.trim(),
            "website" to user.website.trim(),
            "phone" to user.contactNumber.trim(),
            "contactNumber" to user.contactNumber.trim(),
            "isOnline" to user.isOnline,
            "lastSeenAt" to user.lastSeenAt,
            "isPrivate" to user.isPrivate,
            "activityStatus" to user.activityStatus,
            "appNotifications" to user.appNotifications,
            "isDeactivated" to user.isDeactivated
        )
        firestore.collection("users").document(user.id).set(values, SetOptions.merge()).await()
        Resource.Success(user.copy(username = cleanUsername))
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر حفظ بيانات المستخدم")
        }
    }

    override fun observeStories(): Flow<Resource<List<Story>>> = callbackFlow {
        val registration = firestore.collection("stories")
            .whereGreaterThan("expiresAt", System.currentTimeMillis())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "تعذر تحميل القصص"))
                } else {
                    val stories = snapshot?.documents.orEmpty().mapNotNull { doc ->
                        doc.toObject(Story::class.java)?.copy(id = doc.id)
                    }
                    trySend(Resource.Success(stories))
                }
            }
        awaitClose { registration.remove() }
    }
}
