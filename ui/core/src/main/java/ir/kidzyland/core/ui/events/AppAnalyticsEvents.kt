package ir.kidzyland.core.ui.events

sealed class AppAnalyticsEvents(
    override val firebaseKey: String?,
    override val adTraceKey: String?,
    override val params: Map<String, Any?> = emptyMap(),
) : AnalyticsEventModel() {

    companion object Param {
        const val LOGIN_PREFIX = "login_"
        const val PROFILE_PREFIX = "profile_"
    }

    enum class SourceScreens(val raw: String) {
        HOME("home_screen"),
        DOWNLOAD("download_screen"),
        PROFILE("profile_screen"),
        FAVORITE("favorite_screen"),
        DETAIL("detail_screen"),
        SEARCH("search_screen"),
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
}
