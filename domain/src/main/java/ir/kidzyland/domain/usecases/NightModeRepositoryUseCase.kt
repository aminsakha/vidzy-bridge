package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class NightModeRepositoryUseCase @Inject constructor(private val profileRepository: IProfileRepository) {

    fun setNightMode(mode: String) = profileRepository.setNightMode(mode)

    fun getNightMode(): String = profileRepository.getNightMode()

}