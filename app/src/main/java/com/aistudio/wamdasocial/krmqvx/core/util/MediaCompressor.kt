package com.aistudio.wamdasocial.krmqvx.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Typeface
import java.io.ByteArrayOutputStream
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.graphics.ImageDecoder
import android.os.Build
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MediaCompressor {
    data class ReelValidation(val isValid: Boolean, val errorMessage: String? = null)

    suspend fun compressImage(context: Context, uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val softwareBitmap: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                }.getOrNull()
            } else null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return@withContext null
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 1440)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = softwareBitmap?.let { source ->
                val longest = maxOf(source.width, source.height)
                if (longest <= 1440) source
                else Bitmap.createScaledBitmap(
                    source,
                    if (source.width >= source.height) 1440 else (source.width * 1440f / source.height).toInt().coerceAtLeast(1),
                    if (source.height >= source.width) 1440 else (source.height * 1440f / source.width).toInt().coerceAtLeast(1),
                    true
                ).also { if (it !== source) source.recycle() }
            } ?: context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext null

            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val rotated = applyExifOrientation(decoded, orientation)
            if (rotated !== decoded) decoded.recycle()

            val file = File(context.cacheDir, "wamda_image_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { output ->
                rotated.compress(Bitmap.CompressFormat.JPEG, 90, output)
            }
            if (rotated !== decoded) rotated.recycle()
            else rotated.recycle()
            file.takeIf { it.length() > 0 }
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun compressBitmap(context: Context, bitmap: Bitmap): File? = withContext(Dispatchers.IO) {
        try {
            val longestSide = maxOf(bitmap.width, bitmap.height)
            val scale = if (longestSide > 1440) 1440f / longestSide else 1f
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else bitmap

            val file = File(context.cacheDir, "wamda_camera_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { output ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, output)
            }
            if (scaled !== bitmap) scaled.recycle()
            file.takeIf { it.length() > 0 }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun readBytesLimited(context: Context, uri: Uri, maxBytes: Long): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val output = ByteArrayOutputStream()
            context.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > maxBytes) return@withContext null
                    output.write(buffer, 0, count)
                }
            } ?: return@withContext null
            output.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun copyRawStream(context: Context, uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val file = File(context.cacheDir, "wamda_raw_${System.currentTimeMillis()}")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            } ?: return@withContext null
            file.takeIf { it.length() > 0 }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun validateReel(context: Context, uri: Uri): ReelValidation = withContext(Dispatchers.IO) {
        val size = context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (index >= 0 && cursor.moveToFirst()) cursor.getLong(index) else -1L
        } ?: -1L
        if (size > 30L * 1024 * 1024) {
            return@withContext ReelValidation(false, "حجم الريلز أكبر من 30 ميجابايت")
        }

        val retriever = MediaMetadataRetriever()
        val durationMillis = try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
        if ((durationMillis ?: 0L) > 60_000L) {
            ReelValidation(false, "الحد الأقصى لمدة الريلز 60 ثانية لتسريع النشر")
        } else {
            ReelValidation(true)
        }
    }

    suspend fun renderStoryEdits(
        sourceBytes: ByteArray,
        filter: String,
        overlayText: String,
        sticker: String,
        textX: Float = 0.5f,
        textY: Float = 0.72f,
        stickerX: Float = 0.5f,
        stickerY: Float = 0.48f,
        textColor: Int = Color.WHITE,
        textBackground: Boolean = false
    ): ByteArray? = withContext(Dispatchers.Default) {
        try {
            val source = BitmapFactory.decodeByteArray(sourceBytes, 0, sourceBytes.size)
                ?: return@withContext null
            val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)
            val matrix = when (filter) {
                "warm" -> ColorMatrix(floatArrayOf(
                    1.08f, 0f, 0f, 0f, 8f, 0f, 1.02f, 0f, 0f, 2f,
                    0f, 0f, 0.90f, 0f, -4f, 0f, 0f, 0f, 1f, 0f
                ))
                "cool" -> ColorMatrix(floatArrayOf(
                    0.92f, 0f, 0f, 0f, -2f, 0f, 1.00f, 0f, 0f, 1f,
                    0f, 0f, 1.10f, 0f, 8f, 0f, 0f, 0f, 1f, 0f
                ))
                "vivid" -> ColorMatrix().apply { setSaturation(1.35f) }
                else -> ColorMatrix()
            }
            val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(matrix)
            }
            canvas.drawBitmap(source, 0f, 0f, imagePaint)
            if (overlayText.isNotBlank()) {
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textColor
                    textSize = (source.width * 0.075f).coerceIn(28f, 96f)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    setShadowLayer(5f, 2f, 2f, Color.BLACK)
                    textAlign = Paint.Align.CENTER
                }
                if (textBackground) {
                    val bounds = android.graphics.Rect()
                    textPaint.getTextBounds(overlayText.take(120), 0, overlayText.take(120).length, bounds)
                    val left = source.width * textX - bounds.width() / 2f - 24f
                    val top = source.height * textY + bounds.top - 16f
                    val right = source.width * textX + bounds.width() / 2f + 24f
                    val bottom = source.height * textY + bounds.bottom + 16f
                    canvas.drawRoundRect(left, top, right, bottom, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; alpha = 155 })
                }
                canvas.drawText(overlayText.take(120), source.width * textX, source.height * textY, textPaint)
            }
            if (sticker.isNotBlank()) {
                val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = (source.width * 0.13f).coerceIn(48f, 160f)
                    textAlign = Paint.Align.CENTER
                    setShadowLayer(6f, 2f, 3f, Color.BLACK)
                }
                canvas.drawText(sticker, source.width * stickerX, source.height * stickerY, stickerPaint)
            }
            source.recycle()
            ByteArrayOutputStream().use { stream ->
                output.compress(Bitmap.CompressFormat.JPEG, 92, stream)
                output.recycle()
                stream.toByteArray()
            }
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }
    }

    fun delete(file: File?) {
        runCatching { file?.takeIf { it.exists() }?.delete() }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxSide: Int): Int {
        var sampleSize = 1
        var longest = maxOf(width, height)
        while (longest / sampleSize / 2 >= maxSide) sampleSize *= 2
        return sampleSize
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
