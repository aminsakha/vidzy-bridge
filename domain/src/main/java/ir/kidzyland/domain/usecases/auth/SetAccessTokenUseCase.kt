package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class SetAccessTokenUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(accessToken: String) = authRepository.setAccessToken(accessToken)
}
