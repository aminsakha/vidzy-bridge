package ir.vidzy.data.source

import android.util.Log
import ir.kidzy.logger.Logger
import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.extension.getOrNull
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapFirstOrError
import ir.vidzy.data.extension.mapLastOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.body.CrashReportBodyDto
import ir.vidzy.data.model.response.GeneralSettingResponseDto
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.usecase.authentication.LogoutUseCase
import java.util.Date
import javax.inject.Inject

class GeneralDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val generalApiService: GeneralApiService,
    private val cacher: Cacher,
    private val updateApiService: UpdateApiService,
    private val logoutUseCase: LogoutUseCase
) : BaseDataSource() {

    suspend fun getAboutUsText(): Result<String> =
        generalApiService.getAboutUs()
            .mapLastOrError(
                getList = { it.result },
                mapOne = { it.description.toString() }
            )

    suspend fun getPrivacyText(): Result<String> =
        generalApiService.getPrivacyPolicy()
            .mapLastOrError(
                getList = { it.result },
                mapOne = { it.description.toString() }
            )

    suspend fun getPromotion(): Result<Banner> =
        generalApiService.getPromotionBanner()
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { it.toDomain() }
            )

    fun seenPromotion(id: String) {
        vidzyPreferences.lastSeenPromotion = id
    }

    fun setMusicState(isMute: Boolean) {
        vidzyPreferences.backgroundMusicState = isMute
    }

    fun readMusicState(): Boolean {
        return vidzyPreferences.backgroundMusicState
    }

    /**
     * Send Crash data to the server
     */
    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> =
        generalApiService.reportCrash(
            CrashReportBodyDto(
                title = title,
                body = stacktrace,
                appVersion = appVersion,
                androidVersion = androidVersion,
                deviceModel = deviceModel,
                deviceBrand = deviceBrand
            )
        ).mapSuccessOrError()

    /**
     * get user ip
     */
    suspend fun getUserPublicIpAddress(): Result<String> {

        try {
            val ip = generalApiService.getPublicIpAddress()
            Logger.d("getUserPublicIpAddress", "user ip is  $ip")
            return Result.Success(ip)
        } catch (e: Exception) {
            Logger.d("getUserPublicIpAddress", "Exception  is  ${e.message}")
            return Result.Error(Error.NotFound)
        }

    }

    suspend fun isUsingIranianIp(): Result<Boolean> {
        try {
            val ip = generalApiService.getPublicIpAddress()
            Logger.d("getUserPublicIpAddress", "user ip is  $ip")
            val countryCode =
                generalApiService.isUsingIranianIp(baseUrl = "https://api.ipbase.com/v1/json/$ip").country_code
            Logger.d("getUserPublicIpAddress", "countryCode is  $countryCode")
            return Result.Success(countryCode == "IR")
        } catch (e: Exception) {
            Logger.d("getUserPublicIpAddress", "Exception  is  ${e.message}")
            return Result.Error(Error.NotFound)
        }
    }

    fun getSupportNumber(): String {
        return vidzyPreferences.supportNumber?.let {
            it
        } ?: kotlin.run {
            ""
        }
    }

    /** rate */
    // 20 days interval
    private val DONT_SHOW_INTERVAL: Long = 259200000

    // 3 days interval
    private val REMEMBER_ME_INTERVAL: Long = 1728000000

    suspend fun isUserAllowedToRate(marketType: String): Result<Boolean> =
        requireLogin(::userNotLoggedIn) {
            if (dontShowConditionPassed())
                return@requireLogin Result.Error(Error.Unknown)

            if (rememberMeConditionPassed())
                return@requireLogin Result.Error(Error.Unknown)

            generalApiService.isUserAllowedToRate(marketType)
                .mapEntityOrError(
                    getOne = { it.singleResult ?: false },
                    mapOne = { it }
                )
        }

    fun setRememberMeDate(newDate: Date) {
        vidzyPreferences.rememberMeDateRate = newDate.time
    }

    fun setDontShowDate(newDate: Date) {
        vidzyPreferences.dontShowDateRate = newDate.time
    }

    private fun dontShowConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "dontShowConditionPassed : ${vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL}" +
                    "System.currentTimeMillis() : ${System.currentTimeMillis()}"
        )
        return vidzyPreferences.dontShowDateRate + DONT_SHOW_INTERVAL > System.currentTimeMillis()
    }

    private fun rememberMeConditionPassed(): Boolean {
        Logger.d(
            "isUserAllowedToRate",
            "rememberMeConditionPassed : ${vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL}" +
                    "System.currentTimeMillis() : ${System.currentTimeMillis()}"
        )
        return vidzyPreferences.rememberMeDateRate + REMEMBER_ME_INTERVAL > System.currentTimeMillis()
    }

    /** Get last app version data from server and check to see is there an update exist or not? */

    suspend fun checkForUpdate(currentVersionCode: Int, flavor: String): Result<UpdateInfo> {
        if (vidzyPreferences.updateCheckedOnce) {
            if (cacher.updateResponseCacheExists())
                cacher.getUpdateResponse()?.let {
                    if (it.isForceUpdate)
                        return Result.Success(it)
                }

            return Result.Error(Error.CheckedOnce)
        }

        return updateApiService.checkForUpdate(flavor)
            .mapFirstOrError(
                getList = { it.result },
                mapOne = {
                    Log.d("response", "response is : ${it} and ${it.premiumPolicySettings}")

                    // support calling number
                    vidzyPreferences.supportNumber = it.supportNumber

                    // premium policy parameters
                    vidzyPreferences.allowedWatchTimeFilm =
                        (it.premiumPolicySettings.allowedWatchTimeFilm).toString()
                    vidzyPreferences.allowedEpisodeNumber =
                        it.premiumPolicySettings.allowedEpisodeNumber.toString()

                    // send watch time interval
                    if (it.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend > 0)
                        vidzyPreferences.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend =
                            it.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend.toLong()

                    //check forceLogoutId with preference forceLogoutId
                    var needForceLogout = false
                    if (it.appSettings.forceLogoutFlag && it.appSettings.forceLogoutId.toLong() != vidzyPreferences.forceLogoutId) {
                        vidzyPreferences.forceLogoutId = it.appSettings.forceLogoutId.toLong()
                        //log out
                        needForceLogout = true
                    }

                    if (needForceLogout)
                        logoutUseCase()

                    handleUpdateResponse(it, currentVersionCode, needForceLogout).getOrNull()
                }
            )
    }

    private suspend fun handleUpdateResponse(
        updateInfo: GeneralSettingResponseDto,
        currentVersionCode: Int,
        needForceLogout: Boolean
    ): Result<UpdateInfo> {
        var isForceUpdate = false
        if (vidzyPreferences.isUserLoggedIn()) {
            // first check for clear data
            val clearDataVersion = try {
                updateInfo.appSettings.clearDataOnUpdate?.toInt() ?: kotlin.run { 0 }
            } catch (e: Exception) {
                0
            }

            if (currentVersionCode < clearDataVersion) {
                // remove data
                logoutUseCase()
                isForceUpdate = true
            }
        }

        // set default video quality
        vidzyPreferences.defaultVideoQuality =
            updateInfo.defaultQuality ?: ""
        val info = updateInfo.toDomain(currentVersionCode, isForceUpdate, needForceLogout)
        cacher.saveUpdateResponse(info)

        return Result.Success(info)
    }


    fun resetUpdateCheckFlag() {
        vidzyPreferences.updateCheckedOnce = false
    }

    fun setAppParameters(versionName: String, versionCode: Int) {
        vidzyPreferences.versionName = versionName
        vidzyPreferences.appVersion = versionCode
    }

}