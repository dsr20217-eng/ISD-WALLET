package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ContentFeedSourceEntity
import com.example.data.MediaAssetEntity
import com.example.data.MediaFeedClient
import com.example.domain.ContentArticleItem
import com.example.domain.ContentFeedSource
import com.example.domain.DirectoryEntrySummary
import com.example.domain.MediaAssetItem
import com.example.domain.MediaAssetKind
import com.example.domain.MediaProductionCatalog
import com.example.domain.PlayerLiveTelemetry
import com.example.domain.UsdMetadataValidator
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class StreamFormState(
    val isOpen: Boolean = false,
    val title: String = "",
    val uri: String = "",
    val isAudioOnly: Boolean = false,
    val isLiveStream: Boolean = true,
    val errorText: String? = null
)

data class FeedSourceFormState(
    val isOpen: Boolean = false,
    val name: String = "",
    val feedUrl: String = "",
    val category: String = "Crypto & Markets",
    val errorText: String? = null
)

data class MediaStudioUiState(
    val mediaAssets: List<MediaAssetItem> = emptyList(),
    val feedSources: List<ContentFeedSource> = emptyList(),
    val articles: List<ContentArticleItem> = emptyList(),
    val activeStream: MediaAssetItem? = null,
    val telemetry: PlayerLiveTelemetry = PlayerLiveTelemetry(),
    val selectedCategory: String = "ALL",
    val searchQuery: String = "",
    val isFeedsLoading: Boolean = false,
    val isLiveContentAutoSync: Boolean = true,
    val lastFeedSyncMillis: Long = 0L,
    val inspectedAsset: MediaAssetItem? = null,
    val inspectedDirectoryChildren: Map<String, List<DirectoryEntrySummary>> = emptyMap(),
    val selectedArticle: ContentArticleItem? = null,
    val streamForm: StreamFormState = StreamFormState(),
    val feedForm: FeedSourceFormState = FeedSourceFormState(),
    val statusMessage: String? = null
) {
    val availableCategories: List<String>
        get() = listOf("ALL") + feedSources.map { it.category }.distinct().sorted()

    val filteredArticles: List<ContentArticleItem>
        get() {
            val q = searchQuery.trim().lowercase()
            return articles.filter { item ->
                val matchesCat = selectedCategory == "ALL" || item.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.summary.lowercase().contains(q) ||
                    item.sourceName.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }

    val playableAssets: List<MediaAssetItem>
        get() = mediaAssets.filter {
            it.mediaKind == MediaAssetKind.VIDEO_STREAM ||
                it.mediaKind == MediaAssetKind.AUDIO_STREAM ||
                it.mediaKind == MediaAssetKind.LOCAL_VIDEO ||
                it.mediaKind == MediaAssetKind.LOCAL_AUDIO
        }

    val vaultAssets: List<MediaAssetItem>
        get() = mediaAssets.filter {
            it.mediaKind == MediaAssetKind.IMAGE ||
                it.mediaKind == MediaAssetKind.LOCAL_VIDEO ||
                it.mediaKind == MediaAssetKind.LOCAL_AUDIO ||
                it.mediaKind == MediaAssetKind.DOCUMENT ||
                it.mediaKind == MediaAssetKind.DIRECTORY_TREE
        }
}

private data class LocalMediaState(
    val articles: List<ContentArticleItem> = emptyList(),
    val activeStream: MediaAssetItem? = null,
    val telemetry: PlayerLiveTelemetry = PlayerLiveTelemetry(),
    val selectedCategory: String = "ALL",
    val searchQuery: String = "",
    val isFeedsLoading: Boolean = false,
    val isLiveContentAutoSync: Boolean = true,
    val lastFeedSyncMillis: Long = 0L,
    val inspectedAsset: MediaAssetItem? = null,
    val inspectedDirectoryChildren: Map<String, List<DirectoryEntrySummary>> = emptyMap(),
    val selectedArticle: ContentArticleItem? = null,
    val streamForm: StreamFormState = StreamFormState(),
    val feedForm: FeedSourceFormState = FeedSourceFormState(),
    val statusMessage: String? = null
)

class MediaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val mediaDao = db.mediaAssetDao()
    private val feedDao = db.contentFeedSourceDao()
    private val localState = MutableStateFlow(LocalMediaState())

    val uiState: StateFlow<MediaStudioUiState>

    init {
        val assetsFlow = mediaDao.observeAll().map { rows -> rows.map { it.toDomain() } }
        val sourcesFlow = feedDao.observeAll().map { rows -> rows.map { it.toDomain() } }

        uiState = combine(assetsFlow, sourcesFlow, localState) { assets, sources, local ->
            val currentStream = local.activeStream ?: assets.firstOrNull {
                it.mediaKind == MediaAssetKind.VIDEO_STREAM || it.mediaKind == MediaAssetKind.AUDIO_STREAM
            }
            MediaStudioUiState(
                mediaAssets = assets,
                feedSources = sources,
                articles = local.articles,
                activeStream = currentStream,
                telemetry = local.telemetry,
                selectedCategory = local.selectedCategory,
                searchQuery = local.searchQuery,
                isFeedsLoading = local.isFeedsLoading,
                isLiveContentAutoSync = local.isLiveContentAutoSync,
                lastFeedSyncMillis = local.lastFeedSyncMillis,
                inspectedAsset = local.inspectedAsset,
                inspectedDirectoryChildren = local.inspectedDirectoryChildren,
                selectedArticle = local.selectedArticle,
                streamForm = local.streamForm,
                feedForm = local.feedForm,
                statusMessage = local.statusMessage
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MediaStudioUiState()
        )

        viewModelScope.launch {
            seedMediaDefaults()
            startLiveContentFeedLoop()
        }
    }

    private suspend fun seedMediaDefaults() {
        val existingUris = mediaDao.getAllUris().toSet()
        val missingStreams = MediaProductionCatalog.defaultStreams
            .filter { it.uri !in existingUris }
            .map { stream ->
                MediaAssetEntity(
                    title = stream.title,
                    mediaKind = stream.mediaKind.name,
                    uri = stream.uri,
                    mimeType = stream.mimeType,
                    sourceLabel = stream.sourceLabel,
                    sizeOrDurationText = stream.sizeOrDurationText,
                    sha256Digest = "",
                    isLiveStream = stream.isLiveStream,
                    addedAtMillis = stream.addedAtMillis
                )
            }
        if (missingStreams.isNotEmpty()) {
            mediaDao.insertAll(missingStreams)
        }

        val existingFeeds = feedDao.getAllUrls().toSet()
        val missingFeeds = MediaProductionCatalog.defaultContentFeeds
            .filter { it.feedUrl !in existingFeeds }
            .map { src ->
                ContentFeedSourceEntity(
                    name = src.name,
                    feedUrl = src.feedUrl,
                    category = src.category,
                    lastFetchedMillis = 0L,
                    lastStatus = "Ready"
                )
            }
        if (missingFeeds.isNotEmpty()) {
            feedDao.insertAll(missingFeeds)
        }
    }

    private fun startLiveContentFeedLoop() {
        viewModelScope.launch {
            while (isActive) {
                if (localState.value.isLiveContentAutoSync) {
                    refreshAllFeedsInternal()
                }
                delay(15_000L)
            }
        }
    }

    fun refreshAllFeeds() {
        viewModelScope.launch {
            refreshAllFeedsInternal()
        }
    }

    private suspend fun refreshAllFeedsInternal() {
        val sources = uiState.value.feedSources.ifEmpty {
            MediaProductionCatalog.defaultContentFeeds
        }
        localState.update { it.copy(isFeedsLoading = true) }

        val jobs = sources.map { source ->
            viewModelScope.async {
                val (items, status) = MediaFeedClient.fetchFeed(source)
                if (source.id > 0L) {
                    feedDao.updateFetchStatus(source.id, System.currentTimeMillis(), status)
                }
                items
            }
        }
        val combined = jobs.awaitAll()
            .flatten()
            .distinctBy { it.linkUrl }

        localState.update {
            it.copy(
                articles = combined.ifEmpty { it.articles },
                isFeedsLoading = false,
                lastFeedSyncMillis = System.currentTimeMillis()
            )
        }
    }

    fun toggleLiveContentAutoSync() {
        val next = !localState.value.isLiveContentAutoSync
        localState.update {
            it.copy(
                isLiveContentAutoSync = next,
                statusMessage = if (next) "Live 15s content stream resumed" else "Live 15s content stream paused"
            )
        }
        if (next) refreshAllFeeds()
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: String) {
        localState.update { it.copy(selectedCategory = category) }
    }

    fun selectArticle(article: ContentArticleItem?) {
        localState.update { it.copy(selectedArticle = article) }
    }

    fun selectStreamForPlayback(item: MediaAssetItem) {
        localState.update {
            it.copy(
                activeStream = item,
                telemetry = it.telemetry.copy(errorText = null),
                statusMessage = "Loaded ${item.title} in Media3 player"
            )
        }
    }

    fun playArticleEnclosure(article: ContentArticleItem) {
        val mediaUrl = article.mediaEnclosureUrl ?: return
        val isVideo = article.mediaEnclosureMime?.startsWith("video/", ignoreCase = true) == true
        val item = MediaAssetItem(
            title = article.title,
            mediaKind = if (isVideo) MediaAssetKind.VIDEO_STREAM else MediaAssetKind.AUDIO_STREAM,
            uri = mediaUrl,
            mimeType = article.mediaEnclosureMime ?: "audio/mpeg",
            sourceLabel = article.sourceName,
            sizeOrDurationText = "Feed Broadcast",
            isLiveStream = false
        )
        localState.update {
            it.copy(
                activeStream = item,
                selectedArticle = null,
                statusMessage = "Playing enclosure from ${article.sourceName}"
            )
        }
    }

    fun updatePlayerTelemetry(telemetry: PlayerLiveTelemetry) {
        localState.update { it.copy(telemetry = telemetry) }
    }

    // --- Custom Stream Sheet ---
    fun openStreamForm() {
        localState.update { it.copy(streamForm = StreamFormState(isOpen = true)) }
    }

    fun dismissStreamForm() {
        localState.update { it.copy(streamForm = StreamFormState(isOpen = false)) }
    }

    fun updateStreamForm(transform: (StreamFormState) -> StreamFormState) {
        localState.update { it.copy(streamForm = transform(it.streamForm).copy(errorText = null)) }
    }

    fun saveCustomStream() {
        val form = localState.value.streamForm
        val cleanUrl = form.uri.trim()
        if (form.title.isBlank() || !UsdMetadataValidator.isValidUri(cleanUrl)) {
            localState.update {
                it.copy(streamForm = form.copy(errorText = "Stream title and a valid HLS/DASH/Media URI are required."))
            }
            return
        }
        val kind = if (form.isAudioOnly) MediaAssetKind.AUDIO_STREAM else MediaAssetKind.VIDEO_STREAM
        val mime = when {
            cleanUrl.contains(".m3u8", true) -> "application/x-mpegURL"
            cleanUrl.contains(".mpd", true) -> "application/dash+xml"
            form.isAudioOnly -> "audio/mpeg"
            else -> "video/mp4"
        }
        viewModelScope.launch {
            val entity = MediaAssetEntity(
                title = form.title.trim(),
                mediaKind = kind.name,
                uri = cleanUrl,
                mimeType = mime,
                sourceLabel = if (form.isLiveStream) "Live Custom Broadcast" else "Custom Media Stream",
                sizeOrDurationText = if (form.isLiveStream) "LIVE" else "On-Demand",
                sha256Digest = "",
                isLiveStream = form.isLiveStream,
                addedAtMillis = System.currentTimeMillis()
            )
            val id = mediaDao.insert(entity)
            localState.update {
                it.copy(
                    streamForm = StreamFormState(isOpen = false),
                    activeStream = entity.copy(id = id).toDomain(),
                    statusMessage = "Added & loaded ${entity.title}"
                )
            }
        }
    }

    // --- Feed Source Sheet ---
    fun openFeedForm() {
        localState.update { it.copy(feedForm = FeedSourceFormState(isOpen = true)) }
    }

    fun dismissFeedForm() {
        localState.update { it.copy(feedForm = FeedSourceFormState(isOpen = false)) }
    }

    fun updateFeedForm(transform: (FeedSourceFormState) -> FeedSourceFormState) {
        localState.update { it.copy(feedForm = transform(it.feedForm).copy(errorText = null)) }
    }

    fun saveContentFeed() {
        val form = localState.value.feedForm
        if (form.name.isBlank() || !UsdMetadataValidator.isValidUri(form.feedUrl.trim())) {
            localState.update {
                it.copy(feedForm = form.copy(errorText = "Feed name and valid HTTPS RSS/Atom/JSON URL are required."))
            }
            return
        }
        viewModelScope.launch {
            feedDao.insert(
                ContentFeedSourceEntity(
                    name = form.name.trim(),
                    feedUrl = form.feedUrl.trim(),
                    category = form.category.ifBlank { "Custom Feed" },
                    lastFetchedMillis = 0L,
                    lastStatus = "Syncing…"
                )
            )
            localState.update {
                it.copy(
                    feedForm = FeedSourceFormState(isOpen = false),
                    statusMessage = "Added live feed ${form.name.trim()}"
                )
            }
            refreshAllFeedsInternal()
        }
    }

    fun deleteContentFeed(source: ContentFeedSource) {
        viewModelScope.launch {
            feedDao.deleteById(source.id)
            localState.update { it.copy(statusMessage = "Removed feed ${source.name}") }
        }
    }

    // --- Zero-Permission Photo Picker & SAF Attachments ---
    fun attachVisualMedia(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val app = getApplication<Application>()
        viewModelScope.launch {
            uris.forEach { uri ->
                val item = MediaFeedClient.inspectPickedUri(app, uri, "Android Photo Picker")
                mediaDao.insert(
                    MediaAssetEntity(
                        title = item.title,
                        mediaKind = item.mediaKind.name,
                        uri = item.uri,
                        mimeType = item.mimeType,
                        sourceLabel = item.sourceLabel,
                        sizeOrDurationText = item.sizeOrDurationText,
                        sha256Digest = item.sha256Digest,
                        isLiveStream = false,
                        addedAtMillis = item.addedAtMillis
                    )
                )
            }
            localState.update {
                it.copy(statusMessage = "Attached ${uris.size} visual media item(s) with SHA-256 hash")
            }
        }
    }

    fun attachDocumentOrAudioVideo(uri: Uri) {
        val app = getApplication<Application>()
        runCatching {
            app.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        viewModelScope.launch {
            val item = MediaFeedClient.inspectPickedUri(app, uri, "SAF Document / Media")
            val id = mediaDao.insert(
                MediaAssetEntity(
                    title = item.title,
                    mediaKind = item.mediaKind.name,
                    uri = item.uri,
                    mimeType = item.mimeType,
                    sourceLabel = item.sourceLabel,
                    sizeOrDurationText = item.sizeOrDurationText,
                    sha256Digest = item.sha256Digest,
                    isLiveStream = false,
                    addedAtMillis = item.addedAtMillis
                )
            )
            val saved = item.copy(id = id)
            val shouldAutoPlay = saved.mediaKind == MediaAssetKind.LOCAL_VIDEO || saved.mediaKind == MediaAssetKind.LOCAL_AUDIO
            localState.update {
                it.copy(
                    activeStream = if (shouldAutoPlay) saved else it.activeStream,
                    statusMessage = "Attached ${saved.title} (${saved.sizeOrDurationText})"
                )
            }
        }
    }

    fun attachDirectoryTree(treeUri: Uri) {
        val app = getApplication<Application>()
        runCatching {
            app.contentResolver.takePersistableUriPermission(treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        viewModelScope.launch {
            val (asset, children) = MediaFeedClient.inspectDirectoryTree(app, treeUri)
            mediaDao.insert(
                MediaAssetEntity(
                    title = asset.title,
                    mediaKind = asset.mediaKind.name,
                    uri = asset.uri,
                    mimeType = asset.mimeType,
                    sourceLabel = asset.sourceLabel,
                    sizeOrDurationText = asset.sizeOrDurationText,
                    sha256Digest = "",
                    isLiveStream = false,
                    addedAtMillis = asset.addedAtMillis
                )
            )
            localState.update {
                it.copy(
                    inspectedDirectoryChildren = it.inspectedDirectoryChildren + (asset.uri to children),
                    statusMessage = "Mounted folder ${asset.title} (${children.size} items)"
                )
            }
        }
    }

    fun inspectAsset(item: MediaAssetItem?) {
        localState.update { it.copy(inspectedAsset = item) }
    }

    fun deleteMediaAsset(item: MediaAssetItem) {
        viewModelScope.launch {
            mediaDao.deleteById(item.id)
            localState.update { state ->
                state.copy(
                    activeStream = if (state.activeStream?.id == item.id) null else state.activeStream,
                    inspectedAsset = if (state.inspectedAsset?.id == item.id) null else state.inspectedAsset,
                    statusMessage = "Removed ${item.title}"
                )
            }
        }
    }

    fun showStatus(message: String) {
        localState.update { it.copy(statusMessage = message) }
    }

    fun consumeStatus() {
        localState.update { it.copy(statusMessage = null) }
    }
}
