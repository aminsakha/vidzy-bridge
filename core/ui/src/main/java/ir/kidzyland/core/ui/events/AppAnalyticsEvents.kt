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
        const val DOWNLOAD_PREFIX = "download_"
        const val FAVORITE_PREFIX = "favorite_"
        const val CHALLENGE_PREFIX = "challenge_"
    }

    enum class SourceScreens(val raw: String) {
        HOME("home_screen"),
        DOWNLOAD("download_screen"),
        PROFILE("profile_screen"),
        FAVORITE("favorite_screen"),
        DETAIL("detail_screen"),
        SEARCH("search_screen"),
        PLAY_VIDEO("play_video_screen"),
        SERIAL_LIST("serial_list_screen"),
        FILM_LIST("film_list_screen"),
        EPISODE_LIST("episode_list_screen"),
        DEEPLINK("deeplink"),
        NAVIGATION("navigation")
    }

    /** Login And Switch Account */
    enum class SelectChildEntryPoint(val raw: String) {
        LOGIN("login"),
        PROFILE("profile"),
    }

    data object StartLogin :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}start", adTraceKey = "a8wta9")

    data object RequestOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_request", adTraceKey = "kw6qh8")

    data object VerifyOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_verify", adTraceKey = "3g7dhb")

    data class SelectChild(val entryPoint: SelectChildEntryPoint) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}child_select",
            adTraceKey = "jv0vdk",
            params = mapOf("entry_point" to entryPoint.raw),
        )

    data class LoginSuccess(val userType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}success",
            adTraceKey = "68su02",
            params = mapOf("login_type" to userType),
        )

    data class ProfileSwitch(val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${PROFILE_PREFIX}switch",
            adTraceKey = "oqdr9i",
            params = mapOf("source_screen" to sourceScreen.raw),
        )

    data class SwitchProfileFailed(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${PROFILE_PREFIX}switch_error",
            adTraceKey = "0d2hcu",
            params = mapOf("error_type" to errorMessage),
        )

    /** Subscription */
    data class SubscriptionView(val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${SUBSCRIPTION_PREFIX}view",
            adTraceKey = "yv4r1q",
            params = mapOf("source_screen" to sourceScreen.raw),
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

    data class SubscriptionPurchaseSuccess(val planName: String, val marketType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${SUBSCRIPTION_PREFIX}purchase_success",
            adTraceKey = "udd9i9",
            params = mapOf("plan_id" to planName, "payment_method" to marketType),
        )

    data class SubscriptionPurchaseFail(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${SUBSCRIPTION_PREFIX}purchase_fail",
            adTraceKey = "w2e5oc",
            params = mapOf("failure_reason" to errorMessage),
        )

    /** Player */
    enum class PlayVideoProgress(val raw: String) {
        VIDEO_25_PERCENT("25_percent"),
        VIDEO_50_PERCENT("50_percent"),
        VIDEO_75_PERCENT("75_percent"),
    }

    data class VideoPlay(
        val contentTitle: String,
        val contentType: String,
        val videoProgress: PlayVideoProgress,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${VIDEO_PREFIX}play",
            adTraceKey = "nu12ge",
            params =
                mapOf(
                    "content_title" to contentTitle,
                    "content_type" to contentType,
                    "video_progress" to videoProgress.raw,
                ),
        )

    data class VideoComplete(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${VIDEO_PREFIX}complete",
            adTraceKey = "tl8k6r",
            params = mapOf("content_title" to contentTitle, "content_type" to contentType),
        )

    data class VideoPlayFailed(val error: String) :
        AppAnalyticsEvents(
            firebaseKey = "${VIDEO_PREFIX}error",
            adTraceKey = "0ic6nx",
            params = mapOf("error_type" to error),
        )

    /** Common */
    enum class NavigationItem(val raw: String) {
        HOME("home"),
        CHALLENGE("challenge"),
        DOWNLOADS("downloads"),
        PROFILE("profile"),
    }

    data class BannerClick(val bannerInfo: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "banner_click",
            adTraceKey = "o9nwo6",
            params = mapOf("banner_name" to bannerInfo, "source_screen" to sourceScreen.raw),
        )

    data class SearchQueryEnter(
        val searchType: String,
        val sourceScreen: SourceScreens,
        val searchQuery: String,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "search_click",
            adTraceKey = "lkhjf4",
            params =
                mapOf(
                    "search_type" to searchType,
                    "source_screen" to sourceScreen.raw,
                    "search_term" to searchQuery,
                ),
        )

    data class CategoryMoreClick(val categoryName: String) :
        AppAnalyticsEvents(
            firebaseKey = "category_select",
            adTraceKey = "laj111",
            params = mapOf("name" to categoryName),
        )

    data class ContentSeasonView(val contentTitle: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "content_season_view",
            adTraceKey = "88e5wd",
            params =
                mapOf(
                    "name" to contentTitle,
                    "type" to "serial",
                    "source" to sourceScreen.raw,
                ),
        )

    data class VideoDetailView(
        val contentTitle: String,
        val contentType: String,
        val sourceScreen: SourceScreens,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "content_detail_view",
            adTraceKey = "z2yj8x",
            params =
                mapOf(
                    "name" to contentTitle,
                    "type" to contentType,
                    "source" to sourceScreen.raw,
                ),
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
            params = mapOf(
                "name" to contentTitle,
                "type" to contentType
            )
        )

    data class DownloadComplete(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}complete",
            adTraceKey = "wdxbf0",
            params = mapOf(
                "name" to contentTitle,
                "type" to contentType
            )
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
            params = mapOf(
                "name" to contentTitle,
                "type" to contentType
            )
        )

    /** Favorite */
    data class FavoriteAdd(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${FAVORITE_PREFIX}add",
            adTraceKey = "ko8d0h",
            params = mapOf("name" to contentTitle, "type" to contentType)
        )

    data class FavoriteRemove(val contentTitle: String, val contentType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${FAVORITE_PREFIX}remove",
            adTraceKey = "60l9wr",
            params = mapOf("name" to contentTitle, "type" to contentType)
        )

    /** Challenge */
    data class ChallengeDetailView(
        val challengeTitle: String,
        val isActive: Boolean,
        val isStart: Boolean,
        val entryPoint: SourceScreens
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}detail_view",
            adTraceKey = "ct9ce9",
            params = mapOf(
                "name" to challengeTitle,
                "is_active" to isActive,
                "is_start" to isStart,
                "entry_point" to entryPoint.raw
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
            params = mapOf("challenge_title" to challengeTitle),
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
