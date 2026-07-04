package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.usecase.favorite.GetFavouritesAndCacheUseCase
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import javax.inject.Inject

class SwitchAuthorizedChildUseCase
@Inject
constructor(
    private val repository: IAuthRepository,
    private val getFavouritesAndCacheUseCase: GetFavouritesAndCacheUseCase,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase,
) {
    suspend operator fun invoke(childSSOId: Long, deviceId: String?): Result<String> {
        return getFavoriteAndCache(childSSOId, deviceId)
    }

    private suspend fun getFavoriteAndCache(childSSOId: Long, deviceId: String?): Result<String> =
        when (val result = repository.switchAuthorizedChild(childSSOId, deviceId)) {
            is Result.Success -> {
                updateSubscriptionStatusUseCase()
                getFavouritesAndCacheUseCase()
                Result.Success(result.data)
            }

            is Result.Error -> Result.Error(result.error)
        }
}
