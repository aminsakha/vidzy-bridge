package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class SetAccessTokenUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(accessToken: String) = authRepository.setAccessToken(accessToken)
}
