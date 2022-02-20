package ir.vidzy.data.source

import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.AuthRepository
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import javax.inject.Inject


class UpdateDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val updateApiService: UpdateApiService,
    private val authRepositoryUseCase: AuthRepositoryUseCase
) {

    /**
     * Get last app version data from server and check to see is there an update exist or not?
     *
     */

    suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo> {
        if (vidzyPreferences.updateCheckedOnce)
            return Result.Error(Error.Unknown)

        return when (val response = updateApiService.checkForUpdate()) {
            is NetworkResponse.Success -> {
                vidzyPreferences.updateCheckedOnce = true
                var isForceUpdate = false
                response.body.result?.get(0)?.let {
                    if (vidzyPreferences.isUserLoggedIn()) {
                        // first check for clear data
                        val clearDataVersion = try {
                            it.clearDataOnUpdate?.toInt() ?: kotlin.run { 0 }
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
                    vidzyPreferences.defaultVideoQuality = it.defaultQuality

                    return Result.Success(it.toDomain(currentVersionCode, isForceUpdate))
                }
                return Result.Error(Error.Unknown)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun resetUpdateCheckFlag() {
        vidzyPreferences.updateCheckedOnce = false
    }


}