package com.example.social

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.SocialPlatform
import java.net.URLEncoder

class SocialBridge(private val context: Context) {

    fun findInstalledPackage(platform: SocialPlatform): String? {
        val pm = context.packageManager
        return platform.packageCandidates.firstOrNull { pkg ->
            pm.getLaunchIntentForPackage(pkg) != null
        }
    }

    fun isInstalled(platform: SocialPlatform): Boolean = findInstalledPackage(platform) != null

    fun copyCaptionToClipboard(caption: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText("Post Caption", caption))
    }

    fun shareToPlatform(
        platform: SocialPlatform,
        caption: String,
        mediaUri: Uri?,
        mediaType: String
    ): Boolean {
        copyCaptionToClipboard(caption)
        val mime = when (mediaType) {
            "IMAGE" -> "image/*"
            "VIDEO" -> "video/*"
            else -> "text/plain"
        }
        val pkg = findInstalledPackage(platform)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_TEXT, caption)
            if (mediaUri != null && mediaType != "TEXT") {
                putExtra(Intent.EXTRA_STREAM, mediaUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (pkg != null) setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            val target = if (pkg != null) sendIntent else Intent.createChooser(sendIntent, "Share to ${platform.displayName}").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(target)
            true
        }.getOrDefault(false)
    }

    fun shareToAllChooser(caption: String, mediaUri: Uri?, mediaType: String): Boolean {
        copyCaptionToClipboard(caption)
        val mime = when (mediaType) {
            "IMAGE" -> "image/*"
            "VIDEO" -> "video/*"
            else -> "text/plain"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_TEXT, caption)
            if (mediaUri != null && mediaType != "TEXT") {
                putExtra(Intent.EXTRA_STREAM, mediaUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        return runCatching {
            context.startActivity(
                Intent.createChooser(intent, "Share Post Everywhere").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        }.getOrDefault(false)
    }

    fun openPlatformWebOrApp(platform: SocialPlatform) {
        val pkg = findInstalledPackage(platform)
        val intent = if (pkg != null) {
            context.packageManager.getLaunchIntentForPackage(pkg)
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse(platform.webUrl))
        }
        intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let { runCatching { context.startActivity(it) } }
    }

    fun openWebSearch(query: String, source: String) {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = when (source) {
            "X (Twitter)" -> "https://x.com/search?q=$encoded&f=live"
            "TikTok" -> "https://www.tiktok.com/search?q=$encoded"
            "Facebook" -> "https://www.facebook.com/search/posts/?q=$encoded"
            "YouTube" -> "https://www.youtube.com/results?search_query=$encoded"
            "LinkedIn" -> "https://www.linkedin.com/search/results/content/?keywords=$encoded"
            else -> "https://www.google.com/search?q=$encoded"
        }
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
