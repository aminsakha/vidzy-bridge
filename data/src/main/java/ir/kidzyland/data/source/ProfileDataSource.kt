package ir.kidzyland.data.source

import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedProfileDataSource
import ir.kidzyland.data.source.remote.RemoteProfileDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ProfileDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
    private val remoteProfileDataSource: RemoteProfileDataSource,
    private val cachedProfileDataSource: CachedProfileDataSource,
) {

    fun isLoggedIn(): Boolean {
        return storyPreferences.isUserLoggedIn()
    }

    /**
     * Profile
     */
    fun getProfile(updateFromServer: Boolean): Flow<Result<User>> {
        return flow {
            val cachedData = cachedProfileDataSource.getUserProfile()
            emit(cachedData)
            if (updateFromServer) {
                if (isLoggedIn()) {
                    val remoteData = remoteProfileDataSource.getUserProfile()
                    emit(remoteData)
                } else {
                    emit(Result.Error(Error.NotLoggedIn))
                }
            }
        }
    }


    /**
     * Logout
     */

    suspend fun logout(): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        val response = remoteProfileDataSource.revokeToken()
        if (response is Result.Success) {
            removeUserData()
        }
        return response
    }

    /**
     * remove user data after logout
     */
    private suspend fun removeUserData() {
        storyPreferences.clearAll()
        userDAO.removeTable()
    }

    fun isOnBoardingPageHasShown(): Boolean {
        return storyPreferences.onBoardingPageHasShown
    }

    fun setOnBoardingPageHasShown(shown: Boolean) {
        storyPreferences.onBoardingPageHasShown = shown
    }

    fun isMusicMute(): Boolean = storyPreferences.isBackgroundMusicMute

    fun setMusicMute(mute: Boolean) {
        storyPreferences.isBackgroundMusicMute = mute
    }

    fun setNightMode(mode: String) {
        storyPreferences.nightMode = mode
    }

    fun getNightMode(): String {

        return storyPreferences.nightMode!!
    }

    fun setStartDay(timeString: String) {
        storyPreferences.startDay = timeString
    }

    fun getStartDay(): String {
        return storyPreferences.startDay!!
    }

    fun setEndDay(timeString: String) {
        storyPreferences.endDay = timeString
    }

    fun getEndDay(): String {
        return storyPreferences.endDay!!
    }

}