package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class LoginAuthorizedChildUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    suspend operator fun invoke(
        ssoId: Long,
        deviceId: String,
    ) = authRepository.loginAuthorizedChild(
        ssoId,
        deviceId,
    )
}
