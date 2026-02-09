package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class UpdateUserProfileUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    suspend operator fun invoke(): Result<Unit> {
        return profileRepository.updateUserProfile()
    }
}
