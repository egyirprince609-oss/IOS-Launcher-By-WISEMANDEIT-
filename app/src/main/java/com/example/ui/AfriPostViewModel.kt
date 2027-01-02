package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AfriPostApplication
import com.example.data.local.AfriPostSettings
import com.example.data.local.AfricaLeadEntity
import com.example.data.local.ConnectedAccountEntity
import com.example.data.local.PostMetricEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.StudioProjectEntity
import com.example.data.model.AppLayoutMode
import com.example.data.model.PhotoFilter
import com.example.data.model.SocialPlatform
import com.example.data.model.StudioAspect
import com.example.social.MediaExporter
import com.example.social.VideoClipMeta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AfriPostViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AfriPostApplication
    private val db = app.database
    val socialBridge = app.socialBridge
    private val prefsStore = app.preferences

    val settings: StateFlow<AfriPostSettings> = prefsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AfriPostSettings())

    val accounts: StateFlow<List<ConnectedAccountEntity>> = db.connectedAccountDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val posts: StateFlow<List<SocialPostEntity>> = db.socialPostDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val metrics: StateFlow<List<PostMetricEntity>> = db.postMetricDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leads: StateFlow<List<AfricaLeadEntity>> = db.africaLeadDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects: StateFlow<List<StudioProjectEntity>> = db.studioProjectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // Draft media handed from Creator Studio directly into the Multi-Social Composer
    private val _composerMediaUri = MutableStateFlow<String>("")
    val composerMediaUri: StateFlow<String> = _composerMediaUri.asStateFlow()

    private val _composerMediaType = MutableStateFlow<String>("TEXT")
    val composerMediaType: StateFlow<String> = _composerMediaType.asStateFlow()

    private val _composerCaption = MutableStateFlow<String>("")
    val composerCaption: StateFlow<String> = _composerCaption.asStateFlow()

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun sendMediaToComposer(uri: Uri, type: String, suggestedCaption: String = "") {
        _composerMediaUri.value = uri.toString()
        _composerMediaType.value = type
        if (suggestedCaption.isNotBlank()) _composerCaption.value = suggestedCaption
    }

    fun updateComposerDraft(caption: String, mediaUri: String, mediaType: String) {
        _composerCaption.value = caption
        _composerMediaUri.value = mediaUri
        _composerMediaType.value = mediaType
    }

    fun clearComposerMedia() {
        _composerMediaUri.value = ""
        _composerMediaType.value = "TEXT"
    }

    // Settings
    fun setLayoutMode(mode: AppLayoutMode) = viewModelScope.launch { prefsStore.setLayoutMode(mode) }
    fun setDarkTheme(dark: Boolean) = viewModelScope.launch { prefsStore.setDarkTheme(dark) }
    fun setBrandTag(tag: String) = viewModelScope.launch { prefsStore.setBrandTag(tag) }
    fun setAutoHashtag(auto: Boolean) = viewModelScope.launch { prefsStore.setAutoHashtag(auto) }

    fun logMerchantPaymentSetupRequest(businessName: String) = viewModelScope.launch {
        val note = "Merchant setup requested for '$businessName'. Payments are ONLY enabled after verified Paystack/Hubtel Ghana MoMo or Google Play Billing server webhooks — never via a hardcoded personal number."
        prefsStore.setPendingBillingNote(note)
        _statusMessage.value = "Saved merchant onboarding request. No payment was processed."
    }

    // Social Accounts
    fun saveAccount(platform: SocialPlatform, handle: String, enabled: Boolean) = viewModelScope.launch {
        db.connectedAccountDao().upsert(
            ConnectedAccountEntity(
                platformId = platform.id,
                handle = handle.trim().ifBlank { "@creator" },
                isEnabledForCrossPost = enabled
            )
        )
        _statusMessage.value = "${platform.displayName} profile saved."
    }

    fun disconnectAccount(platform: SocialPlatform) = viewModelScope.launch {
        db.connectedAccountDao().delete(platform.id)
        _statusMessage.value = "${platform.displayName} disconnected."
    }

    // Cross-Post & Share
    fun publishAndShareToPlatforms(
        title: String,
        caption: String,
        mediaUriString: String,
        mediaType: String,
        selectedPlatforms: List<SocialPlatform>,
        launchChooserNow: Boolean
    ) {
        if (selectedPlatforms.isEmpty()) {
            _statusMessage.value = "Select at least one platform."
            return
        }
        val finalCaption = if (settings.value.autoAppendHashtag && settings.value.defaultBrandTag.isNotBlank() && !caption.contains(settings.value.defaultBrandTag)) {
            "$caption\n\n${settings.value.defaultBrandTag}"
        } else caption

        val parsedUri = mediaUriString.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
        viewModelScope.launch {
            val postId = db.socialPostDao().insert(
                SocialPostEntity(
                    title = title.ifBlank { finalCaption.take(36).ifBlank { "Untitled Post" } },
                    caption = finalCaption,
                    mediaUri = mediaUriString,
                    mediaType = mediaType,
                    platformsCsv = selectedPlatforms.joinToString(",") { it.id },
                    status = "SHARED"
                )
            ).toInt()
            // Initialize real zero-based metric tracking rows for every targeted platform
            selectedPlatforms.forEach { platform ->
                db.postMetricDao().upsert(
                    PostMetricEntity(postId = postId, platformId = platform.id)
                )
            }
            if (launchChooserNow) {
                socialBridge.shareToAllChooser(finalCaption, parsedUri, mediaType)
                _statusMessage.value = "Post saved & caption copied! Share sheet opened."
            } else if (selectedPlatforms.size == 1) {
                socialBridge.shareToPlatform(selectedPlatforms.first(), finalCaption, parsedUri, mediaType)
                _statusMessage.value = "Opening ${selectedPlatforms.first().displayName} (caption copied)."
            } else {
                socialBridge.shareToAllChooser(finalCaption, parsedUri, mediaType)
                _statusMessage.value = "Saved for ${selectedPlatforms.size} platforms. Use direct share buttons below for each app."
            }
        }
    }

    fun deletePost(postId: Int) = viewModelScope.launch {
        db.postMetricDao().deleteForPost(postId)
        db.socialPostDao().deleteById(postId)
    }

    fun updateMetric(metric: PostMetricEntity) = viewModelScope.launch {
        db.postMetricDao().upsert(metric.copy(lastUpdated = System.currentTimeMillis()))
        _statusMessage.value = "Updated metrics for ${SocialPlatform.fromId(metric.platformId).displayName}."
    }

    // Creator Studio
    fun exportAndSaveGraphic(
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
        textColorInt: Int,
        sendToComposer: Boolean
    ) {
        viewModelScope.launch {
            val result = MediaExporter.exportGraphicToGallery(
                context = app,
                imageUri = imageUri,
                bgStartHex = bgStartHex,
                bgEndHex = bgEndHex,
                aspect = aspect,
                filter = filter,
                brightness = brightness,
                contrast = contrast,
                saturation = saturation,
                headlineText = headlineText,
                badgeText = badgeText,
                textColorInt = textColorInt
            )
            if (result.isSuccess) {
                val outUri = result.getOrThrow()
                db.studioProjectDao().insert(
                    StudioProjectEntity(
                        name = headlineText.ifBlank { "Graphic Design" }.take(32),
                        projectType = "GRAPHIC",
                        mediaUri = outUri.toString(),
                        aspectLabel = aspect.label,
                        filterLabel = filter.label,
                        overlayText = headlineText
                    )
                )
                if (sendToComposer) {
                    sendMediaToComposer(outUri, "IMAGE", headlineText)
                }
                _statusMessage.value = "Design exported to Gallery/AfriPostStudio!"
            } else {
                _statusMessage.value = "Export failed: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    suspend fun inspectVideo(uri: Uri): VideoClipMeta = MediaExporter.inspectVideo(app, uri)

    fun saveVideoProject(
        name: String,
        videoUri: Uri,
        filter: PhotoFilter,
        overlayText: String,
        trimSummary: String,
        sendToComposer: Boolean
    ) {
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                videoUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        viewModelScope.launch {
            db.studioProjectDao().insert(
                StudioProjectEntity(
                    name = name.ifBlank { "Video Edit" },
                    projectType = "VIDEO",
                    mediaUri = videoUri.toString(),
                    aspectLabel = "Original",
                    filterLabel = filter.label,
                    overlayText = overlayText,
                    trimSummary = trimSummary
                )
            )
            if (sendToComposer) {
                sendMediaToComposer(videoUri, "VIDEO", overlayText)
            }
            _statusMessage.value = "Video edit draft saved!"
        }
    }

    fun deleteProject(id: Int) = viewModelScope.launch { db.studioProjectDao().deleteById(id) }

    // Africa Lead Finder CRM
    fun saveLead(title: String, country: String, category: String, source: String, contact: String, notes: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            db.africaLeadDao().upsert(
                AfricaLeadEntity(
                    title = title.trim(),
                    country = country,
                    category = category,
                    sourcePlatform = source,
                    urlOrContact = contact.trim(),
                    notes = notes.trim()
                )
            )
            _statusMessage.value = "Lead saved to your Africa Opportunity CRM."
        }
    }

    fun updateLeadStatus(id: Int, status: String) = viewModelScope.launch {
        db.africaLeadDao().updateStatus(id, status)
    }

    fun deleteLead(id: Int) = viewModelScope.launch {
        db.africaLeadDao().deleteById(id)
    }
}
