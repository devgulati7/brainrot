package com.antibrainrot.app.domain.model

enum class PlatformId(val id: String) {
    YOUTUBE("youtube"),
    INSTAGRAM("instagram"),
    FACEBOOK("facebook"),
    SNAPCHAT("snapchat"),
    TIKTOK("tiktok");

    companion object {
        fun fromId(id: String): PlatformId? = values().firstOrNull { it.id.equals(id, ignoreCase = true) }
    }
}

data class PlatformMeta(
    val id: PlatformId,
    val displayName: String,
    val packageName: String,
    val alternatePackageNames: List<String> = emptyList(),
    val startUrl: String,
    val primaryHost: String,
    val approvedHosts: List<String>,
    val blockedRoutePatterns: List<Regex>,
    val shortFormFeedName: String,
    val description: String,
    val requiresThirdPartyCookies: Boolean = false
) {
    val allPackageNames: Set<String>
        get() = setOf(packageName) + alternatePackageNames

    companion object {
        fun forId(id: PlatformId): PlatformMeta = PlatformCatalog.get(id)
    }
}

object PlatformCatalog {
    val ALL: Map<PlatformId, PlatformMeta> = mapOf(
        PlatformId.YOUTUBE to PlatformMeta(
            id = PlatformId.YOUTUBE,
            displayName = "YouTube",
            packageName = "com.google.android.youtube",
            alternatePackageNames = listOf(
                "com.google.android.apps.youtube.mango",
                "com.google.android.youtube.tv",
                "com.google.android.apps.youtube.unplugged"
            ),
            startUrl = "https://m.youtube.com",
            primaryHost = "m.youtube.com",
            approvedHosts = listOf(
                "m.youtube.com",
                "youtube.com",
                "www.youtube.com",
                "accounts.google.com",
                "apis.google.com",
                "consent.youtube.com",
                "myaccount.google.com",
                "play.google.com"
            ),
            blockedRoutePatterns = listOf(
                Regex(".*/shorts(/.*)?", RegexOption.IGNORE_CASE),
                Regex(".*/hashtag/shorts.*", RegexOption.IGNORE_CASE)
            ),
            shortFormFeedName = "YouTube Shorts",
            description = "Filters Shorts shelves, tabs, and direct routes while keeping normal videos, channels, and search.",
            requiresThirdPartyCookies = true
        ),
        PlatformId.INSTAGRAM to PlatformMeta(
            id = PlatformId.INSTAGRAM,
            displayName = "Instagram",
            packageName = "com.instagram.android",
            alternatePackageNames = listOf(
                "com.instagram.lite"
            ),
            startUrl = "https://www.instagram.com",
            primaryHost = "www.instagram.com",
            approvedHosts = listOf(
                "instagram.com",
                "www.instagram.com",
                "facebook.com",
                "www.facebook.com",
                "accountscenter.instagram.com",
                "auth.instagram.com"
            ),
            blockedRoutePatterns = listOf(
                Regex(".*/reels(/.*)?", RegexOption.IGNORE_CASE),
                Regex(".*/reel/[^/]+.*", RegexOption.IGNORE_CASE)
            ),
            shortFormFeedName = "Instagram Reels",
            description = "Removes Reels navigation icon and reels cards while preserving regular feed posts, profile, search, and direct messaging."
        ),
        PlatformId.FACEBOOK to PlatformMeta(
            id = PlatformId.FACEBOOK,
            displayName = "Facebook",
            packageName = "com.facebook.katana",
            alternatePackageNames = listOf(
                "com.facebook.lite",
                "com.facebook.wakizashi"
            ),
            startUrl = "https://m.facebook.com",
            primaryHost = "m.facebook.com",
            approvedHosts = listOf(
                "m.facebook.com",
                "facebook.com",
                "www.facebook.com",
                "login.facebook.com",
                "accountscenter.facebook.com"
            ),
            blockedRoutePatterns = listOf(
                Regex(".*/reel(/.*)?", RegexOption.IGNORE_CASE),
                Regex(".*/reels(/.*)?", RegexOption.IGNORE_CASE),
                Regex(".*/watch/.*reel.*", RegexOption.IGNORE_CASE)
            ),
            shortFormFeedName = "Facebook Reels",
            description = "Hides Reels trays and watch-reels feeds while maintaining normal group feeds, posts, and messaging."
        ),
        PlatformId.SNAPCHAT to PlatformMeta(
            id = PlatformId.SNAPCHAT,
            displayName = "Snapchat",
            packageName = "com.snapchat.android",
            alternatePackageNames = emptyList(),
            startUrl = "https://web.snapchat.com",
            primaryHost = "web.snapchat.com",
            approvedHosts = listOf(
                "web.snapchat.com",
                "snapchat.com",
                "www.snapchat.com",
                "accounts.snapchat.com"
            ),
            blockedRoutePatterns = listOf(
                Regex(".*/spotlight(/.*)?", RegexOption.IGNORE_CASE)
            ),
            shortFormFeedName = "Snapchat Spotlight",
            description = "Blocks Spotlight routes and removes Spotlight entry points on supported web views."
        ),
        PlatformId.TIKTOK to PlatformMeta(
            id = PlatformId.TIKTOK,
            displayName = "TikTok",
            packageName = "com.zhiliaoapp.musically",
            alternatePackageNames = listOf(
                "com.ss.android.ugc.trill",
                "com.zhiliaoapp.musically.go"
            ),
            startUrl = "https://www.tiktok.com",
            primaryHost = "www.tiktok.com",
            approvedHosts = listOf(
                "tiktok.com",
                "www.tiktok.com",
                "m.tiktok.com",
                "login.tiktok.com"
            ),
            blockedRoutePatterns = listOf(
                Regex(".*/(foryou|following|live|explore)(/.*)?", RegexOption.IGNORE_CASE)
            ),
            shortFormFeedName = "TikTok Feed",
            description = "Filters infinite algorithmic feeds while preserving user profile search."
        )
    )

    private val packageToPlatformMap: Map<String, PlatformId> = buildMap {
        for ((platformId, meta) in ALL) {
            for (pkg in meta.allPackageNames) {
                put(pkg, platformId)
            }
        }
    }

    fun findPlatformByPackage(packageName: String?): PlatformId? {
        if (packageName.isNullOrBlank()) return null
        return packageToPlatformMap[packageName.trim()]
    }

    fun get(id: PlatformId): PlatformMeta = ALL.getValue(id)

    fun getAllPlatforms(): List<PlatformMeta> = ALL.values.toList()
}
