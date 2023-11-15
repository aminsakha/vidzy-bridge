package ir.vidzy.data.source

import android.util.Log
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.GeneralSettingResponse
import ir.vidzy.data.model.response.UpdateInfoResponse
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import javax.inject.Inject


class UpdateDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val cacher: Cacher,
    private val updateApiService: UpdateApiService,
    private val authRepositoryUseCase: AuthRepositoryUseCase
) {

    /**
     * Get last app version data from server and check to see is there an update exist or not?
     *
     */

    suspend fun checkForUpdate(currentVersionCode: Int, flavor: String): Result<UpdateInfo> {
        if (vidzyPreferences.updateCheckedOnce) {
            if (cacher.updateResponseCacheExists())
                cacher.getUpdateResponse()?.let {
                    if (it.isForceUpdate)
                        return Result.Success(it)
                }

            return Result.Error(Error.CheckedOnce)
        }

        return when (val response = updateApiService.checkForUpdate(flavor)) {
            is NetworkResponse.Success -> {
                vidzyPreferences.updateCheckedOnce = true
                response.body.result?.get(0)?.let {
                    Log.d("response", "response is : ${it} and ${it.premiumPolicySettings}")

                    // support calling number
                    vidzyPreferences.supportNumber = it.supportNumber

                    // premium policy parameters
                    vidzyPreferences.allowedWatchTimeFilm =
                        (it.premiumPolicySettings.allowedWatchTimeFilm / 60).toString()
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
                        authRepositoryUseCase.revokeToken()

                    return handleUpdateResponse(it, currentVersionCode, needForceLogout)
                }
                return Result.Error(Error.Unknown)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun handleUpdateResponse(
        updateInfo: GeneralSettingResponse,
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
                authRepositoryUseCase.revokeToken()
                isForceUpdate = true
            }
        }

        // set default video quality
        vidzyPreferences.defaultVideoQuality =
            updateInfo.defaultQuality ?: run { vidzyPreferences.guestToken!! }
        val info = updateInfo.toDomain(currentVersionCode, isForceUpdate, needForceLogout)
        cacher.saveUpdateResponse(info)

        return Result.Success(info)
    }


    suspend fun resetUpdateCheckFlag() {
        vidzyPreferences.updateCheckedOnce = false
    }

    suspend fun setAppParameters(versionName: String, versionCode: Int) {
        vidzyPreferences.versionName = versionName
        vidzyPreferences.appVersion = versionCode
    }


    fun isDeletedProgressiveDownloaderFiles() = vidzyPreferences.isDeletedProgressiveDownloaderFiles

    fun setDeletedProgressiveDownloaderFiles() {
        vidzyPreferences.isDeletedProgressiveDownloaderFiles = true
    }

}