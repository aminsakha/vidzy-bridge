package ir.vidzy.domain.usecase.profile

import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetUserProfileUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(): Flow<User?> {
        return profileRepository.getUserProfile()
    }
}
