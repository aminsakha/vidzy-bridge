package ir.kidzyland.data.source

import ir.kidzyland.data.api.UpdateApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.data.util.mapFirstOrError
import ir.kidzyland.data.util.onResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.UpdateInfo
import javax.inject.Inject

class UpdateDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val updateApiService: UpdateApiService,
    private val cacher: Cacher
) : BaseDataSource {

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
            updateApiService.checkForUpdate()
                .onResponse {
                    storyPreferences.updateCheckedOnce = true
                    val info = it?.result?.first()?.toDomain(currentVersionCode)
                    info?.let {
                        updateUserChangedSliderTimerCount(info.userChangedSliderTimerCount)
                        cacher.saveUpdateResponse(info)
                    }
                }
                .mapFirstOrError(
                    getList = { it.result },
                    mapOne = {
                        it.toDomain(currentVersionCode)
                    }
                )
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