package ir.kidzyland.story.feature.login.phonenumber

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

internal data class PhoneNumberPreviewScenario(
    val name: String,
    val state: PhoneNumberContract.State,
)

internal class PhoneNumberPreviewProvider : PreviewParameterProvider<PhoneNumberPreviewScenario> {
    override val values = sequenceOf(
        PhoneNumberPreviewScenario(
            name = "شماره موبایل - پیش‌فرض",
            state = PhoneNumberContract.State(isInitialLoading = false),
        ),
        PhoneNumberPreviewScenario(
            name = "شماره موبایل - تکمیل‌شده",
            state = PhoneNumberContract.State(
                mobileNumber = "09123456789",
                isInitialLoading = false,
                canSubmit = true,
            ),
        ),
        PhoneNumberPreviewScenario(
            name = "شماره موبایل - خطا",
            state = PhoneNumberContract.State(
                mobileNumber = "09123",
                hasValidationError = true,
                isInitialLoading = false,
            ),
        ),
        PhoneNumberPreviewScenario(
            name = "شماره موبایل - در حال بارگذاری",
            state = PhoneNumberContract.State(
                mobileNumber = "09123456789",
                isInitialLoading = false,
                isLoading = true,
            ),
        ),
        PhoneNumberPreviewScenario(
            name = "شماره موبایل - غیرفعال",
            state = PhoneNumberContract.State(
                mobileNumber = "09123456789",
                isLoginEnabled = false,
                isInitialLoading = false,
            ),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
