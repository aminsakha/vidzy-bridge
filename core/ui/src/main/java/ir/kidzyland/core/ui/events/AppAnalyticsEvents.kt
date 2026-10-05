package ir.kidzyland.core.ui.events

sealed class AppAnalyticsEvents(
    override val firebaseKey: String?,
    override val adTraceKey: String?,
    override val params: Map<String, Any?> = emptyMap(),
) : AnalyticsEventModel() {

    companion object Param {
        const val LOGIN_PREFIX = "login_"
        const val PROFILE_PREFIX = "profile_"
        const val SUBSCRIPTION_PREFIX = "subscription_"
        const val VIDEO_PREFIX = "video_"
        const val CONTENT_PREFIX = "content_"
        const val DOWNLOAD_PREFIX = "download_"
        const val FAVORITE_PREFIX = "favorite_"
        const val CHALLENGE_PREFIX = "challenge_"

        private fun analyticsContentType(raw: String): String =
            when (raw.lowercase()) {
                "film" -> "movie"
                "serial", "season", "serie" -> "series"
                else -> raw.lowercase()
            }
    }

    enum class SourceScreens(val raw: String) {
        LOGIN("login"),
        HOME("home"),
        DOWNLOAD("download"),
        PROFILE("profile"),
        FAVORITE("favorite"),
        DETAIL("detail"),
        PLAY_VIDEO("player"),
        SERIAL_LIST("series"),
        FILM_LIST("movie"),
        EPISODE_LIST("episode"),
        DEEPLINK("deep_link"),
        NAVIGATION("navigation"),
        SEARCH("search"),
        BANNER("banner"),
        NOTIFICATION("notification"),
        PLAYER_END("player_end"),
        DOWNLOAD_GATE("download gate"),
        WATCH_TIME_GATE("watch time gate"),
    }

    /** Login And Switch Account */
    enum class LoginType(val raw: String) {
        MANUAL("manual"),
        AUTO("auto"),
    }

    data class StartLogin(val loginType: LoginType, val entryPoint: String = "vidzy") :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}start",
            adTraceKey = "a8wta9",
            params = mapOf("type" to loginType.raw, "entry_point" to entryPoint),
        )

    data object RequestOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_request", adTraceKey = "kw6qh8")

    data object VerifyOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_verify", adTraceKey = "3g7dhb")

    data class SelectChild(val entryPoint: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}child_select",
            adTraceKey = "jv0vdk",
            params = mapOf("source" to entryPoint.raw),
        )

    data class LoginResult(val userType: String, val isSuccess: Boolean, val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}result",
            adTraceKey = "68su02",
            params =
                mapOf(
                    "type" to userType,
                    "state" to if (isSuccess) "success" else "error",
                    "error_type" to errorMessage,
                ),
        )

    data class ProfileSwitch(
        val sourceScreen: SourceScreens,
        val isSuccess: Boolean,
        val errorMessage: String,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${PROFILE_PREFIX}switch",
            adTraceKey = "oqdr9i",
            params =
                mapOf(
                    "source" to sourceScreen.raw,
                    "state" to if (isSuccess) "success" else "error",
                    "error_type" to errorMessage,
                ),
        )

    /** Subscription */
    data class SubscriptionView(val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${SUBSCRIPTION_PREFIX}view",
            adTraceKey = "yv4r1q",
            params = mapOf("entry_point" to sourceScreen.raw),
        )

    data class SubscriptionPlanSelect(val planName: String) :
        AppAnalyticsEvents(
            firebaseKey = "${SUBSCRIPTION_PREFIX}plan_select",
            adTraceKey = "auac51",
            params = mapOf("plan_id" to planName),
        )

    data class SubscriptionPurchaseSelect(val planName: String, val marketType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${SUBSCRIPTION_PREFIX}purchase_start",
            adTraceKey = "hbi4fs",
            params = mapOf("plan_id" to planName, "payment_method" to marketType),
        )

    data class SubscriptionPurchaseResult(
        val planName: String,
        val marketType: String,
        val isSuccess: Boolean,
        val errorMessage: String,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${SUBSCRIPTION_PREFIX}purchase_result",
            adTraceKey = "udd9i9",
            params =
                mapOf(
                    "plan_id" to planName,
                    "payment_method" to marketType,
                    "state" to if (isSuccess) "success" else "error",
                    "error_type" to errorMessage,
                ),
        )

    /** Player */
    data class VideoPlay(
        val contentTitle: String,
        val contentType: String,
        val videoProgress: String? = null,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${VIDEO_PREFIX}play",
            adTraceKey = "nu12ge",
            params =
                mapOf("name" to contentTitle, "type" to analyticsContentType(contentType)) +
                    (videoProgress?.let { mapOf("video_progress" to it) } ?: emptyMap()),
        )

    data class VideoComplete(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${VIDEO_PREFIX}complete",
            adTraceKey = "tl8k6r",
            params = mapOf("name" to contentTitle, "type" to analyticsContentType(contentType)),
        )

    data class VideoPlayError(val error: String) :
        AppAnalyticsEvents(
            firebaseKey = "${VIDEO_PREFIX}error",
            adTraceKey = "0ic6nx",
            params = mapOf("error_type" to error),
        )

    /** Common */
    enum class NavigationItem(val raw: String) {
        HOME("home"),
        SEARCH("search"),
        CHALLENGE("challenge"),
        DOWNLOADS("downloads"),
        PROFILE("profile"),
    }

    data class BannerClick(val bannerInfo: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "banner_click",
            adTraceKey = "o9nwo6",
            params = mapOf(
                "name" to bannerInfo,
                "source" to if (sourceScreen == SourceScreens.HOME) "homepage" else sourceScreen.raw,
            ),
        )

    data class SearchQueryEnter(
        val searchQuery: String,
        val searchType: String,
        val sourceScreen: SourceScreens,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "search_click",
            adTraceKey = "lkhjf4",
            params =
                mapOf("name" to searchQuery, "type" to searchType, "source" to sourceScreen.raw),
        )

    data class CategoryMoreClick(val categoryName: String) :
        AppAnalyticsEvents(
            firebaseKey = "category_select",
            adTraceKey = "laj111",
            params = mapOf("name" to categoryName),
        )

    data class ContentSeasonView(val contentTitle: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${CONTENT_PREFIX}season_view",
            adTraceKey = "88e5wd",
            params = mapOf("name" to contentTitle, "type" to "series", "source" to sourceScreen.raw),
        )

    data class VideoDetailView(
        val contentTitle: String,
        val contentType: String,
        val sourceScreen: SourceScreens,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${CONTENT_PREFIX}detail_view",
            adTraceKey = "z2yj8x",
            params =
                mapOf("name" to contentTitle, "type" to analyticsContentType(contentType), "source" to sourceScreen.raw),
        )

    data class NavigationItemClick(val navItemName: NavigationItem) :
        AppAnalyticsEvents(
            firebaseKey = "navigation_click",
            adTraceKey = "f34wxs",
            params = mapOf("item" to navItemName.raw),
        )

    /** Download */
    data class DownloadStart(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}start",
            adTraceKey = "ap91sr",
            params = mapOf("name" to contentTitle, "type" to analyticsContentType(contentType)),
        )

    data class DownloadComplete(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}complete",
            adTraceKey = "wdxbf0",
            params = mapOf("name" to contentTitle, "type" to analyticsContentType(contentType)),
        )

    data class DownloadError(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}error",
            adTraceKey = "bbk7jn",
            params = mapOf("error_type" to errorMessage),
        )

    data class DownloadRemove(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}remove",
            adTraceKey = "uxft8r",
            params = mapOf("name" to contentTitle, "type" to analyticsContentType(contentType)),
        )

    /** Favorite */
    data class FavoriteAdd(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${FAVORITE_PREFIX}add",
            adTraceKey = "ko8d0h",
            params = mapOf("name" to contentTitle, "type" to analyticsContentType(contentType)),
        )

    data class FavoriteRemove(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${FAVORITE_PREFIX}remove",
            adTraceKey = "60l9wr",
            params = mapOf("name" to contentTitle, "type" to analyticsContentType(contentType)),
        )

    /** Challenge */
    data class ChallengeDetailView(
        val challengeTitle: String,
        val isActive: Boolean,
        val isStart: Boolean,
        val entryPoint: SourceScreens,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}detail_view",
            adTraceKey = "ct9ce9",
            params =
                mapOf(
                    "name" to challengeTitle,
                    "is_active" to isActive,
                    "is_start" to isStart,
                    "entry_point" to entryPoint.raw,
                ),
        )

    data class ChallengeStart(
        val challengeTitle: String,
        val questionType: String,
        val progressStep: Int,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}start",
            adTraceKey = "l48jtw",
            params =
                mapOf(
                    "name" to challengeTitle,
                    "type" to questionType,
                    "progress_step" to progressStep.toString(),
                ),
        )

    data class ChallengeAnswerSubmit(val challengeTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}submit",
            adTraceKey = "mtz4fm",
            params = mapOf("name" to challengeTitle),
        )

    data class ChallengeError(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}error",
            adTraceKey = "7nhecb",
            params = mapOf("error_type" to errorMessage),
        )

    data object ChallengeWinnerShow :
        AppAnalyticsEvents(firebaseKey = "${CHALLENGE_PREFIX}winner_show", adTraceKey = "0xpp79")
}
