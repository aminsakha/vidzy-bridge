package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetUserProfileUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(): Flow<User?> {
        return profileRepository.getProfile()
    }
}
