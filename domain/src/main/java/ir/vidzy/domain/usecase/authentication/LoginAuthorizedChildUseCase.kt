package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.usecase.favorite.GetFavouritesAndCacheUseCase
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import javax.inject.Inject

class LoginAuthorizedChildUseCase
@Inject
constructor(
    private val repository: IAuthRepository,
    private val getFavouritesAndCacheUseCase: GetFavouritesAndCacheUseCase,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase,
) {
    suspend operator fun invoke(childSSOId: Long, deviceId: String?): Result<Boolean> {
        return when (val result = repository.loginAuthorizedChild(childSSOId, deviceId)) {
            is Result.Success -> handleSuccessfulChildLogin(result.data)
            is Result.Error -> Result.Error(result.error)
        }
    }

    private suspend fun handleSuccessfulChildLogin(isLoggedIn: Boolean): Result<Boolean> {
        syncPostLoginData()
        return Result.Success(isLoggedIn)
    }

    private suspend fun syncPostLoginData() {
        updateSubscriptionStatusUseCase()
        getFavouritesAndCacheUseCase()
    }
}
