package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AddSavedRefreshTokenUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    operator fun invoke(token: String, name: String?) =
        authRepository.addSavedRefreshToken(token, name)
}
