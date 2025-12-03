package ir.vidzy.data.model.response

data class UpdateInfoResponseDto(
    //update configs
    val lastVersion: String,
    val leastVersion: String,
    val title: String,
    val description: String,
    val link: String,
    val podBoxLink: String,
    val newFeatures: MutableList<String>,
    val clearDataOnUpdate: String?,
    // app configs
    val defaultQuality: String?,
    val guestToken: String,
    val forceLogoutId: Long,
    val forceLogoutFlag: Boolean,
    val allowedEpisodeNumber: Long,
    val allowedWatchTimeFilm: Long,
    val howMuchMinutesShouldFilmWatchTimeToBeSentToBackend: Long,
    val supportNumber: String
)