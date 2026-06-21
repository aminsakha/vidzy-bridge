package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.repositories.IAuthRepository
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull

class GetAuthorizedChildrenUseCase
@Inject
constructor(
    private val authRepository: IAuthRepository,
    private val getUserProfileUseCase: GetUserProfileUseCase,
) {

    private var childLoginSsoId: Long = 0

    suspend operator fun invoke(): Result<List<User>> {
        return getAuthorizedChildren()
    }

    private suspend fun getAuthorizedChildren(): Result<List<User>> {
        getProfile()
        return when (val response = authRepository.getAuthorizedChildren()) {
            is Result.Success -> {
                if (response.data.isEmpty()) return Result.Error(Error.EmptyResult)

                if (
                    response.data.size == 1 && response.data.firstOrNull()?.ssoId == childLoginSsoId
                )
                    return Result.Error(Error.EmptyResult)

                Result.Success(response.data.filter { it.ssoId != childLoginSsoId })
            }

            is Result.Error -> Result.Error(response.error)
        }
    }

    private suspend fun getProfile() {
        childLoginSsoId = getUserProfileUseCase().firstOrNull()?.ssoId ?: 0
    }
}
