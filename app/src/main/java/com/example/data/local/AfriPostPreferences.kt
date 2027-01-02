package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLayoutMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.afriPostDataStore: DataStore<Preferences> by preferencesDataStore(name = "afripost_settings")

data class AfriPostSettings(
    val layoutMode: AppLayoutMode = AppLayoutMode.AUTO,
    val darkTheme: Boolean = true,
    val defaultBrandTag: String = "#AfriPostStudio",
    val autoAppendHashtag: Boolean = false,
    val premiumDesktopUnlocked: Boolean = false, // Only toggled by verified merchant backend
    val pendingBillingNote: String = ""
)

class AfriPostPreferences(private val context: Context) {
    private object Keys {
        val LAYOUT_MODE = stringPreferencesKey("layout_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val BRAND_TAG = stringPreferencesKey("brand_tag")
        val AUTO_HASHTAG = booleanPreferencesKey("auto_hashtag")
        val PENDING_BILLING = stringPreferencesKey("pending_billing")
    }

    val settingsFlow: Flow<AfriPostSettings> = context.afriPostDataStore.data.map { p ->
        AfriPostSettings(
            layoutMode = runCatching { AppLayoutMode.valueOf(p[Keys.LAYOUT_MODE] ?: "AUTO") }.getOrDefault(AppLayoutMode.AUTO),
            darkTheme = p[Keys.DARK_THEME] ?: true,
            defaultBrandTag = p[Keys.BRAND_TAG] ?: "#AfriPostStudio",
            autoAppendHashtag = p[Keys.AUTO_HASHTAG] ?: false,
            pendingBillingNote = p[Keys.PENDING_BILLING] ?: ""
        )
    }

    suspend fun setLayoutMode(mode: AppLayoutMode) = context.afriPostDataStore.edit { it[Keys.LAYOUT_MODE] = mode.name }
    suspend fun setDarkTheme(dark: Boolean) = context.afriPostDataStore.edit { it[Keys.DARK_THEME] = dark }
    suspend fun setBrandTag(tag: String) = context.afriPostDataStore.edit { it[Keys.BRAND_TAG] = tag }
    suspend fun setAutoHashtag(auto: Boolean) = context.afriPostDataStore.edit { it[Keys.AUTO_HASHTAG] = auto }
    suspend fun setPendingBillingNote(note: String) = context.afriPostDataStore.edit { it[Keys.PENDING_BILLING] = note }
}
