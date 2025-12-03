package ir.vidzy.data.model.response


data class SettingItemResponseDto(
    val inAppPresenceLimitationHourPerDay: Int?,
    val enableSendSMS: Boolean?,
    val periodTypeSendingSMS: String?,
    val password: String?
)