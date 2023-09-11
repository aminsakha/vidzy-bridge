package ir.vidzy.domain.model


data class UserSetting(
    var inAppPresenceLimitationHourPerDay: Int?,
    var enableSendSMS: Boolean?,
    var periodTypeSendingSMS: String?,
    var password: String?
)