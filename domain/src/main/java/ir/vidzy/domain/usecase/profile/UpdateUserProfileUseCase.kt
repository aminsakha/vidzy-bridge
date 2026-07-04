package ir.vidzy.domain.usecase.profile

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject

class UpdateUserProfileUseCase
@Inject
constructor(private val profileRepository: IProfileRepository) {
    suspend operator fun invoke(): Result<Unit> {
        return profileRepository.updateUserProfile()
    }
}
