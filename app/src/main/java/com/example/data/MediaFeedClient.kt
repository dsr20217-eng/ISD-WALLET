package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.example.domain.ContentArticleItem
import com.example.domain.ContentFeedSource
import com.example.domain.DirectoryEntrySummary
import com.example.domain.MediaAssetItem
import com.example.domain.MediaAssetKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

object MediaFeedClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchFeed(source: ContentFeedSource): Pair<List<ContentArticleItem>, String> =
        withContext(Dispatchers.IO) {
            try {
                val req = Request.Builder()
                    .url(source.feedUrl.trim())
                    .header("User-Agent", "ISDExtension/1.0 (Android; Media3-RSS)")
                    .header("Accept", "application/rss+xml, application/atom+xml, application/xml, application/json, text/xml;q=0.9, */*;q=0.8")
                    .get()
                    .build()

                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext emptyList<ContentArticleItem>() to "HTTP ${resp.code}: ${resp.message}"
                    }
                    val trimmed = body.trimStart()
                    val items = if (trimmed.startsWith("{")) {
                        parseJsonFeed(trimmed, source)
                    } else {
                        parseXmlFeed(trimmed, source)
                    }
                    items to "HTTP ${resp.code} · ${items.size} items"
                }
            } catch (e: Exception) {
                emptyList<ContentArticleItem>() to (e.localizedMessage ?: "Feed fetch failed")
            }
        }

    private fun parseJsonFeed(raw: String, source: ContentFeedSource): List<ContentArticleItem> {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("items") ?: return emptyList()
        val now = System.currentTimeMillis()
        return buildList {
            for (i in 0 until minOf(arr.length(), 20)) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = stripHtml(obj.optString("title"))
                val url = obj.optString("url").ifBlank { obj.optString("external_url") }
                if (title.isBlank() || url.isBlank()) continue
                val summary = stripHtml(
                    obj.optString("summary").ifBlank { obj.optString("content_text") }
                        .ifBlank { obj.optString("content_html") }
                ).take(260)
                add(
                    ContentArticleItem(
                        id = "${source.id}-${obj.optString("id", url).hashCode()}",
                        title = title,
                        summary = summary,
                        linkUrl = url,
                        sourceName = source.name,
                        category = source.category,
                        publishedText = obj.optString("date_published").take(19),
                        imageUrl = obj.optString("image").takeIf { it.startsWith("http") },
                        fetchedAtMillis = now
                    )
                )
            }
        }
    }

    private fun parseXmlFeed(raw: String, source: ContentFeedSource): List<ContentArticleItem> {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = true
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(raw))

        val items = mutableListOf<ContentArticleItem>()
        val now = System.currentTimeMillis()
        var inEntry = false
        var currentTag = ""
        var title = ""
        var summary = ""
        var link = ""
        var pubDate = ""
        var imageUrl: String? = null
        var enclosureUrl: String? = null
        var enclosureMime: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < 20) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    currentTag = tag
                    if (tag == "item" || tag == "entry") {
                        inEntry = true
                        title = ""
                        summary = ""
                        link = ""
                        pubDate = ""
                        imageUrl = null
                        enclosureUrl = null
                        enclosureMime = null
                    } else if (inEntry) {
                        if (tag == "link") {
                            val href = parser.getAttributeValue(null, "href").orEmpty()
                            val rel = parser.getAttributeValue(null, "rel").orEmpty()
                            if (href.isNotBlank() && (rel.isBlank() || rel == "alternate")) {
                                link = href
                            }
                        } else if (tag == "enclosure") {
                            val url = parser.getAttributeValue(null, "url").orEmpty()
                            val mime = parser.getAttributeValue(null, "type").orEmpty()
                            if (url.startsWith("http")) {
                                if (mime.startsWith("image/", ignoreCase = true) && imageUrl == null) {
                                    imageUrl = url
                                } else if (mime.startsWith("audio/", ignoreCase = true) || mime.startsWith("video/", ignoreCase = true)) {
                                    enclosureUrl = url
                                    enclosureMime = mime
                                }
                            }
                        } else if (tag == "content" || tag == "thumbnail") {
                            val url = parser.getAttributeValue(null, "url").orEmpty()
                            val medium = parser.getAttributeValue(null, "medium").orEmpty()
                            if (url.startsWith("http")) {
                                if (medium == "video" || medium == "audio") {
                                    enclosureUrl = url
                                    enclosureMime = "$medium/*"
                                } else if (imageUrl == null && (tag == "thumbnail" || url.contains(".jpg", true) || url.contains(".png", true) || url.contains(".webp", true))) {
                                    imageUrl = url
                                }
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inEntry) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += text
                            "description", "summary", "content" -> if (summary.length < 400) summary += text
                            "link" -> if (link.isBlank() && text.trim().startsWith("http")) link = text.trim()
                            "pubdate", "published", "updated" -> if (pubDate.isBlank()) pubDate += text
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    if (tag == currentTag) currentTag = ""
                    if ((tag == "item" || tag == "entry") && inEntry) {
                        inEntry = false
                        val cleanTitle = stripHtml(title)
                        val cleanLink = link.trim()
                        if (cleanTitle.isNotBlank() && cleanLink.startsWith("http")) {
                            items.add(
                                ContentArticleItem(
                                    id = "${source.id}-${cleanLink.hashCode()}",
                                    title = cleanTitle,
                                    summary = stripHtml(summary).take(260),
                                    linkUrl = cleanLink,
                                    sourceName = source.name,
                                    category = source.category,
                                    publishedText = pubDate.trim().take(25),
                                    imageUrl = imageUrl,
                                    mediaEnclosureUrl = enclosureUrl,
                                    mediaEnclosureMime = enclosureMime,
                                    fetchedAtMillis = now
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    suspend fun inspectPickedUri(context: Context, uri: Uri, sourceLabel: String): MediaAssetItem =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            var displayName = uri.lastPathSegment ?: "Attached Media"
            var sizeBytes = -1L

            runCatching {
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) {
                            cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                        }
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            sizeBytes = cursor.getLong(sizeIdx)
                        }
                    }
                }
            }

            val digest = runCatching {
                resolver.openInputStream(uri)?.use { stream ->
                    val md = MessageDigest.getInstance("SHA-256")
                    val buf = ByteArray(8192)
                    var total = 0L
                    val maxBytes = 16L * 1024L * 1024L
                    while (total < maxBytes) {
                        val read = stream.read(buf)
                        if (read <= 0) break
                        md.update(buf, 0, read)
                        total += read
                    }
                    md.digest().joinToString("") { "%02x".format(it) }
                }.orEmpty()
            }.getOrDefault("")

            val kind = when {
                mime.startsWith("image/", ignoreCase = true) -> MediaAssetKind.IMAGE
                mime.startsWith("video/", ignoreCase = true) -> MediaAssetKind.LOCAL_VIDEO
                mime.startsWith("audio/", ignoreCase = true) -> MediaAssetKind.LOCAL_AUDIO
                else -> MediaAssetKind.DOCUMENT
            }

            MediaAssetItem(
                title = displayName,
                mediaKind = kind,
                uri = uri.toString(),
                mimeType = mime,
                sourceLabel = sourceLabel,
                sizeOrDurationText = formatSize(sizeBytes),
                sha256Digest = digest,
                isLiveStream = false,
                addedAtMillis = System.currentTimeMillis()
            )
        }

    suspend fun inspectDirectoryTree(context: Context, treeUri: Uri): Pair<MediaAssetItem, List<DirectoryEntrySummary>> =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            val children = mutableListOf<DirectoryEntrySummary>()
            var totalBytes = 0L

            runCatching {
                resolver.query(
                    childrenUri,
                    arrayOf(
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE,
                        DocumentsContract.Document.COLUMN_SIZE
                    ),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                    while (cursor.moveToNext() && children.size < 40) {
                        val childId = if (idCol >= 0) cursor.getString(idCol).orEmpty() else ""
                        val name = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else "Item"
                        val mime = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else "application/octet-stream"
                        val size = if (sizeCol >= 0 && !cursor.isNull(sizeCol)) cursor.getLong(sizeCol) else 0L
                        totalBytes += size
                        val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId).toString()
                        children.add(DirectoryEntrySummary(name = name, mimeType = mime, sizeBytes = size, uri = childUri))
                    }
                }
            }

            val folderLabel = docId.substringAfterLast(':').ifBlank { "Mounted Drive" }
            val asset = MediaAssetItem(
                title = folderLabel,
                mediaKind = MediaAssetKind.DIRECTORY_TREE,
                uri = treeUri.toString(),
                mimeType = DocumentsContract.Document.MIME_TYPE_DIR,
                sourceLabel = "SAF Drive / Folder",
                sizeOrDurationText = "${children.size} items · ${formatSize(totalBytes)}",
                sha256Digest = "",
                isLiveStream = false,
                addedAtMillis = System.currentTimeMillis()
            )
            asset to children
        }

    private fun stripHtml(raw: String): String {
        return raw
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun formatSize(bytes: Long): String {
        if (bytes < 0L) return "Unknown size"
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
            bytes < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
            else -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
        }
    }
}
