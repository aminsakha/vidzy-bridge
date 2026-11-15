package ir.kidzyland.domain.usecases.profile

import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType
import ir.kidzyland.domain.repositories.IProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(private val profileRepository: IProfileRepository) {
    operator fun invoke(): Flow<User?> {
        return profileRepository.getProfile()
    }

    suspend fun isAuthorizedChild(): Boolean {
        val user = invoke().first()
        return user?.userType == UserType.CHILD && user.isAuthorized
    }
}
