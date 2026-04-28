package ir.kidzyland.core.ui.events

sealed class AppAnalyticsEvents(
    override val firebaseKey: String?,
    override val adTraceKey: String?,
    override val params: Map<String, Any?> = emptyMap(),
) : AnalyticsEventModel() {

    companion object Param {
        const val DOWNLOAD_PREFIX = "download_"
        const val FAVORITE_PREFIX = "favorite_"
        const val CHALLENGE_PREFIX = "challenge_"
        const val LOGIN_PREFIX = "login_"
        const val PROFILE_PREFIX = "profile_"
        const val STORY_PREFIX = "story_"
    }

    enum class SourceScreens(val raw: String) {
        HOME("home_screen"),
        DOWNLOAD("download_screen"),
        PROFILE("profile_screen"),
        FAVORITE("favorite_screen"),
        DETAIL("detail_screen"),
        SEARCH("search_screen"),
    }

    enum class EntryPoint(val raw: String) {
        DEEPLINK("deep_link"),
        NAVIGATION("navigation"),
    }

    /** Login And Switch Account */
    enum class SelectChildEntryPoint(val raw: String) {
        LOGIN("login"),
        PROFILE("profile"),
    }

    data object StartLogin :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}start", adTraceKey = "hv44bm")

    data object RequestOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_request", adTraceKey = "ukv4gc")

    data object VerifyOtp :
        AppAnalyticsEvents(firebaseKey = "${LOGIN_PREFIX}otp_verify", adTraceKey = "g3r2cm")

    data class SelectChild(val entryPoint: SelectChildEntryPoint) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}child_select",
            adTraceKey = "nwbh86",
            params = mapOf("entry_point" to entryPoint.raw),
        )

    data class LoginSuccess(val userType: String) :
        AppAnalyticsEvents(
            firebaseKey = "${LOGIN_PREFIX}success",
            adTraceKey = "t46911",
            params = mapOf("login_type" to userType),
        )

    data class ProfileSwitch(val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${PROFILE_PREFIX}switch",
            adTraceKey = "a6eq1r",
            params = mapOf("source_screen" to sourceScreen.raw),
        )

    data class SwitchProfileFailed(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${PROFILE_PREFIX}switch_error",
            adTraceKey = "quzqn5",
            params = mapOf("error_type" to errorMessage),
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
            params = mapOf("content_title" to contentTitle, "story_progress" to storyProgress.raw),
        )

    data class StoryComplete(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "${STORY_PREFIX}complete",
            adTraceKey = "1tny4u",
            params = mapOf("content_title" to contentTitle),
        )

    data class StoryPlayFailed(val error: String) :
        AppAnalyticsEvents(
            firebaseKey = "${STORY_PREFIX}error",
            adTraceKey = "l1m8gz",
            params = mapOf("error_type" to error),
        )

    /** Common */
    enum class NavigationItem(val raw: String) {
        PLAY_MUTE("play_mute"),
        SEARCH("search"),
        CHALLENGE("challenge"),
        PROFILE("profile"),
        NIGHT_MODE("night_mode"),
    }

    data class BannerClick(val bannerInfo: String) :
        AppAnalyticsEvents(
            firebaseKey = "banner_click",
            adTraceKey = "ltvj0e",
            params = mapOf("banner_name" to bannerInfo),
        )

    data class SearchQueryEnter(
        val searchType: String,
        val sourceScreen: SourceScreens,
        val searchQuery: String,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "search_click",
            adTraceKey = "9kxx27",
            params =
                mapOf(
                    "search_type" to searchType,
                    "source_screen" to sourceScreen.raw,
                    "search_term" to searchQuery,
                ),
        )

    data class CategorySelect(val categoryName: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "section_select",
            adTraceKey = "748enj",
            params = mapOf("section_name" to categoryName, "source_screen" to sourceScreen.raw),
        )

    data class StoryDetailsView(val contentTitle: String, val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "content_view",
            adTraceKey = "fvo9i2",
            params = mapOf("content_title" to contentTitle, "source_screen" to sourceScreen),
        )

    data class NavigationItemClick(
        val navItemName: NavigationItem,
        val sourceScreen: SourceScreens,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "navigation_click",
            adTraceKey = "6h0qob",
            params =
                mapOf("navigation_item" to navItemName.raw, "source_screen" to sourceScreen.raw),
        )

    /** Download */
    data class DownloadStart(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}start",
            adTraceKey = "wqmvt1",
            params = mapOf("content_title" to contentTitle),
        )

    data class DownloadComplete(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}complete",
            adTraceKey = "5ig3tg",
            params = mapOf("content_title" to contentTitle),
        )

    data class DownloadError(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}error",
            adTraceKey = "dpa0oe",
            params = mapOf("error_type" to errorMessage),
        )

    data class DownloadRemove(val contentTitle: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "${DOWNLOAD_PREFIX}remove",
            adTraceKey = "f0mf7v",
            params = mapOf("content_title" to contentTitle, "source_screen" to sourceScreen.raw),
        )

    /** Favorite */
    data class FavoriteAdd(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "${FAVORITE_PREFIX}add",
            adTraceKey = "4b3cbi",
            params = mapOf("content_title" to contentTitle),
        )

    data class FavoriteRemove(val contentTitle: String, val sourceScreen: SourceScreens) :
        AppAnalyticsEvents(
            firebaseKey = "f${FAVORITE_PREFIX}remove",
            adTraceKey = "mp8auw",
            params = mapOf("content_title" to contentTitle, "source_screen" to sourceScreen.raw),
        )

    /** Challenge */
    data class ChallengeJoin(val challengeTitle: String, val entryPoint: EntryPoint) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}join",
            adTraceKey = "rk48rx",
            params = mapOf("challenge_title" to challengeTitle, "entry_point" to entryPoint.raw),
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
                    "challenge_title" to challengeTitle,
                    "question_type" to questionType,
                    "progress_step" to progressStep.toString(),
                ),
        )

    data class ChallengeAnswerSubmit(val challengeTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "${CHALLENGE_PREFIX}submit",
            adTraceKey = "rdbu6u",
            params = mapOf("challenge_title" to challengeTitle),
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
