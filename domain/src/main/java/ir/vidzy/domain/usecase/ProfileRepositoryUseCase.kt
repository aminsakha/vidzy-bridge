package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject

class ProfileRepositoryUseCase @Inject constructor(private val profileRepository: IProfileRepository) {

    fun isLoggedIn() = profileRepository.isLoggedIn()

    fun getUserProfile(needUpdated: Boolean) = profileRepository.getUserProfile(needUpdated)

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