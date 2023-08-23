package ir.vidzy.data.model.response


data class SettingItem(
    val limitedWatchTimeInMinutes: Int?,
    val enableSendSMS: Boolean?,
    val periodTypeSendingSMS: String?,
    val password: String?
)