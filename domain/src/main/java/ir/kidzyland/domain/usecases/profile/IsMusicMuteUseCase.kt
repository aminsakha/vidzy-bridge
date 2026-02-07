package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class IsMusicMuteUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(): Boolean = profileRepository.isMusicMute()
}
