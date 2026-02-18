package ir.vidzy.data.model.response

import ir.vidzy.domain.model.UpdateInfo

data class UpdateInfoDto(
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

internal fun UpdateInfoDto.toDomain(
    currentVersionCode: Int,
    isForceUpdate: Boolean,
    needForceLogout: Boolean
): UpdateInfo {
    val isUpdateReady = try {
        lastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        leastVersion.toInt() > currentVersionCode || isForceUpdate
    } catch (e: Exception) {
        false
    }

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title, description, link, newFeatures, podBoxLink, needForceLogout = needForceLogout
    )
}
