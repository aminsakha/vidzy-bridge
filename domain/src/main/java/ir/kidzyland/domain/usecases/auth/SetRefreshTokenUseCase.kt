package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class SetRefreshTokenUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(refreshToken: String) =
        authRepository.setRefreshToken(refreshToken = refreshToken)
}
