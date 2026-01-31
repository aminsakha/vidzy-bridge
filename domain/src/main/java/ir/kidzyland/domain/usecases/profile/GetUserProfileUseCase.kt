package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.repositories.IProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(): Flow<User?> {
        return profileRepository.getProfile()
    }
}
