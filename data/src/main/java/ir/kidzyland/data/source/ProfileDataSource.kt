package ir.kidzyland.data.source

import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.local.ProfileLocalDataSource
import ir.kidzyland.data.source.remote.ProfileRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProfileDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
    private val profileRemoteDataSource: ProfileRemoteDataSource,
    private val profileLocalDataSource: ProfileLocalDataSource,
) : BaseDataSource {

    /**
     * Profile
     */
    fun getProfile(): Flow<User?> = profileLocalDataSource.getUserProfile()

    suspend fun updateUserProfile(): Result<Unit> = profileRemoteDataSource.updateUserProfile()


    /**
     * Logout
     */

    suspend fun logout(): Result<Unit> {
        val result = requireLogin {
            profileRemoteDataSource.revokeToken()
        }
        if (result is Result.Success) {
            removeUserData()
        }
        return result
    }

    /**
     * remove user data after logout
     */
    private suspend fun removeUserData() {
        storyPreferences.clearAll()
        userDAO.removeTable()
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

}
