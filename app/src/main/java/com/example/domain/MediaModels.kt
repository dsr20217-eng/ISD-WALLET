package com.example.domain

enum class MediaAssetKind {
    VIDEO_STREAM,
    AUDIO_STREAM,
    LOCAL_VIDEO,
    LOCAL_AUDIO,
    IMAGE,
    DOCUMENT,
    DIRECTORY_TREE
}

data class MediaAssetItem(
    val id: Long = 0L,
    val title: String,
    val mediaKind: MediaAssetKind,
    val uri: String,
    val mimeType: String,
    val sourceLabel: String,
    val sizeOrDurationText: String,
    val sha256Digest: String = "",
    val isLiveStream: Boolean = false,
    val addedAtMillis: Long = System.currentTimeMillis()
)

data class ContentFeedSource(
    val id: Long = 0L,
    val name: String,
    val feedUrl: String,
    val category: String,
    val lastFetchedMillis: Long = 0L,
    val lastStatus: String = "Ready"
)

data class ContentArticleItem(
    val id: String,
    val title: String,
    val summary: String,
    val linkUrl: String,
    val sourceName: String,
    val category: String,
    val publishedText: String,
    val imageUrl: String? = null,
    val mediaEnclosureUrl: String? = null,
    val mediaEnclosureMime: String? = null,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class PlayerLiveTelemetry(
    val playbackStateLabel: String = "IDLE",
    val isPlaying: Boolean = false,
    val isLiveWindow: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPct: Int = 0,
    val liveOffsetMs: Long = 0L,
    val resolutionLabel: String = "—",
    val codecOrBitrateLabel: String = "—",
    val playbackSpeed: Float = 1.0f,
    val isMuted: Boolean = false,
    val errorText: String? = null
)

data class DirectoryEntrySummary(
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val uri: String
)

object MediaProductionCatalog {
    val defaultStreams: List<MediaAssetItem> = listOf(
        MediaAssetItem(
            title = "Apple BipBop Adaptive HLS",
            mediaKind = MediaAssetKind.VIDEO_STREAM,
            uri = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            mimeType = "application/x-mpegURL",
            sourceLabel = "HLS Multi-Track · fMP4",
            sizeOrDurationText = "Adaptive HLS",
            isLiveStream = false
        ),
        MediaAssetItem(
            title = "Mux Adaptive HLS Stream",
            mediaKind = MediaAssetKind.VIDEO_STREAM,
            uri = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            mimeType = "application/x-mpegURL",
            sourceLabel = "HLS ABR Video",
            sizeOrDurationText = "Multi-Bitrate",
            isLiveStream = false
        ),
        MediaAssetItem(
            title = "SomaFM Groove Salad (Live Radio)",
            mediaKind = MediaAssetKind.AUDIO_STREAM,
            uri = "https://ice1.somafm.com/groovesalad-128-mp3",
            mimeType = "audio/mpeg",
            sourceLabel = "SomaFM Live Icecast",
            sizeOrDurationText = "128 kbps Live",
            isLiveStream = true
        ),
        MediaAssetItem(
            title = "SomaFM DEF CON Radio (Live)",
            mediaKind = MediaAssetKind.AUDIO_STREAM,
            uri = "https://ice1.somafm.com/defcon-128-mp3",
            mimeType = "audio/mpeg",
            sourceLabel = "DEF CON Live Broadcast",
            sizeOrDurationText = "128 kbps Live",
            isLiveStream = true
        ),
        MediaAssetItem(
            title = "BBC World Service Live (Akamai HLS)",
            mediaKind = MediaAssetKind.AUDIO_STREAM,
            uri = "https://a.files.bbci.co.uk/media/live/manifesto/audio/simulcast/hls/nonuk/sbr_low/ak/bbc_world_service.m3u8",
            mimeType = "application/x-mpegURL",
            sourceLabel = "Live Global News Radio",
            sizeOrDurationText = "HLS Live",
            isLiveStream = true
        )
    )

    val defaultContentFeeds: List<ContentFeedSource> = listOf(
        ContentFeedSource(
            name = "CoinDesk Markets & Protocol",
            feedUrl = "https://www.coindesk.com/arc/outboundfeeds/rss/",
            category = "Crypto & Markets"
        ),
        ContentFeedSource(
            name = "Cointelegraph Live Feed",
            feedUrl = "https://cointelegraph.com/rss",
            category = "Crypto & Markets"
        ),
        ContentFeedSource(
            name = "Bitcoin Magazine",
            feedUrl = "https://bitcoinmagazine.com/.rss/full/",
            category = "Bitcoin & Core"
        ),
        ContentFeedSource(
            name = "NPR World & Tech News",
            feedUrl = "https://feeds.npr.org/1001/rss.xml",
            category = "World & Finance"
        ),
        ContentFeedSource(
            name = "Hacker News Frontpage",
            feedUrl = "https://hnrss.org/frontpage",
            category = "Tech & Engineering"
        ),
        ContentFeedSource(
            name = "Android Developers Blog",
            feedUrl = "https://android-developers.googleblog.com/feeds/posts/default",
            category = "Tech & Engineering"
        )
    )
}
