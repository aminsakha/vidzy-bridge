package ir.kidzyland.data.source

import ir.kidzyland.data.api.UpdateApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.mapFirstOrError
import ir.kidzyland.data.util.onResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.UpdateInfo
import javax.inject.Inject

class UpdateDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val updateApiService: UpdateApiService,
) : BaseDataSource {

    private var cachedUpdateInfo: UpdateInfo? = null

    /**
     * Get last app version data from server and check to see is there an update exist or not?
     *
     */

    suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo> {
        cachedUpdateInfo?.let {
            return Result.Success(it)
        }
        return updateApiService.checkForUpdate()
            .onResponse {
                val item = it?.result?.get(0)
                item?.let { item ->
                    val info = item.toDomain(currentVersionCode)
                    updateUserChangedSliderTimerCount(info.userChangedSliderTimerCount)
                    cachedUpdateInfo = info
                }
            }
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { item -> item.toDomain(currentVersionCode) },
                emptyError = Error.Unknown,
            )
    }

    private fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        timerCount?.let {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }
}
