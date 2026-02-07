package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class SetNightModeUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(mode: String) = profileRepository.setNightMode(mode)
}
