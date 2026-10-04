package ir.kidzyland.core.ui.events

sealed class AppAnalyticsEvents(
    override val firebaseKey: String?,
    override val adTraceKey: String?,
    override val params: Map<String, Any?> = emptyMap(),
) : AnalyticsEventModel() {

    companion object Param {
        const val DOWNLOAD_PREFIX = "download_"
        const val FAVORITE_PREFIX = "favorites_"
        const val CHALLENGE_PREFIX = "challenge_"
        const val LOGIN_PREFIX = "login_"
        const val PROFILE_PREFIX = "profile_"
        const val STORY_PREFIX = "story_"
    }

    enum class SourceScreens(val raw: String) {
        LOGIN("login"),
        HOME("home_screen"),
        DOWNLOAD("download_screen"),
        PROFILE("profile"),
        FAVORITE("favorite_screen"),
        SEARCH("search_screen"),
        DEEPLINK("deep_link"),
        NAVIGATION("navigation"),
    }

    /** Login And Switch Account */
    enum class LoginType(val raw: String) {
        MANUAL("manual"),
        AUTO("auto"),
    }

    data class StartLogin(val loginType: LoginType) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}start",
            adTraceKey = "hv44bm",
            params = mapOf("type" to loginType.raw),
        )

    data object RequestOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_request", adTraceKey = "ukv4gc")

    data object VerifyOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_verify", adTraceKey = "g3r2cm")

    data class SelectChild(val source: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}child_select",
            adTraceKey = "nwbh86",
            params = mapOf("source" to source.raw),
        )

    data class LoginResult(val userType: String, val isSuccess: Boolean, val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}result",
            adTraceKey = "t46911",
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
            adTraceKey = "a6eq1r",
            params =
                mapOf(
                    "source" to sourceScreen.raw,
                    "state" to if (isSuccess) "success" else "error",
                    "error_type" to errorMessage,
                ),
        )

    /** Player */
    enum class PlayStoryProgress(val raw: String) {
        STORY_25_PERCENT("25_percent"),
        STORY_50_PERCENT("50_percent"),
        STORY_75_PERCENT("75_percent"),
    }

    data class StoryPlay(val contentTitle: String, val storyProgress: PlayStoryProgress) :
        AppAnalyticsEvents(
            firebaseKey = "${STORY_PREFIX}play",
            adTraceKey = "6jqgj4",
            params = mapOf("name" to contentTitle, "story_progress" to storyProgress.raw),
        )

    data class StoryComplete(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "${STORY_PREFIX}complete",
            adTraceKey = "1tny4u",
            params = mapOf("name" to contentTitle),
        )

    data class StoryPlayFailed(val error: String) :
        AppAnalyticsEvents(
            firebaseKey = "${STORY_PREFIX}error",
            adTraceKey = "l1m8gz",
            params = mapOf("error_type" to error),
        )

    /** Common */
    enum class NavigationItem(val raw: String) {
        PLAY_MUTE("mute"),
        SEARCH("search"),
        CHALLENGE("challenge"),
        PROFILE("profile"),
        NIGHT_MODE("theme"),
    }

    data class BannerClick(val bannerInfo: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "banner_click",
            adTraceKey = "ltvj0e",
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
            adTraceKey = "9kxx27",
            params =
                mapOf("name" to searchQuery, "type" to searchType, "source" to sourceScreen.raw),
        )

    data class CategorySelect(val categoryName: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "categoty_select",
            adTraceKey = "748enj",
            params = mapOf("name" to categoryName, "source" to sourceScreen.raw),
        )

    data class StoryDetailsView(
        val contentTitle: String,
        val categoryName: String,
        val sourceScreen: String,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "content_detail_view",
            adTraceKey = "gx16lc",
            params = mapOf("name" to contentTitle, "category_name" to categoryName, "source" to sourceScreen),
        )

    data class NavigationItemClick(val navItemName: NavigationItem) :
        AppAnalyticsEvents(
            firebaseKey = "navigation_click",
            adTraceKey = "6h0qob",
            params = mapOf("item" to navItemName.raw),
        )

    /** Download */
    data class DownloadStart(val contentTitle: String, val categoryName: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}start",
            adTraceKey = "wqmvt1",
            params = mapOf("name" to contentTitle, "category_name" to categoryName),
        )

    data class DownloadComplete(val contentTitle: String, val categoryName: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}complete",
            adTraceKey = "5ig3tg",
            params = mapOf("name" to contentTitle, "category_name" to categoryName),
        )

    data class DownloadError(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}error",
            adTraceKey = "dpa0oe",
            params = mapOf("error_type" to errorMessage),
        )

    data class DownloadRemove(val contentTitle: String, val categoryName: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}remove",
            adTraceKey = "f0mf7v",
            params = mapOf("name" to contentTitle, "category_name" to categoryName),
        )

    /** Favorite */
    data class FavoriteAdd(val contentTitle: String, val categoryName: String) :
        AppAnalyticsEvents(
            firebaseKey = "${FAVORITE_PREFIX}add",
            adTraceKey = "4b3cbi",
            params = mapOf("name" to contentTitle, "category_name" to categoryName),
        )

    data class FavoriteRemove(val contentTitle: String, val categoryName: String) :
        AppAnalyticsEvents(
            firebaseKey = "${FAVORITE_PREFIX}remove",
            adTraceKey = "mp8auw",
            params = mapOf("name" to contentTitle, "category_name" to categoryName),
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
            adTraceKey = "rk48rx",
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
            adTraceKey = "izw6d1",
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
            adTraceKey = "rdbu6u",
            params = mapOf("name" to challengeTitle),
        )

    data class ChallengeError(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}error",
            adTraceKey = "2fc0pr",
            params = mapOf("error_message" to errorMessage),
        )

    data object ChallengeWinnerShow :
        AppAnalyticsEvents(firebaseKey = "${CHALLENGE_PREFIX}winner_show", adTraceKey = "x93kwy")
}
