package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.usecase.favorite.GetFavouritesAndCacheUseCase
import javax.inject.Inject

class LoginAuthorizedChildUseCase @Inject constructor(
    private val repository: IAuthRepository,
    private val getFavouritesAndCacheUseCase: GetFavouritesAndCacheUseCase
) {
    suspend operator fun invoke(childSSOId: Long, deviceId: String?): Result<Boolean> {
        return getFavoriteAndCache(childSSOId, deviceId)
    }

    private suspend fun getFavoriteAndCache(childSSOId: Long, deviceId: String?): Result<Boolean> =
        when (val result = repository.loginAuthorizedChild(childSSOId, deviceId)) {
            is Result.Success -> {
                getFavouritesAndCacheUseCase()
                Result.Success(result.data)
            }

            is Result.Error -> Result.Error(result.error)
        }
}