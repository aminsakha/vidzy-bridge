package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.ProfileDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.GuestCredit
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.repositories.IProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val profileDataSource: ProfileDataSource
) : IProfileRepository {

    override fun isLoggedIn(): Boolean {
        return profileDataSource.isLoggedIn()
    }

    override suspend fun isMe(userId: Long): Boolean {
        return profileDataSource.isMe(userId)
    }

    override fun getProfile(updateFromServer: Boolean): Flow<Result<User>> {
        return profileDataSource.getProfile(updateFromServer)
    }


    override suspend fun updateProfile(): Result<Unit> = profileDataSource.updateProfile()


    override suspend fun updateProfile(
        newName: String,
        newAge: Int,
        newAvatar: String?
    ): Result<Unit> {
        return profileDataSource.updateProfile(newName, newAge, newAvatar)
    }

    override suspend fun getAvatars(): Result<List<AvatarCategory>> {
        return profileDataSource.getAvatars()
    }

    override suspend fun getAvatarsForLogin(): Result<List<Avatar>> {
        return profileDataSource.getAvatarsListForGuest()
    }

    override suspend fun addGuestPlayedStory(
        deviceId: String
    ): Result<Boolean> {
        return profileDataSource.addGuestPlayedStory(deviceId)
    }

    override suspend fun askForGuestCredit(
        deviceId: String
    ): Result<GuestCredit> {
        return profileDataSource.askForGuestCredit(deviceId)
    }

    override suspend fun logout(): Result<Unit> {
        return profileDataSource.logout()
    }

    override fun isOnBoardingPageHasShown(): Boolean {
        return profileDataSource.isOnBoardingPageHasShown()
    }

    override fun setOnBoardingPageHasShown(shown: Boolean) {
        profileDataSource.setOnBoardingPageHasShown(shown)
    }

    override fun isMusicMute(): Boolean = profileDataSource.isMusicMute()

    override fun setMusicMute(mute: Boolean) = profileDataSource.setMusicMute(mute)

    override fun getGuestPlayedStoryCount(): Int = profileDataSource.getGuestPlayedStoryCount()

    override fun setGuestPlayedStoryCount(playedCount: Int) {
        profileDataSource.setGuestPlayedStoryCount(playedCount)
    }

    override fun getGuestPlayLimitCount(): Int = profileDataSource.getGuestPlayLimitCount()

    override fun setGuestPlayLimitCount(limitCount: Int) {
        profileDataSource.setGuestPlayLimitCount(limitCount)
    }

    override fun getAdvertisingId(): String? = profileDataSource.getAdvertisingId()


    override fun setAdvertisingId(advertingId: String?) {
        profileDataSource.setAdvertisingId(advertingId)
    }


    override fun setNightMode(mode: String) {
        profileDataSource.setNightMode(mode)
    }

    override fun getNightMode(): String = profileDataSource.getNightMode()

    override fun setStartDay(timeString: String) {
        profileDataSource.setStartDay(timeString)
    }

    override fun getStartDay(): String =
        profileDataSource.getStartDay()

    override fun setEndDay(timeString: String) {
        profileDataSource.setEndDay(timeString)
    }

    override fun getEndDay(): String =
        profileDataSource.getEndDay()

}