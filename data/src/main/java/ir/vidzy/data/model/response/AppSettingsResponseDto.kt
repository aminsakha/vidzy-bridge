package ir.vidzy.data.model.response

data class AppSettingsResponseDto(
    val clearDataOnUpdate: String?,
    val forceLogoutFlag: Boolean,
    val forceLogoutId: Int,
    val lastVersion: String,
    val leastVersion: String
)