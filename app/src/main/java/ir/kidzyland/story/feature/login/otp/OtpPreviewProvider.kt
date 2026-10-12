package ir.kidzyland.story.feature.login.otp

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

internal data class OtpPreviewScenario(
    val name: String,
    val state: OtpContract.State,
)

internal class OtpPreviewProvider : PreviewParameterProvider<OtpPreviewScenario> {
    override val values = sequenceOf(
        OtpPreviewScenario(
            name = "کد تأیید - پیش‌فرض",
            state = OtpContract.State(
                phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                isSessionInitialized = true,
                remainingSeconds = 97,
                formattedCountdown = "01 : 37",
                canResend = false,
            ),
        ),
        OtpPreviewScenario(
            name = "کد تأیید - واردشده",
            state = OtpContract.State(
                phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                otpCode = "123456",
                isSessionInitialized = true,
                remainingSeconds = 27,
                formattedCountdown = "00 : 27",
                canSubmit = true,
                canResend = false,
            ),
        ),
        OtpPreviewScenario(
            name = "کد تأیید - خطا",
            state = OtpContract.State(
                phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                otpCode = "123",
                isSessionInitialized = true,
                remainingSeconds = 45,
                formattedCountdown = "00 : 45",
                hasOtpError = true,
                canResend = false,
            ),
        ),
        OtpPreviewScenario(
            name = "کد تأیید - ارسال مجدد",
            state = OtpContract.State(
                phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                isSessionInitialized = true,
            ),
        ),
        OtpPreviewScenario(
            name = "کد تأیید - در حال بارگذاری",
            state = OtpContract.State(
                phoneNumber = "۰۹۱۲۳۴۵۶۷۸۹",
                otpCode = "123456",
                isSessionInitialized = true,
                remainingSeconds = 27,
                formattedCountdown = "00 : 27",
                isLoading = true,
                canResend = false,
            ),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
