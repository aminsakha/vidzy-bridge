package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.UpdateRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.repositories.IUpdateRepository
import javax.inject.Inject

class UpdateRepository @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val updateRemoteDataSource: UpdateRemoteDataSource,
) : BaseRepository, IUpdateRepository {

    private var cachedUpdateInfo: UpdateInfo? = null

    override suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo> {
        cachedUpdateInfo?.let {
            return Result.Success(it)
        }
        val result = updateRemoteDataSource.checkForUpdate(currentVersionCode)
        if (result is Result.Success) {
            val info = result.data
            updateUserChangedSliderTimerCount(info.userChangedSliderTimerCount)
            cachedUpdateInfo = info
        }
        return result
    }

    private fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        timerCount?.let {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }
}
