package ir.vidzy.data.source

import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UpdateInfo
import javax.inject.Inject


class UpdateDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val updateApiService: UpdateApiService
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
                val item = response.body.result?.get(0)
                item?.let {
                    return Result.Success(it.toDomain(currentVersionCode))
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