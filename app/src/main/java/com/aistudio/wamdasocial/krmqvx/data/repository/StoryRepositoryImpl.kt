package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Constants
import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Story
import com.aistudio.wamdasocial.krmqvx.domain.repository.StoryRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL

class StoryRepositoryImpl : StoryRepository {
    private fun firestore(): FirebaseFirestore? = runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    override fun observeStories(): Flow<Resource<List<Story>>> = callbackFlow {
        val db = firestore()
        if (db == null) {
            trySend(Resource.Error("خدمة اللحظات غير متاحة"))
            close()
            return@callbackFlow
        }
        val cutoff = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        val listener = db.collection("moments")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("تعذر تحميل اللحظات"))
                    return@addSnapshotListener
                }
                val stories = snapshot?.documents?.mapNotNull { document ->
                    val createdAt = document.getLong("createdAt") ?: 0L
                    if (createdAt < cutoff) null else Story(
                        id = document.id,
                        userId = document.getString("userId").orEmpty(),
                        username = document.getString("username").orEmpty(),
                        userAvatarUrl = document.getString("userAvatarUrl").orEmpty(),
                        mediaUrl = document.getString("mediaUrl").orEmpty(),
                        createdAt = createdAt,
                        expiresAt = document.getLong("expiresAt") ?: createdAt + 24 * 60 * 60 * 1000L,
                        caption = document.getString("caption").orEmpty(),
                        textOverlay = document.getString("textOverlay").orEmpty(),
                        filter = document.getString("filter") ?: "original",
                        viewersList = (document.get("viewersList") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()
                    )
                }.orEmpty()
                trySend(Resource.Success(stories))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun createStory(story: Story, imageBytes: ByteArray): Resource<Story> {
        val db = firestore() ?: return Resource.Error("خدمة اللحظات غير متاحة")
        return try {
            val mediaUrl = uploadImage(imageBytes) ?: return Resource.Error("تعذر رفع لحظة WAMDA")
            val document = db.collection("stories").document()
            val createdAt = System.currentTimeMillis()
            val created = story.copy(
                id = document.id,
                mediaUrl = mediaUrl,
                createdAt = createdAt,
                expiresAt = createdAt + 24 * 60 * 60 * 1000L
            )
            val momentReference = db.collection("moments").document(document.id)
            val storyData = mapOf(
                "userId" to created.userId,
                "username" to created.username,
                "userAvatarUrl" to created.userAvatarUrl,
                "mediaUrl" to created.mediaUrl,
                "createdAt" to created.createdAt,
                "expiresAt" to created.expiresAt,
                "viewersList" to emptyList<String>()
            )
            val momentData = storyData + mapOf(
                "caption" to created.caption,
                "textOverlay" to created.textOverlay,
                "filter" to created.filter
            )
            db.runBatch { batch ->
                batch.set(document, storyData)
                batch.set(momentReference, momentData)
            }.await()
            Resource.Success(created)
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر نشر اللحظة")
        }
    }

    override suspend fun markViewed(storyId: String, userId: String): Resource<Unit> {
        val db = firestore() ?: return Resource.Error("خدمة اللحظات غير متاحة")
        return try {
            db.collection("stories").document(storyId)
                .update("viewersList", com.google.firebase.firestore.FieldValue.arrayUnion(userId))
                .await()
            db.collection("moments").document(storyId)
                .update("viewersList", com.google.firebase.firestore.FieldValue.arrayUnion(userId)).await()
            Resource.Success(Unit)
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر تحديث اللحظة")
        }
    }

    private suspend fun uploadImage(bytes: ByteArray): String? = withContext(Dispatchers.IO) {
        val cloudName = Constants.CLOUDINARY_CLOUD_NAME.trim()
        val uploadPreset = Constants.CLOUDINARY_UPLOAD_PRESET.trim()
        if (cloudName.isEmpty() || uploadPreset.isEmpty()) {
            throw IllegalStateException("إعداد Cloudinary غير مكتمل: تحقق من Cloud Name و Upload Preset")
        }
        val boundary = "WamdaStory${System.currentTimeMillis()}"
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
                output.writeBytes("c_limit,w_1080,q_auto:good,f_jpg\r\n")
                output.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"wamda-story.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n")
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
}
