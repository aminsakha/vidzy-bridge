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

    fun isMusicMute(): Boolean =
        profileRepository.isMusicMute()

    fun setMusicMute(mute : Boolean)  =
        profileRepository.setMusicMute(mute)

}