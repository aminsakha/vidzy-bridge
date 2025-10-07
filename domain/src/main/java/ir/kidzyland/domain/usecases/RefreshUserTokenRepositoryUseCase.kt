package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class RefreshUserTokenRepositoryUseCase @Inject constructor(private val iAuthRepository: IAuthRepository) {

    /**
     * token
     */

    fun getToken(): String? = iAuthRepository.getToken()

    suspend fun refreshToken(): Result<String> = iAuthRepository.refreshToken()

}