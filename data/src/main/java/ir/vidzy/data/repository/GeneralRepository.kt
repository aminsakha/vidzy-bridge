package ir.vidzy.data.repository

import ir.vidzy.data.datasource.local.GeneralLocalDataSource
import ir.vidzy.data.datasource.remote.GeneralRemoteDataSource
import ir.vidzy.data.extension.mapResultOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.RemoteConfigInfo
import ir.vidzy.domain.repository.IGeneralRepository
import java.util.Date
import javax.inject.Inject

class GeneralRepository
@Inject
constructor(
    private val generalRemoteDataSource: GeneralRemoteDataSource,
    private val generalLocalDataSource: GeneralLocalDataSource,
) : IGeneralRepository {

    private var updateInfo: RemoteConfigInfo? = null

    override suspend fun refreshBannersAtStartup(): Result<Unit> {
        return when (val response = generalRemoteDataSource.getBanners()) {
            is Result.Success -> {
                generalLocalDataSource.replaceAll(response.data)
                Result.Success(Unit)
            }

            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun getAboutUsText(): Result<String> = generalRemoteDataSource.getAboutUsText()

    override suspend fun getPrivacyText(): Result<String> = generalRemoteDataSource.getPrivacyText()

    override suspend fun checkForPromotion(): Result<Banner> = generalLocalDataSource.getPromotion()

    override fun seeThePromotion(id: String) {
        generalLocalDataSource.seenPromotion(id)
    }

    override fun setMusicState(isMute: Boolean) {
        generalLocalDataSource.setMusicState(isMute)
    }

    override fun readMusicState(): Boolean = generalLocalDataSource.readMusicState()

    override suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ): Result<Unit> =
        generalRemoteDataSource.reportCrash(
            title,
            stacktrace,
            appVersion,
            androidVersion,
            deviceModel,
            deviceBrand,
        )

    override suspend fun isUsingIranianIp(): Result<Boolean> =
        generalRemoteDataSource.isUsingIranianIp()

    override fun getSupportNumber(): String = generalLocalDataSource.getSupportNumber()

    /** rate */
    override fun setRememberMeDate(newDate: Date) {
        generalLocalDataSource.setRememberMeDate(newDate)
    }

    override fun setDontShowDate(newDate: Date) {
        generalLocalDataSource.setDontShowDate(newDate)
    }

    override suspend fun isUserAllowedToRate(marketType: String): Result<Boolean> =
        requireLogin(generalLocalDataSource::userNotLoggedIn) {
            if (generalLocalDataSource.dontShowConditionPassed())
                return@requireLogin Result.Error(Error.Unknown)

            if (generalLocalDataSource.rememberMeConditionPassed())
                return@requireLogin Result.Error(Error.Unknown)

            generalRemoteDataSource.isUserAllowedToRate(marketType)
        }

    /** remote config */
    override suspend fun getRemoteConfig(
        currentVersionCode: Int,
        flavor: String,
    ): Result<RemoteConfigInfo> {

        updateInfo?.let { updateInfo ->
            return if (updateInfo.isForceUpdate) {
                Result.Success(updateInfo)
            } else {
                Result.Error(Error.CheckedOnce)
            }
        }

        return generalRemoteDataSource.getRemoteConfig(flavor).mapResultOrError {
            val appSettings = it.appSettings
            generalLocalDataSource.setAppInfo(
                supportNumber = it.sharedSetting?.supportNumber ?: "",
                allowedWatchTimeFilm =
                    (it.premiumPolicySettings?.allowedWatchTimeFilm ?: 0).toString(),
                allowedEpisodeNumber = generalLocalDataSource.getAllowedEpisodeNumber(),
            )
            // send watch time interval
            if ((it.sharedSetting?.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend ?: 0) > 0)
                generalLocalDataSource.setMinWatchTimeForBackend(
                    (it.sharedSetting?.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend ?: 0)
                        .toLong()
                )
            // check forceLogoutId with preference forceLogoutId
            var needForceLogout = false
            if (
                (appSettings?.forceLogoutFlag == true) &&
                    (appSettings.forceLogoutId ?: 0L) != generalLocalDataSource.getForceLogoutId()
            ) {
                generalLocalDataSource.setForceLogoutId(appSettings.forceLogoutId ?: 0L)
                needForceLogout = true
            }

            val clearDataVersion = appSettings?.clearDataOnUpdate?.toIntOrNull() ?: 0

            val shouldForceLogout =
                generalLocalDataSource.isUserLoggedIn() && currentVersionCode < clearDataVersion

            val isForceUpdate = shouldForceLogout || needForceLogout

            val info =
                it.toDomain(
                    currentVersionCode = currentVersionCode,
                    isForceUpdate = isForceUpdate,
                    needForceLogout = shouldForceLogout || needForceLogout,
                )
            updateInfo = info

            it.sharedSetting
                ?.defaultQuality
                ?.takeIf { quality -> quality.isNotBlank() }
                ?.let { quality -> generalLocalDataSource.setDefaultVideoQuality(quality) }

            return@mapResultOrError info
        }
    }

    override fun resetCheckUpdateFlag() {
        updateInfo = null
    }

    override fun setAppParameters(versionName: String, versionCode: Int) {
        generalLocalDataSource.setAppParameters(versionName, versionCode)
    }
}
