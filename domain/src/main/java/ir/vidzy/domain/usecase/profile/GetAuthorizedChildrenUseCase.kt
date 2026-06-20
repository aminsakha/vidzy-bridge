package ir.vidzy.domain.usecase.profile

import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull

class GetAuthorizedChildrenUseCase
@Inject
constructor(
    private val profileRepository: IProfileRepository,
    private val getUserProfileUseCase: GetUserProfileUseCase,
) {

    private var childLoginSsoId: Long = 0

    suspend operator fun invoke(): Result<List<User>> {
        return getAuthorizedChildren()
    }

    private suspend fun getAuthorizedChildren(): Result<List<User>> {
        getProfile()
        return when (val response = profileRepository.getAuthorizedChildren()) {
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
