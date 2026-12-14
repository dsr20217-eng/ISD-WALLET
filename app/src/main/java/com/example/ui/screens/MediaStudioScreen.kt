package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.ContentArticleItem
import com.example.domain.ContentFeedSource
import com.example.domain.MediaAssetItem
import com.example.domain.PlayerLiveTelemetry
import com.example.ui.FeedSourceFormState
import com.example.ui.MediaStudioUiState
import com.example.ui.StreamFormState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaStudioScreen(
    uiState: MediaStudioUiState,
    onSelectStream: (MediaAssetItem) -> Unit,
    onTelemetryUpdate: (PlayerLiveTelemetry) -> Unit,
    onDeleteMediaAsset: (MediaAssetItem) -> Unit,
    onOpenStreamForm: () -> Unit,
    onDismissStreamForm: () -> Unit,
    onUpdateStreamForm: ((StreamFormState) -> StreamFormState) -> Unit,
    onSaveCustomStream: () -> Unit,
    onRefreshFeeds: () -> Unit,
    onToggleLiveSync: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectArticle: (ContentArticleItem?) -> Unit,
    onPlayArticleEnclosure: (ContentArticleItem) -> Unit,
    onOpenFeedForm: () -> Unit,
    onDismissFeedForm: () -> Unit,
    onUpdateFeedForm: ((FeedSourceFormState) -> FeedSourceFormState) -> Unit,
    onSaveFeedSource: () -> Unit,
    onDeleteFeedSource: (ContentFeedSource) -> Unit,
    onAttachVisualMedia: (List<Uri>) -> Unit,
    onAttachDocumentOrMedia: (Uri) -> Unit,
    onAttachDirectoryTree: (Uri) -> Unit,
    onInspectAsset: (MediaAssetItem?) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val visualPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAttachVisualMedia(uris)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { onAttachDocumentOrMedia(it) }
    }

    val treePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { onAttachDirectoryTree(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Podcasts, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(stringResource(R.string.media_title), style = MaterialTheme.typography.headlineMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onToggleLiveSync,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("media_toggle_live_sync")
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isLiveContentAutoSync) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (uiState.isLiveContentAutoSync) "Pause live content sync" else "Resume live content sync",
                                        tint = if (uiState.isLiveContentAutoSync) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = onRefreshFeeds,
                                    enabled = !uiState.isFeedsLoading,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("media_refresh_feeds")
                                ) {
                                    if (uiState.isFeedsLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh live feeds")
                                    }
                                }
                            }
                        }
                        Text(
                            text = stringResource(R.string.media_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val syncText = if (uiState.lastFeedSyncMillis > 0L) {
                            SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(uiState.lastFeedSyncMillis))
                        } else {
                            "Syncing…"
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (uiState.isLiveContentAutoSync) {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Text(
                                text = if (uiState.isLiveContentAutoSync) {
                                    "LIVE CONTENT & MEDIA · 15s AUTO-SYNC · Updated $syncText"
                                } else {
                                    "CONTENT SYNC PAUSED · Last update $syncText"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.isLiveContentAutoSync) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            item {
                val tabs = listOf(
                    stringResource(R.string.media_tab_player),
                    stringResource(R.string.media_tab_content),
                    stringResource(R.string.media_tab_vault)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                            modifier = Modifier.testTag("media_subtab_$idx")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        LiveMediaPlayerPanel(
                            activeStream = uiState.activeStream,
                            telemetry = uiState.telemetry,
                            onTelemetryUpdate = onTelemetryUpdate,
                            onShareStream = { shareText(context, it.title, "${it.title}\n${it.uri}", onShowMessage) }
                        )
                    }
                    item {
                        Button(
                            onClick = onOpenStreamForm,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("add_custom_stream_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Live HLS / DASH / Audio Stream")
                        }
                    }
                    items(uiState.playableAssets, key = { "stream-${it.id}-${it.uri}" }) { item ->
                        StreamChannelCard(
                            item = item,
                            isActive = uiState.activeStream?.id == item.id && uiState.activeStream.uri == item.uri,
                            onPlay = { onSelectStream(item) },
                            onShare = { shareText(context, item.title, "${item.title}\n${item.uri}", onShowMessage) },
                            onDelete = { onDeleteMediaAsset(item) }
                        )
                    }
                }

                1 -> {
                    item {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Filter live articles, podcasts, or sources…") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Filter articles") },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("media_content_search_input")
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.availableCategories.forEach { category ->
                                FilterChip(
                                    selected = uiState.selectedCategory == category,
                                    onClick = { onSelectCategory(category) },
                                    label = { Text(category) }
                                )
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = onOpenFeedForm,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("add_content_feed_button")
                        ) {
                            Icon(Icons.Filled.RssFeed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Live RSS / Atom / JSON Feed")
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.feedSources.forEach { src ->
                                AssistChip(
                                    onClick = { onDeleteFeedSource(src) },
                                    label = { Text("${src.name} (${src.lastStatus})") },
                                    trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove feed", modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                    }

                    if (uiState.filteredArticles.isEmpty()) {
                        item {
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (uiState.isFeedsLoading) "Fetching live RSS/Atom feeds…" else "No matching articles loaded yet.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    FilledTonalButton(onClick = onRefreshFeeds) {
                                        Text("Sync Live Feeds Now")
                                    }
                                }
                            }
                        }
                    } else {
                        items(uiState.filteredArticles, key = { it.id }) { article ->
                            ContentArticleCard(
                                article = article,
                                onRead = { onSelectArticle(article) },
                                onPlayEnclosure = if (article.mediaEnclosureUrl != null) {
                                    {
                                        onPlayArticleEnclosure(article)
                                        selectedTab = 0
                                    }
                                } else null,
                                onOpenExternal = { openExternalUri(context, article.linkUrl, onShowMessage) },
                                onShare = { shareText(context, article.title, "${article.title}\n${article.linkUrl}", onShowMessage) }
                            )
                        }
                    }
                }

                else -> {
                    item {
                        VaultPickerHeader(
                            vaultCount = uiState.vaultAssets.size,
                            onPickPhotosVideos = {
                                visualPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            onPickDocumentOrAudio = {
                                documentPickerLauncher.launch(arrayOf("*/*"))
                            },
                            onPickFolderTree = {
                                treePickerLauncher.launch(null)
                            }
                        )
                    }
                    if (uiState.vaultAssets.isEmpty()) {
                        item {
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No device media or drives attached yet. Use Photos & Video, Audio / File, or Mount Local Folder above.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(uiState.vaultAssets, key = { "vault-${it.id}-${it.uri}" }) { asset ->
                            val isPlayable = asset.mediaKind == com.example.domain.MediaAssetKind.LOCAL_VIDEO ||
                                asset.mediaKind == com.example.domain.MediaAssetKind.LOCAL_AUDIO
                            VaultAssetCard(
                                item = asset,
                                onInspect = { onInspectAsset(asset) },
                                onPlayInExo = if (isPlayable) {
                                    {
                                        onSelectStream(asset)
                                        selectedTab = 0
                                    }
                                } else null,
                                onShare = { shareText(context, asset.title, "${asset.title}\n${asset.uri}", onShowMessage) },
                                onDelete = { onDeleteMediaAsset(asset) }
                            )
                        }
                    }
                }
            }
        }

        uiState.inspectedAsset?.let { asset ->
            AssetInspectorDialog(
                asset = asset,
                directoryChildren = uiState.inspectedDirectoryChildren[asset.uri].orEmpty(),
                onDismiss = { onInspectAsset(null) },
                onShare = { shareText(context, asset.title, "${asset.title}\nSHA-256: ${asset.sha256Digest}\n${asset.uri}", onShowMessage) }
            )
        }

        uiState.selectedArticle?.let { article ->
            AlertDialog(
                onDismissRequest = { onSelectArticle(null) },
                title = { Text(article.title) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!article.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = article.imageUrl,
                                contentDescription = article.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                        }
                        Text("${article.sourceName} · ${article.publishedText}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(article.summary.ifBlank { "Open the source link to read the full publication." }, style = MaterialTheme.typography.bodyMedium)
                    }
                },
                confirmButton = {
                    Button(onClick = { openExternalUri(context, article.linkUrl, onShowMessage) }) {
                        Text("Open Full Article")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onSelectArticle(null) }) {
                        Text("Close")
                    }
                }
            )
        }

        if (uiState.streamForm.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(onDismissRequest = onDismissStreamForm, sheetState = sheetState) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Add Live Stream / Media URL", style = MaterialTheme.typography.titleLarge)
                    if (uiState.streamForm.errorText != null) {
                        Text(uiState.streamForm.errorText, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = uiState.streamForm.title,
                        onValueChange = { v -> onUpdateStreamForm { it.copy(title = v) } },
                        label = { Text("Channel / Stream Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.streamForm.uri,
                        onValueChange = { v -> onUpdateStreamForm { it.copy(uri = v) } },
                        label = { Text("Stream URI (.m3u8, .mpd, .mp4, .mp3)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Audio-Only Stream")
                        Switch(checked = uiState.streamForm.isAudioOnly, onCheckedChange = { c -> onUpdateStreamForm { it.copy(isAudioOnly = c) } })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Live Broadcast Window")
                        Switch(checked = uiState.streamForm.isLiveStream, onCheckedChange = { c -> onUpdateStreamForm { it.copy(isLiveStream = c) } })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismissStreamForm) { Text(stringResource(R.string.action_cancel)) }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = onSaveCustomStream) { Text("Load & Save") }
                    }
                }
            }
        }

        if (uiState.feedForm.isOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(onDismissRequest = onDismissFeedForm, sheetState = sheetState) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Add Live RSS / Atom / JSON Feed", style = MaterialTheme.typography.titleLarge)
                    if (uiState.feedForm.errorText != null) {
                        Text(uiState.feedForm.errorText, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = uiState.feedForm.name,
                        onValueChange = { v -> onUpdateFeedForm { it.copy(name = v) } },
                        label = { Text("Publication / Feed Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.feedForm.feedUrl,
                        onValueChange = { v -> onUpdateFeedForm { it.copy(feedUrl = v) } },
                        label = { Text("HTTPS Feed URL (RSS, Atom, or JSON Feed)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.feedForm.category,
                        onValueChange = { v -> onUpdateFeedForm { it.copy(category = v) } },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismissFeedForm) { Text(stringResource(R.string.action_cancel)) }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = onSaveFeedSource) { Text("Add & Sync") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentArticleCard(
    article: ContentArticleItem,
    onRead: () -> Unit,
    onPlayEnclosure: (() -> Unit)?,
    onOpenExternal: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRead)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!article.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = article.imageUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(MaterialTheme.shapes.small)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "${article.sourceName} · ${article.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (article.publishedText.isNotBlank()) {
                    Text(
                        text = article.publishedText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(article.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (article.summary.isNotBlank()) {
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onPlayEnclosure != null) {
                    Button(onClick = onPlayEnclosure, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Play Media", maxLines = 1)
                    }
                } else {
                    FilledTonalButton(onClick = onOpenExternal, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Open", maxLines = 1)
                    }
                }
                OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share", maxLines = 1)
                }
            }
        }
    }
}

private fun openExternalUri(context: Context, url: String, onMessage: (String) -> Unit) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
        onMessage("Unable to open $url")
    }
}

private fun shareText(context: Context, subject: String, text: String, onMessage: (String) -> Unit) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share"))
    } catch (_: Exception) {
        onMessage("Unable to open share sheet")
    }
}
