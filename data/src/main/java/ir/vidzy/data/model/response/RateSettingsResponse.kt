package ir.vidzy.data.model.response

data class RateSettingsResponse(
    val episodeNumberThatAllowedUserToRate: Int,
    val watchTimeThatAllowedUserToRate: Int
)