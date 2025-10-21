package ir.kidzyland.data.source

import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.data.api.UpdateApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import javax.inject.Inject

class UpdateDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val updateApiService: UpdateApiService,
    private val cacher: Cacher
) {

    /**
     * Get last app version data from server and check to see is there an update exist or not?
     *
     */

    suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo> {
        return if (storyPreferences.updateCheckedOnce) {
            if (cacher.updateResponseCacheExists())
                cacher.getUpdateResponse()?.let {
                    if (it.isForceUpdate)
                        return Result.Success(it)
                }

            return Result.Error(Error.CheckedOnce)
        } else {
            when (val response = updateApiService.checkForUpdate()) {
                is NetworkResponse.Success -> {
                    storyPreferences.updateCheckedOnce = true
                    val item = response.body.result?.get(0)
                    item?.let {
                        val info = it.toDomain(currentVersionCode)
                        updateUserChangedSliderTimerCount(info.userChangedSliderTimerCount)
                        cacher.saveUpdateResponse(info)
                        return Result.Success(info)
                    }

                    return Result.Error(Error.Unknown)
                }

                else -> {
                    Result.Error(Error.Unknown)
                }
            }
        }
    }


    private fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        timerCount?.let {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }


    fun resetUpdateCheckFlag() {
        storyPreferences.updateCheckedOnce = false
    }


}