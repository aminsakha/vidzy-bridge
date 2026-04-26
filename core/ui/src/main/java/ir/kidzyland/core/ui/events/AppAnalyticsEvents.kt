package ir.kidzyland.core.ui.events

sealed class AppAnalyticsEvents(
    override val firebaseKey: String?,
    override val adTraceKey: String?,
    override val params: Map<String, Any?> = emptyMap(),
) : AnalyticsEventModel() {

    /** Login And Switch Account */
    enum class SelectChildEntryPoint(val raw: String) {
        LOGIN("login"),
        PROFILE("profile"),
    }

    data object StartLogin : AppAnalyticsEvents(firebaseKey = "login_start", adTraceKey = "hv44bm")

    data object RequestOtp :
        AppAnalyticsEvents(firebaseKey = "otp_requested", adTraceKey = "ukv4gc")

    data object VerifiedOtp :
        AppAnalyticsEvents(firebaseKey = "otp_verified", adTraceKey = "g3r2cm")

    data class SelectChild(val entryPoint: SelectChildEntryPoint) :
        AppAnalyticsEvents(
            firebaseKey = "select_from_children",
            adTraceKey = "nwbh86",
            params = mapOf("entry_point" to entryPoint.raw),
        )

    data class LoginSucceeded(val userType: String) :
        AppAnalyticsEvents(
            firebaseKey = "success_login",
            adTraceKey = "t46911",
            params = mapOf("login_type" to userType),
        )

    data class ProfileSwitched(val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "profile_switch",
            adTraceKey = "a6eq1r",
            params = mapOf("source_screen" to sourceScreen),
        )

    data class SwitchProfileFailed(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "profile_switch_error",
            adTraceKey = "quzqn5",
            params = mapOf("error_type" to errorMessage),
        )

    /** Player */
    enum class PlayVideoProgress(val raw: String) {
        VIDEO_25_PERCENT("25_percent"),
        VIDEO_50_PERCENT("50_percent"),
        VIDEO_75_PERCENT("75_percent"),
    }

    data class StoryPlayed(val contentTitle: String, val storyProgress: PlayVideoProgress) :
        AppAnalyticsEvents(
            firebaseKey = "story_play",
            adTraceKey = "6jqgj4",
            params = mapOf("content_title" to contentTitle, "story_progress" to storyProgress.raw),
        )

    data class StoryCompleted(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "story_complete",
            adTraceKey = "1tny4u",
            params = mapOf("content_title" to contentTitle),
        )

    data class StoryPlayFailed(val error: String) :
        AppAnalyticsEvents(
            firebaseKey = "story_error",
            adTraceKey = "l1m8gz",
            params = mapOf("error_type" to error),
        )

    /** Common */
    enum class BannerPlacement(val raw: String) {
        HOME_PAGE("home_page"),
        PLAYER_END("player_end"),
    }

    data class BannerClick(val bannerName: String, val placement: BannerPlacement) :
        AppAnalyticsEvents(
            firebaseKey = "banner_click",
            adTraceKey = "ltvj0e",
            params = mapOf("banner_name" to bannerName, "placement" to placement.raw),
        )

    data class SearchQueryEntered(
        val resultItemCount: Int,
        val searchType: String,
        val sourceScreen: String,
        val searchQuery: String,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "search_click",
            adTraceKey = "9kxx27",
            params =
                mapOf(
                    "results_count" to resultItemCount,
                    "search_type" to searchType,
                    "source_screen" to sourceScreen,
                    "search_term" to searchQuery,
                ),
        )

    data class CategorySelected(val categoryName: String, val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "section_select",
            adTraceKey = "748enj",
            params = mapOf("section_name" to categoryName, "source_screen" to sourceScreen),
        )

    data class MovieSelected(val contentTitle: String, val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "content_select",
            adTraceKey = "gx16lc",
            params = mapOf("content_title" to contentTitle, "source_screen" to sourceScreen),
        )

    data class MovieDetailsViewed(val contentTitle: String, val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "content_view",
            adTraceKey = "fvo9i2",
            params = mapOf("content_title" to contentTitle, "source_screen" to sourceScreen),
        )

    data class NavigationItemClicked(val navItemName: String, val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "navigation_click",
            adTraceKey = "6h0qob",
            params = mapOf("navigation_item" to navItemName, "source_screen" to sourceScreen),
        )

    /** Download */
    data class DownloadStarted(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "download_start",
            adTraceKey = "wqmvt1",
            params = mapOf("content_title" to contentTitle),
        )

    data class DownloadCompleted(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "download_complete",
            adTraceKey = "5ig3tg",
            params = mapOf("content_title" to contentTitle),
        )

    data class DownloadError(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "download_error",
            adTraceKey = "dpa0oe",
            params = mapOf("error_type" to errorMessage),
        )

    data class DownloadRemoved(val contentTitle: String, val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "download_remove",
            adTraceKey = "f0mf7v",
            params = mapOf("content_title" to contentTitle, "source_screen" to sourceScreen),
        )

    /** Favorite */
    data class FavoriteAdded(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "favorites_add",
            adTraceKey = "4b3cbi",
            params = mapOf("content_title" to contentTitle),
        )

    data class FavoriteRemoved(val contentTitle: String, val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "favorites_remove",
            adTraceKey = "mp8auw",
            params = mapOf("content_title" to contentTitle, "source_screen" to sourceScreen),
        )

    /** Challenge */
    data class ChallengeJoined(val challengeTitle: String, val entryPoint: String) :
        AppAnalyticsEvents(
            firebaseKey = "challenge_join",
            adTraceKey = "rk48rx",
            params = mapOf("challenge_title" to challengeTitle, "entry_point" to entryPoint),
        )

    data class ChallengeStated(
        val challengeTitle: String,
        val questionType: String,
        val progressStep: Int,
    ) :
        AppAnalyticsEvents(
            firebaseKey = "challenge_start",
            adTraceKey = "izw6d1",
            params =
                mapOf(
                    "challenge_title" to challengeTitle,
                    "question_type" to questionType,
                    "progress_step" to progressStep.toString(),
                ),
        )

    data class ChallengeSubmit(val challengeTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "challenge_submit",
            adTraceKey = "rdbu6u",
            params = mapOf("challenge_title" to challengeTitle),
        )

    data class ChallengeError(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "challenge_error",
            adTraceKey = "2fc0pr",
            params = mapOf("error_message" to errorMessage),
        )

    data object ChallengeWinnerShowed :
        AppAnalyticsEvents(firebaseKey = "challenge_winner_show", adTraceKey = "x93kwy")
}
