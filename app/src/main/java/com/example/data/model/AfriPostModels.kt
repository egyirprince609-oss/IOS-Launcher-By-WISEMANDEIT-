package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class SocialPlatform(
    val id: String,
    val displayName: String,
    val shortName: String,
    val packageCandidates: List<String>,
    val accentHex: Long,
    val webUrl: String,
    val apiNote: String
) {
    FACEBOOK(
        id = "facebook",
        displayName = "Facebook",
        shortName = "FB",
        packageCandidates = listOf("com.facebook.katana", "com.facebook.lite"),
        accentHex = 0xFF1877F2,
        webUrl = "https://www.facebook.com/",
        apiNote = "Silent auto-post & live stats need Meta Graph API developer approval."
    ),
    TIKTOK(
        id = "tiktok",
        displayName = "TikTok",
        shortName = "TT",
        packageCandidates = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
        accentHex = 0xFF25F4EE,
        webUrl = "https://www.tiktok.com/",
        apiNote = "Silent auto-post & live stats need TikTok Content Posting API."
    ),
    WHATSAPP(
        id = "whatsapp",
        displayName = "WhatsApp",
        shortName = "WA",
        packageCandidates = listOf("com.whatsapp", "com.whatsapp.w4b"),
        accentHex = 0xFF25D366,
        webUrl = "https://web.whatsapp.com/",
        apiNote = "Direct share sends to WhatsApp; broadcast API needs WhatsApp Business Cloud."
    ),
    TWITTER_X(
        id = "twitter_x",
        displayName = "X (Twitter)",
        shortName = "X",
        packageCandidates = listOf("com.twitter.android"),
        accentHex = 0xFF94A3B8,
        webUrl = "https://x.com/",
        apiNote = "Live views, retweets & replies need paid X API v2 access."
    ),
    INSTAGRAM(
        id = "instagram",
        displayName = "Instagram",
        shortName = "IG",
        packageCandidates = listOf("com.instagram.android"),
        accentHex = 0xFFE1306C,
        webUrl = "https://www.instagram.com/",
        apiNote = "Reels/feed API posting needs Meta Business account + Graph API."
    ),
    YOUTUBE(
        id = "youtube",
        displayName = "YouTube",
        shortName = "YT",
        packageCandidates = listOf("com.google.android.youtube"),
        accentHex = 0xFFFF0000,
        webUrl = "https://studio.youtube.com/",
        apiNote = "Auto-upload & view analytics need YouTube Data API v3 OAuth."
    ),
    LINKEDIN(
        id = "linkedin",
        displayName = "LinkedIn",
        shortName = "IN",
        packageCandidates = listOf("com.linkedin.android"),
        accentHex = 0xFF0A66C2,
        webUrl = "https://www.linkedin.com/",
        apiNote = "Company/profile API posting needs LinkedIn Marketing API."
    ),
    TELEGRAM(
        id = "telegram",
        displayName = "Telegram",
        shortName = "TG",
        packageCandidates = listOf("org.telegram.messenger"),
        accentHex = 0xFF26A5E4,
        webUrl = "https://web.telegram.org/",
        apiNote = "Channel automation works via Telegram Bot API on a secure backend."
    );

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun fromId(id: String): SocialPlatform = entries.find { it.id == id } ?: FACEBOOK
    }
}

enum class StudioAspect(val label: String, val ratio: Float, val widthPx: Int, val heightPx: Int) {
    SQUARE("1:1 Feed", 1f, 1080, 1080),
    VERTICAL("9:16 TikTok/Reels", 9f / 16f, 1080, 1920),
    PORTRAIT("4:5 IG/FB", 4f / 5f, 1080, 1350),
    LANDSCAPE("16:9 YT/X", 16f / 9f, 1280, 720)
}

enum class PhotoFilter(val label: String) {
    ORIGINAL("Original"),
    VIVID("Vivid"),
    WARM_CINEMA("Warm Gold"),
    ARCTIC("Arctic"),
    NOIR("B&W Noir"),
    SUNSET("Sunset"),
    EMERALD("Emerald"),
    FADE("Soft Fade")
}

enum class AppLayoutMode(val label: String) {
    AUTO("Auto (Screen Size)"),
    PHONE("Compact Phone"),
    DESKTOP("Desktop / Wide Mode")
}

object AfricaMarkets {
    val countries = listOf(
        "Ghana", "Nigeria", "Kenya", "South Africa",
        "Egypt", "Rwanda", "Tanzania", "Senegal", "Uganda", "Morocco", "All Africa"
    )
    val serviceCategories = listOf(
        "Video Editing",
        "Social Media Videos",
        "Video Website / Portfolio",
        "Graphic Design & Flyers",
        "Product Photoshoot",
        "TikTok & Reels Ads"
    )
    val quickBadges = listOf(
        "NONE", "NEW DROP", "LIMITED OFFER", "ORDER NOW", "TRENDING", "50% OFF", "BOOK TODAY"
    )
    val studioBgPalettes = listOf(
        0xFF0A152B to 0xFF1E3A5F,
        0xFF2B1320 to 0xFF9F1239,
        0xFF1F1606 to 0xFFB45309,
        0xFF052E16 to 0xFF047857,
        0xFF1E1B4B to 0xFF4F46E5,
        0xFF18181B to 0xFF3F3F46
    )
}
