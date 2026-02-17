package ir.vidzy.data.model.response

data class PremiumPolicySettingsDto(
    val allowedEpisodeNumber: Int,
    val allowedWatchTimeFilm: Int,
    val isEnablePremiumPolicy: Boolean
)
