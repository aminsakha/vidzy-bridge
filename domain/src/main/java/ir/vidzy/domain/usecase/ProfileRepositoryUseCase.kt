package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject

class ProfileRepositoryUseCase @Inject constructor(private val profileRepository: IProfileRepository) {

    fun isLoggedIn() = profileRepository.isLoggedIn()

    fun getProfile(needUpdated: Boolean) = profileRepository.getProfile(needUpdated)

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?) = profileRepository.updateProfile(newName, newAge, newAvatar)

    suspend fun getAvatars() = profileRepository.getAvatars()

    suspend fun getAvatarsForLogin() = profileRepository.getAvatarsForLogin()

    fun getSavedMobileNumber() = profileRepository.getSavedMobileNumber()

    fun getSupportNumber() = profileRepository.getSupportNumber()


    /**
     * setting
     */
    fun settingIconIsClicked(): Boolean {
        return profileRepository.settingIconIsClicked()
    }

    fun setSettingIconIsClicked() {
        profileRepository.setSettingIconIsClicked()
    }

}