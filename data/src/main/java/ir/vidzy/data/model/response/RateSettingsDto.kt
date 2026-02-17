package ir.vidzy.data.model.response

data class RateSettingsDto(
    val episodeNumberThatAllowedUserToRate: Int,
    val watchTimeThatAllowedUserToRate: Int
)
