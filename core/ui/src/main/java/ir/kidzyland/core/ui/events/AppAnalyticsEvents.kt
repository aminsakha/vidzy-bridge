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

    data object StartLogin : AppAnalyticsEvents(firebaseKey = "LOGIN_START", adTraceKey = "")

    data object RequestOtp : AppAnalyticsEvents(firebaseKey = "OTP_REQUESTED", adTraceKey = "")

    data object VerifiedOtp : AppAnalyticsEvents(firebaseKey = "OTP_VERIFIED", adTraceKey = "")

    data class SelectChild(val entryPoint: SelectChildEntryPoint) :
        AppAnalyticsEvents(
            firebaseKey = "SELECT_FROM_CHILDREN",
            adTraceKey = "",
            params = mapOf("entryPoint" to entryPoint.raw),
        )

    data class LoginSuccess(val userType: String) :
        AppAnalyticsEvents(
            firebaseKey = "SUCCESS_LOGIN",
            adTraceKey = "",
            params = mapOf("userType" to userType),
        )

    data class SwitchProfileSuccess(val sourceScreen: String) :
        AppAnalyticsEvents(
            firebaseKey = "PROFILE_SWITCH",
            adTraceKey = "",
            params = mapOf("sourceScreen" to sourceScreen),
        )

    data class SwitchProfileFailed(val errorMessage: String) :
        AppAnalyticsEvents(
            firebaseKey = "PROFILE_SWITCH_ERROR",
            adTraceKey = "",
            params = mapOf("errorMessage" to errorMessage),
        )

    /** Player */
    enum class PlayVideoProgress(val raw: String) {
        VIDEO_25_PERCENT("video_25_percent"),
        VIDEO_50_PERCENT("video_50_percent"),
        VIDEO_75_PERCENT("video_75_percent"),
    }

    data class PlayStory(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "STORY_PLAY",
            adTraceKey = "",
            params = mapOf("contentTitle" to contentTitle),
        )

    data class CompleteStory(val contentTitle: String) :
        AppAnalyticsEvents(
            firebaseKey = "STORY_COMPLETE",
            adTraceKey = "",
            params = mapOf("contentTitle" to contentTitle),
        )

    data class StoryPlayFailed(val error: String) :
        AppAnalyticsEvents(
            firebaseKey = "STORY_ERROR",
            adTraceKey = "",
            params = mapOf("errorType" to error),
        )
}
