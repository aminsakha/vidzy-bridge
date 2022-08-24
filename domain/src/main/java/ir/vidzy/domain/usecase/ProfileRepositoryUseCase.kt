package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject

class ProfileRepositoryUseCase @Inject constructor(private val profileRepository: IProfileRepository) {

    fun isLoggedIn() = profileRepository.isLoggedIn()

    suspend fun getProfile() = profileRepository.getProfile()

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?) = profileRepository.updateProfile(newName, newAge, newAvatar)

    suspend fun getAvatars() = profileRepository.getAvatars()

    suspend fun getAvatarsForLogin() = profileRepository.getAvatarsForLogin()

    suspend fun getRemoteProfile() = profileRepository.getRemoteProfile()
}