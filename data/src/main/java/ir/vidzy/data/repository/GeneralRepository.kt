package ir.vidzy.data.repository

import ir.vidzy.data.datasource.local.BannerLocalDataSource
import ir.vidzy.data.datasource.local.GeneralLocalDataSource
import ir.vidzy.data.datasource.remote.BannerRemoteDataSource
import ir.vidzy.data.datasource.remote.GeneralRemoteDataSource
import ir.vidzy.data.extension.mapResultOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.repository.IGeneralRepository
import java.util.Date
import javax.inject.Inject

class GeneralRepository @Inject constructor(
    private val generalRemoteDataSource: GeneralRemoteDataSource,
    private val generalLocalDataSource: GeneralLocalDataSource,
    private val bannerRemoteDataSource: BannerRemoteDataSource,
    private val bannerLocalDataSource: BannerLocalDataSource
) : IGeneralRepository {

    override suspend fun refreshBannersAtStartup(): Result<Unit> {
        return when (val response = bannerRemoteDataSource.getBanners()) {
            is Result.Success -> {
                bannerLocalDataSource.replaceAll(response.data)
                Result.Success(Unit)
            }

            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun getAboutUsText(): Result<String> =
        generalRemoteDataSource.getAboutUsText()

    override suspend fun getPrivacyText(): Result<String> =
        generalRemoteDataSource.getPrivacyText()

    override suspend fun checkForPromotion(): Result<Banner> =
        bannerLocalDataSource.getPromotion()

    override fun seeThePromotion(id: String) {
        generalLocalDataSource.seenPromotion(id)
    }

    override fun setMusicState(isMute: Boolean) {
        generalLocalDataSource.setMusicState(isMute)
    }

    override fun readMusicState(): Boolean =
        generalLocalDataSource.readMusicState()

    override suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> =
        generalRemoteDataSource.reportCrash(
            title,
            stacktrace,
            appVersion,
            androidVersion,
            deviceModel,
            deviceBrand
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

    /** update */
    override suspend fun checkForUpdate(
        currentVersionCode: Int,
        flavor: String
    ): Result<UpdateInfo> {
        if (generalLocalDataSource.updateCheckedOnce()) {
            if (generalLocalDataSource.updateResponseCacheExists())
                generalLocalDataSource.getUpdateResponse()?.let {
                    if (it.isForceUpdate)
                        return Result.Success(it)
                }

            return Result.Error(Error.CheckedOnce)
        }
        return generalRemoteDataSource.checkForUpdate(flavor)
            .mapResultOrError {
                generalLocalDataSource.setAppInfo(
                    supportNumber = it.supportNumber ?: "",
                    allowedWatchTimeFilm = (it.premiumPolicySettings.allowedWatchTimeFilm).toString(),
                    allowedEpisodeNumber = it.premiumPolicySettings.allowedEpisodeNumber.toString()
                )
                // send watch time interval
                if (it.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend > 0)
                    generalLocalDataSource.setMinWatchTimeForBackend(
                        it.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend.toLong()
                    )
                //check forceLogoutId with preference forceLogoutId
                var needForceLogout = false
                if (it.appSettings.forceLogoutFlag && it.appSettings.forceLogoutId.toLong() != generalLocalDataSource.getForceLogoutId()) {
                    generalLocalDataSource.setForceLogoutId(it.appSettings.forceLogoutId.toLong())
                    needForceLogout = true
                }

                generalLocalDataSource.handleUpdateResponse(it, currentVersionCode, needForceLogout)
            }
    }

    override fun resetCheckUpdateFlag() {
        generalLocalDataSource.resetUpdateCheckFlag()
    }

    override fun setAppParameters(versionName: String, versionCode: Int) {
        generalLocalDataSource.setAppParameters(versionName, versionCode)
    }
}
