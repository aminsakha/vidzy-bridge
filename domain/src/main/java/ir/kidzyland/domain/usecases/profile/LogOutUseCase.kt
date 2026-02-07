package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class LogOutUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    suspend operator fun invoke() = profileRepository.logout()
}
