package ir.vidzy.data.model.response

data class PremiumPolicySettingsResponse(
    val allowedEpisodeNumber: Int,
    val allowedWatchTimeFilm: Int,
    val isEnablePremiumPolicy: Boolean
)