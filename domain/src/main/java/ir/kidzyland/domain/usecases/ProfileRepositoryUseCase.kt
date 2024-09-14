package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class ProfileRepositoryUseCase @Inject constructor(private val profileRepository: IProfileRepository) {

    /**
     * Me
     */

    fun isOnBoardingPageHasShown() = profileRepository.isOnBoardingPageHasShown()

    fun setOnBoardingPageHasShown(shown: Boolean) {
        profileRepository.setOnBoardingPageHasShown(shown)
    }

    fun isLoggedIn() = profileRepository.isLoggedIn()

    suspend fun isMe(userId: Long) = profileRepository.isMe(userId)

    fun getProfile(updateFromServer: Boolean = false) =
        profileRepository.getProfile(updateFromServer)


    suspend fun updateProfile() = profileRepository.updateProfile()

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?) =
        profileRepository.updateProfile(newName, newAge, newAvatar)

    suspend fun getAvatars() = profileRepository.getAvatars()

    suspend fun getAvatarsForLogin() = profileRepository.getAvatarsForLogin()

    suspend fun logout() = profileRepository.logout()

    fun isMusicMute(): Boolean = profileRepository.isMusicMute()

    fun setMusicMute(mute: Boolean) = profileRepository.setMusicMute(mute)


    //////////////////////////////
    fun getGuestPlayedStoryCount(): Int = profileRepository.getGuestPlayedStoryCount()

//    private fun setGuestPlayedStoryCount(playedCount: Int) {
//        profileRepository.setGuestPlayedStoryCount(playedCount)
//    }

    fun getGuestPlayLimitCount(): Int = profileRepository.getGuestPlayLimitCount()

    fun setGuestPlayLimitCount(limitCount: Int) {
        profileRepository.setGuestPlayLimitCount(limitCount)
    }

//    fun addOneToGuestPlayedStory() {
//        setGuestPlayedStoryCount(getGuestPlayedStoryCount() + 1)
//    }

//    fun getGuestPlayRemainCount(): Int = profileRepository.getGuestPlayRemainCount()


    /////////////////////////////////


    suspend fun addGuestPlayedStory(deviceId: String) =
        profileRepository.addGuestPlayedStory(deviceId)

    suspend fun askForGuestCredit(deviceId: String) = profileRepository.askForGuestCredit(deviceId)


    fun setNightMode(mode: String) = profileRepository.setNightMode(mode)

    fun getNightMode(): String = profileRepository.getNightMode()

    fun setStartDay(timeString: String) = profileRepository.setStartDay(timeString)

    fun getStartDay(): String = profileRepository.getStartDay()

    fun setEndDay(timeString: String) = profileRepository.setEndDay(timeString)

    fun getEndDay(): String = profileRepository.getEndDay()

}