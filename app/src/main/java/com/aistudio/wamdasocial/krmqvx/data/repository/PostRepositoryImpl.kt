package com.aistudio.wamdasocial.krmqvx.data.repository

import com.aistudio.wamdasocial.krmqvx.core.utils.Constants
import com.aistudio.wamdasocial.krmqvx.core.utils.Resource
import com.aistudio.wamdasocial.krmqvx.domain.model.Comment
import com.aistudio.wamdasocial.krmqvx.domain.model.Post
import com.aistudio.wamdasocial.krmqvx.domain.repository.PostRepository
import com.google.firebase.firestore.FieldValue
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

class PostRepositoryImpl : PostRepository {
    private fun firestore(): FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }

    override fun observeFeed(): Flow<Resource<List<Post>>> = callbackFlow {
        val db = firestore()
        if (db == null) {
            trySend(Resource.Error("خدمة المنشورات غير متاحة"))
            close()
            return@callbackFlow
        }

        val listener = db.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("تعذر تحديث المنشورات"))
                    return@addSnapshotListener
                }
                val posts = snapshot?.documents?.mapNotNull { document ->
                    val likedBy = (document.get("likedBy") as? List<*>)
                        ?.mapNotNull { it?.toString() }
                        ?: emptyList()
                    Post(
                        postId = document.id,
                        authorId = document.getString("authorId").orEmpty(),
                        authorName = document.getString("authorName").orEmpty(),
                        authorUsername = document.getString("authorUsername").orEmpty(),
                        authorAvatarUrl = document.getString("authorAvatarUrl").orEmpty(),
                        caption = document.getString("caption").orEmpty(),
                        imageUrl = document.getString("imageUrl").orEmpty(),
                        likesCount = document.getLong("likesCount")?.toInt() ?: likedBy.size,
                        commentsCount = document.getLong("commentsCount")?.toInt() ?: 0,
                        likedBy = likedBy,
                        createdAt = document.getLong("createdAt") ?: 0L,
                        location = document.getString("location").orEmpty(),
                        allowComments = document.getBoolean("allowComments") ?: true,
                        isReel = document.getBoolean("isReel") ?: false,
                        videoUrl = document.getString("videoUrl").orEmpty()
                    )
                }.orEmpty()
                trySend(Resource.Success(posts))
            }

        awaitClose { listener.remove() }
    }

    override suspend fun createPost(post: Post, mediaBytes: ByteArray?, isVideo: Boolean): Resource<Post> {
        val db = firestore() ?: return Resource.Error("خدمة المنشورات غير متاحة")
        return try {
            val imageUrl = if (mediaBytes != null && !isVideo) {
                uploadMedia(mediaBytes, "image")
                    ?: return Resource.Error("تعذر رفع الصورة. تحقق من إعداد Cloudinary")
            } else ""
            val videoUrl = if (mediaBytes != null && isVideo) {
                uploadMedia(mediaBytes, "video")
                    ?: return Resource.Error("تعذر رفع الفيديو. تحقق من إعداد Cloudinary")
            } else ""

            val document = db.collection("posts").document()
            val created = post.copy(
                postId = document.id,
                imageUrl = imageUrl,
                videoUrl = videoUrl,
                createdAt = System.currentTimeMillis()
            )
            document.set(
                mapOf(
                    "postId" to created.postId,
                    "authorId" to created.authorId,
                    "authorName" to created.authorName,
                    "authorUsername" to created.authorUsername,
                    "authorAvatarUrl" to created.authorAvatarUrl,
                    "caption" to created.caption,
                    "imageUrl" to created.imageUrl,
                    "likesCount" to 0,
                    "commentsCount" to 0,
                    "likedBy" to emptyList<String>(),
                    "createdAt" to created.createdAt,
                    "location" to created.location,
                    "allowComments" to created.allowComments,
                    "isReel" to created.isReel,
                    "videoUrl" to created.videoUrl
                )
            ).await()
            Resource.Success(created)
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر نشر الومضة")
        }
    }

    override suspend fun toggleLike(postId: String, userId: String): Resource<Boolean> {
        val db = firestore() ?: return Resource.Error("خدمة الإعجابات غير متاحة")
        return try {
            val liked = db.runTransaction { transaction ->
                val reference = db.collection("posts").document(postId)
                val snapshot = transaction.get(reference)
                val likedBy = (snapshot.get("likedBy") as? List<*>)
                    ?.mapNotNull { it?.toString() }
                    ?.toMutableList()
                    ?: mutableListOf()
                val willLike = !likedBy.contains(userId)
                if (willLike) likedBy.add(userId) else likedBy.remove(userId)
                transaction.update(reference, mapOf(
                    "likedBy" to likedBy,
                    "likesCount" to likedBy.size
                ))
                willLike
            }.await()
            Resource.Success(liked)
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر تحديث الإعجاب")
        }
    }

    override fun observeComments(postId: String): Flow<Resource<List<Comment>>> = callbackFlow {
        val db = firestore()
        if (db == null) {
            trySend(Resource.Error("خدمة التعليقات غير متاحة"))
            close()
            return@callbackFlow
        }

        val listener = db.collection("posts").document(postId).collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("تعذر تحديث التعليقات"))
                    return@addSnapshotListener
                }
                val comments = snapshot?.documents?.map { document ->
                    Comment(
                        commentId = document.id,
                        postId = postId,
                        authorId = document.getString("authorId").orEmpty(),
                        authorName = document.getString("authorName").orEmpty(),
                        authorUsername = document.getString("authorUsername").orEmpty(),
                        authorAvatarUrl = document.getString("authorAvatarUrl").orEmpty(),
                        text = document.getString("text").orEmpty(),
                        createdAt = document.getLong("createdAt") ?: 0L
                    )
                }.orEmpty()
                trySend(Resource.Success(comments))
            }

        awaitClose { listener.remove() }
    }

    override suspend fun addComment(postId: String, comment: Comment): Resource<Comment> {
        val db = firestore() ?: return Resource.Error("خدمة التعليقات غير متاحة")
        return try {
            val postReference = db.collection("posts").document(postId)
            val postSnapshot = postReference.get().await()
            if (postSnapshot.getBoolean("allowComments") == false) {
                return Resource.Error("تعليقات هذا المنشور متوقفة")
            }
            val commentReference = postReference.collection("comments").document()
            val created = comment.copy(
                commentId = commentReference.id,
                postId = postId,
                createdAt = System.currentTimeMillis()
            )
            db.runBatch { batch ->
                batch.set(commentReference, mapOf(
                    "authorId" to created.authorId,
                    "authorName" to created.authorName,
                    "authorUsername" to created.authorUsername,
                    "authorAvatarUrl" to created.authorAvatarUrl,
                    "text" to created.text,
                    "createdAt" to created.createdAt
                ))
                batch.update(postReference, "commentsCount", FieldValue.increment(1))
            }.await()
            Resource.Success(created)
        } catch (error: Exception) {
            Resource.Error(error.message ?: "تعذر إرسال التعليق")
        }
    }

    private suspend fun uploadMedia(bytes: ByteArray, resourceType: String): String? = withContext(Dispatchers.IO) {
        val cloudName = Constants.CLOUDINARY_CLOUD_NAME.trim()
        val uploadPreset = Constants.CLOUDINARY_UPLOAD_PRESET.trim()
        if (cloudName.isEmpty() || uploadPreset.isEmpty()) {
            throw IllegalStateException("إعداد Cloudinary غير مكتمل: تحقق من Cloud Name و Upload Preset")
        }

        val boundary = "WamdaBoundary${System.currentTimeMillis()}"
        val connection = (URL("https://api.cloudinary.com/v1_1/$cloudName/$resourceType/upload").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doInput = true
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }

        try {
            DataOutputStream(connection.outputStream).use { output ->
                output.writeBytes("--$boundary\r\n")
                output.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n")
                output.writeBytes("$uploadPreset\r\n")
                if (resourceType == "video") {
                    output.writeBytes("--$boundary\r\n")
                    output.writeBytes("Content-Disposition: form-data; name=\"eager\"\r\n\r\n")
                    output.writeBytes("c_limit,w_720,q_auto:eco,f_mp4\r\n")
                } else {
                    output.writeBytes("--$boundary\r\n")
                    output.writeBytes("Content-Disposition: form-data; name=\"eager\"\r\n\r\n")
                    output.writeBytes("c_limit,w_1080,q_auto:good,f_jpg\r\n")
                }
                output.writeBytes("--$boundary\r\n")
                val fileName = if (resourceType == "video") "wamda-reel.mp4" else "wamda-post.jpg"
                val contentType = if (resourceType == "video") "video/mp4" else "image/jpeg"
                output.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"$fileName\"\r\n")
                output.writeBytes("Content-Type: $contentType\r\n\r\n")
                output.write(bytes)
                output.writeBytes("\r\n--$boundary--\r\n")
                output.flush()
            }

            val responseCode = connection.responseCode
            val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (responseCode !in 200..299) {
                val cloudinaryMessage = runCatching {
                    JSONObject(response).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty().ifBlank { response.take(500) }
                throw IllegalStateException("Cloudinary HTTP $responseCode: ${cloudinaryMessage.ifBlank { "فشل رفع الملف" }}")
            }
            val json = JSONObject(response)
            val eagerUrl = json.optJSONArray("eager")
                ?.optJSONObject(0)
                ?.optString("secure_url")
                ?.ifBlank { null }
            eagerUrl ?: json.optString("secure_url").ifBlank { null }
                ?: throw IllegalStateException("Cloudinary لم يُرجع رابط الملف بعد نجاح الرفع")
        } finally {
            connection.disconnect()
        }
    }
}
