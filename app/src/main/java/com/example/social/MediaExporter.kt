package com.example.social

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.model.PhotoFilter
import com.example.data.model.StudioAspect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class VideoClipMeta(
    val durationMs: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val mimeType: String = "video/mp4"
)

object MediaExporter {

    fun buildColorMatrix(
        filter: PhotoFilter,
        brightness: Float,
        contrast: Float,
        saturation: Float
    ): ColorMatrix {
        val result = ColorMatrix()
        when (filter) {
            PhotoFilter.ORIGINAL -> Unit
            PhotoFilter.VIVID -> {
                val sat = ColorMatrix().apply { setSaturation(1.45f) }
                result.postConcat(sat)
            }
            PhotoFilter.WARM_CINEMA -> {
                result.postConcat(ColorMatrix(floatArrayOf(
                    1.15f, 0f, 0f, 0f, 18f,
                    0f, 1.02f, 0f, 0f, 6f,
                    0f, 0f, 0.85f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            PhotoFilter.ARCTIC -> {
                result.postConcat(ColorMatrix(floatArrayOf(
                    0.92f, 0f, 0f, 0f, -8f,
                    0f, 1.04f, 0f, 0f, 6f,
                    0f, 0f, 1.2f, 0f, 20f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            PhotoFilter.NOIR -> {
                result.postConcat(ColorMatrix().apply { setSaturation(0f) })
                result.postConcat(contrastMatrix(1.22f))
            }
            PhotoFilter.SUNSET -> {
                result.postConcat(ColorMatrix(floatArrayOf(
                    1.22f, 0f, 0f, 0f, 22f,
                    0f, 0.94f, 0f, 0f, 4f,
                    0f, 0f, 0.88f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            PhotoFilter.EMERALD -> {
                result.postConcat(ColorMatrix(floatArrayOf(
                    0.9f, 0f, 0f, 0f, -8f,
                    0f, 1.18f, 0f, 0f, 12f,
                    0f, 0f, 0.98f, 0f, 4f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            PhotoFilter.FADE -> {
                result.postConcat(contrastMatrix(0.86f))
                result.postConcat(ColorMatrix().apply { setSaturation(0.78f) })
            }
        }
        result.postConcat(ColorMatrix().apply { setSaturation(saturation) })
        result.postConcat(contrastMatrix(contrast))
        val b = brightness * 90f
        result.postConcat(ColorMatrix(floatArrayOf(
            1f, 0f, 0f, 0f, b,
            0f, 1f, 0f, 0f, b,
            0f, 0f, 1f, 0f, b,
            0f, 0f, 0f, 1f, 0f
        )))
        return result
    }

    private fun contrastMatrix(c: Float): ColorMatrix {
        val t = (1f - c) / 2f * 255f
        return ColorMatrix(floatArrayOf(
            c, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c, 0f, t,
            0f, 0f, 0f, 1f, 0f
        ))
    }

    suspend fun exportGraphicToGallery(
        context: Context,
        imageUri: Uri?,
        bgStartHex: Long,
        bgEndHex: Long,
        aspect: StudioAspect,
        filter: PhotoFilter,
        brightness: Float,
        contrast: Float,
        saturation: Float,
        headlineText: String,
        badgeText: String,
        textColorInt: Int
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val w = aspect.widthPx
            val h = aspect.heightPx
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)

            // Gradient background
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    bgStartHex.toInt(), bgEndHex.toInt(), Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

            // Selected photo with live ColorMatrix filter
            if (imageUri != null) {
                context.contentResolver.openInputStream(imageUri)?.use { stream ->
                    val src = BitmapFactory.decodeStream(stream)
                    if (src != null) {
                        val scale = maxOf(w.toFloat() / src.width, h.toFloat() / src.height)
                        val dw = src.width * scale
                        val dh = src.height * scale
                        val left = (w - dw) / 2f
                        val top = (h - dh) / 2f
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                            colorFilter = ColorMatrixColorFilter(
                                buildColorMatrix(filter, brightness, contrast, saturation)
                            )
                        }
                        canvas.drawBitmap(src, null, RectF(left, top, left + dw, top + dh), paint)
                        src.recycle()
                    }
                }
            }

            // Subtle dark bottom scrim for legibility
            if (headlineText.isNotBlank()) {
                val scrim = Paint().apply {
                    shader = LinearGradient(
                        0f, h * 0.55f, 0f, h.toFloat(),
                        Color.TRANSPARENT, Color.argb(195, 6, 10, 22), Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, h * 0.55f, w.toFloat(), h.toFloat(), scrim)
            }

            // Promo Badge
            if (badgeText != "NONE" && badgeText.isNotBlank()) {
                val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") }
                val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#0A1020")
                    textSize = w * 0.042f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val tw = badgeTextPaint.measureText(badgeText)
                val rect = RectF(w * 0.06f, h * 0.06f, w * 0.06f + tw + w * 0.08f, h * 0.06f + w * 0.085f)
                canvas.drawRoundRect(rect, 99f, 99f, badgePaint)
                canvas.drawText(badgeText, rect.left + w * 0.04f, rect.centerY() + w * 0.015f, badgeTextPaint)
            }

            // Headline Text
            if (headlineText.isNotBlank()) {
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textColorInt
                    textSize = w * 0.072f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    setShadowLayer(10f, 0f, 4f, Color.argb(180, 0, 0, 0))
                }
                val lines = wrapText(headlineText, textPaint, w * 0.86f)
                var y = h - (lines.size * w * 0.09f) - h * 0.06f
                lines.forEach { line ->
                    canvas.drawText(line, w * 0.07f, y, textPaint)
                    y += w * 0.088f
                }
            }

            val fileName = "AfriPost_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AfriPostStudio")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val outUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Unable to create MediaStore image entry")
            resolver.openOutputStream(outUri)?.use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 96, out)
            } ?: error("Unable to write PNG output stream")
            bmp.recycle()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(outUri, values, null, null)
            }
            outUri
        }
    }

    suspend fun inspectVideo(context: Context, uri: Uri): VideoClipMeta = withContext(Dispatchers.IO) {
        runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: "video/mp4"
            retriever.release()
            VideoClipMeta(dur, w, h, mime)
        }.getOrDefault(VideoClipMeta())
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                if (current.isNotEmpty()) lines.add(current)
                current = word
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return lines.take(4)
    }

    fun formatDuration(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val min = totalSec / 60L
        val sec = totalSec % 60L
        return String.format(java.util.Locale.getDefault(), "%d:%02d", min, sec)
    }
}
