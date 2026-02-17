package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class SetRefreshTokenUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(refreshToken: String) =
        authRepository.setRefreshToken(refreshToken = refreshToken)
}
