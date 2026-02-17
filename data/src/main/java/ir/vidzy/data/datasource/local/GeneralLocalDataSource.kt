package ir.vidzy.data.datasource.local

import ir.kidzy.logger.Logger
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.GeneralSettingResponseDto
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.model.UpdateInfo
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeneralLocalDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val cacher: Cacher
) {

    // 20 days interval
    private val DONT_SHOW_INTERVAL: Long = 259200000

    // 3 days interval
    private val REMEMBER_ME_INTERVAL: Long = 1728000000

    fun userNotLoggedIn(): Boolean = vidzyPreferences.userNotLoggedIn()

    fun getSupportNumber(): String = vidzyPreferences.supportNumber ?: ""

    fun updateCheckedOnce(): Boolean = vidzyPreferences.updateCheckedOnce

    fun updateResponseCacheExists(): Boolean = cacher.updateResponseCacheExists()

    fun getForceLogoutId(): Long = vidzyPreferences.forceLogoutId

    suspend fun getUpdateResponse(): UpdateInfo? = cacher.getUpdateResponse()

    fun seenPromotion(id: String) {
        vidzyPreferences.lastSeenPromotion = id
    }

    fun setMusicState(isMute: Boolean) {
        vidzyPreferences.backgroundMusicState = isMute
    }

    fun readMusicState(): Boolean {
        return vidzyPreferences.backgroundMusicState
    }

    fun setRememberMeDate(newDate: Date) {
        vidzyPreferences.rememberMeDateRate = newDate.time
    }

    fun setDontShowDate(newDate: Date) {
        vidzyPreferences.dontShowDateRate = newDate.time
    }

    fun resetUpdateCheckFlag() {
        vidzyPreferences.updateCheckedOnce = false
    }

    fun setAppParameters(versionName: String, versionCode: Int) {
        vidzyPreferences.versionName = versionName
        vidzyPreferences.appVersion = versionCode
    }

    fun setAppInfo(
        supportNumber: String,
        allowedWatchTimeFilm: String,
        allowedEpisodeNumber: String
    ) {
        vidzyPreferences.supportNumber = supportNumber
        vidzyPreferences.allowedWatchTimeFilm = allowedWatchTimeFilm
        vidzyPreferences.allowedEpisodeNumber = allowedEpisodeNumber
    }

    fun setMinWatchTimeForBackend(time: Long) {
        vidzyPreferences.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend = time
    }

    fun setForceLogoutId(id: Long) {
        vidzyPreferences.forceLogoutId = id
    }

    fun dontShowConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "dontShowConditionPassed : ${vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL}" +
                    "System.currentTimeMillis() : ${System.currentTimeMillis()}"
        )
        return vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL > System.currentTimeMillis()
    }

    fun rememberMeConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "rememberMeConditionPassed : ${vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL}" +
                    "System.currentTimeMillis() : ${System.currentTimeMillis()}"
        )
        return vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL > System.currentTimeMillis()
    }

    suspend fun handleUpdateResponse(
        updateInfo: GeneralSettingResponseDto,
        currentVersionCode: Int,
        needForceLogout: Boolean
    ): UpdateInfo {
        val clearDataVersion =
            updateInfo.appSettings.clearDataOnUpdate?.toIntOrNull() ?: 0

        val shouldForceLogout =
            vidzyPreferences.isUserLoggedIn() &&
                    currentVersionCode < clearDataVersion

        val isForceUpdate = shouldForceLogout || needForceLogout

        vidzyPreferences.defaultVideoQuality =
            updateInfo.defaultQuality.orEmpty()

        val info = updateInfo.toDomain(
            currentVersionCode = currentVersionCode,
            isForceUpdate = isForceUpdate,
            needForceLogout = shouldForceLogout || needForceLogout
        )

        cacher.saveUpdateResponse(info)
        return info
    }
}