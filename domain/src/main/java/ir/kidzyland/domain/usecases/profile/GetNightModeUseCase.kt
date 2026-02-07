package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class GetNightModeUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(): String = profileRepository.getNightMode()

}
