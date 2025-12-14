package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class ProfileRepositoryUseCase @Inject constructor(private val profileRepository: IProfileRepository) {

    /**
     * Me
     */

    fun isLoggedIn() = profileRepository.isLoggedIn()

    fun getUserProfile(updateFromServer: Boolean = false) =
        profileRepository.getProfile(updateFromServer)

    suspend fun logout() = profileRepository.logout()

    fun isMusicMute(): Boolean = profileRepository.isMusicMute()

    fun setMusicMute(mute: Boolean) = profileRepository.setMusicMute(mute)

    fun setNightMode(mode: String) = profileRepository.setNightMode(mode)

    fun getNightMode(): String = profileRepository.getNightMode()

}
