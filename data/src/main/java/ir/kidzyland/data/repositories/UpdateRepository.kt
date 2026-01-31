package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.UpdateRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Update
import ir.kidzyland.domain.repositories.IUpdateRepository
import javax.inject.Inject

class UpdateRepository @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val updateRemoteDataSource: UpdateRemoteDataSource,
) : BaseRepository, IUpdateRepository {

    private var cachedUpdate: Update? = null

    override suspend fun checkForUpdate(currentVersionCode: Int): Result<Update> {
        cachedUpdate?.let {
            return Result.Success(it)
        }
        val result = updateRemoteDataSource.checkForUpdate(currentVersionCode)
        if (result is Result.Success) {
            val info = result.data
            updateUserChangedSliderTimerCount(info.userChangedSliderTimerCount)
            cachedUpdate = info
        }
        return result
    }

    private fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        timerCount?.let {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }
}
