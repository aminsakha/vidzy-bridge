package ir.kidzyland.data.source

import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedProfileDataSource
import ir.kidzyland.data.source.remote.RemoteProfileDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.GuestCredit
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

class ProfileDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
    private val remoteProfileDataSource: RemoteProfileDataSource,
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val authDataSource: AuthDataSource
) {

    fun isLoggedIn(): Boolean {
        return storyPreferences.isUserLoggedIn()
    }

    suspend fun isMe(userId: Long): Boolean {
        val user = userDAO.getUser()
        user?.let {
            return it.id == userId
        } ?: kotlin.run {
            return false
        }
    }

    /**
     * Profile
     */
    fun getProfile(updateFromServer: Boolean): Flow<Result<User>> {
        return flow {
            val cachedData = cachedProfileDataSource.getUserProfile()
            emit(cachedData)
            if (updateFromServer) {
                if (!isLoggedIn())
                    emit(Result.Error(Error.NotLoggedIn))
                val remoteData = remoteProfileDataSource.getUserProfile()
                emit(remoteData)
            }
        }
    }


    suspend fun updateProfile(): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return remoteProfileDataSource.updateProfile(userDAO)
    }

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return remoteProfileDataSource.updateProfile(newName, newAge, newAvatar, userDAO)
    }


    /**
     * Avatars
     */
    suspend fun getAvatars(): Result<List<AvatarCategory>> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val cacheResult = cachedProfileDataSource.getAvatars()) {
            is Result.Success -> {
                CoroutineScope(Dispatchers.IO).launch { remoteProfileDataSource.getAvatars() }
                cacheResult
            }

            else -> {
                remoteProfileDataSource.getAvatars()
            }
        }
    }

    suspend fun getAvatarsListForGuest(): Result<List<Avatar>> {
        return remoteProfileDataSource.getAvatarsListForGuest()
    }

    suspend fun addGuestPlayedStory(
        deviceId: String
    ): Result<Boolean> {
        return remoteProfileDataSource.addGuestPlayedStory(deviceId)
    }

    suspend fun askForGuestCredit(
        deviceId: String
    ): Result<GuestCredit> {
        return remoteProfileDataSource.askForGuestCredit(deviceId)
    }


    /**
     * Logout
     */
    suspend fun logout(): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        val response = authDataSource.revokeToken(storyPreferences.refreshToken!!)
        if (response is Result.Success) {
            removeUserData()
        }
        return response
    }

    /**
     * save user in database after successful login
     */
    private suspend fun saveUserInDatabase(userEntity: UserEntity) {
        //first remove old user data then save new user
        userDAO.removeTable()
        userDAO.saveUser(userEntity)
    }

    /**
     * remove user data after loagout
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

    fun getAdvertisingId(): String? = storyPreferences.advertisingId

    fun setAdvertisingId(advertingId : String?) {
        storyPreferences.advertisingId = advertingId
    }

    fun getGuestPlayedStoryCount(): Int = storyPreferences.gustPlayedStoryCount

    fun setGuestPlayedStoryCount(count: Int) {
        storyPreferences.gustPlayedStoryCount = count
    }

    fun getGuestPlayLimitCount(): Int = storyPreferences.gustPlayLimitCount

    fun setGuestPlayLimitCount(count: Int) {
        storyPreferences.gustPlayLimitCount = count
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

    fun getEndDay() : String{
        return storyPreferences.endDay!!
    }

}