package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IBaseRepository
import javax.inject.Inject

class BaseRepositoryUseCase @Inject constructor(private val iBaseRepository: IBaseRepository) {

    suspend fun getAboutUsText() = iBaseRepository.getAboutUsText()

    suspend fun getPrivacyText() = iBaseRepository.getPrivacyText()

    suspend fun checkForPromotion() = iBaseRepository.checkForPromotion()

    fun seeThePromotion(id: String) = iBaseRepository.seeThePromotion(id)

    fun setMusicState(isMute: Boolean) = iBaseRepository.setMusicState(isMute)

    fun readMusicState(): Boolean = iBaseRepository.readMusicState()

}