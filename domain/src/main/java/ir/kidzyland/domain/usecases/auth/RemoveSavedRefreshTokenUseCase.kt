package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class RemoveSavedRefreshTokenUseCase
@Inject
constructor(private val authRepository: IAuthRepository) {
    operator fun invoke(token: String) = authRepository.removeSavedRefreshToken(token)
}
