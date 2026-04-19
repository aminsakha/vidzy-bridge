package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class RemoveSavedRefreshTokenUseCase
@Inject
constructor(private val authRepository: IAuthRepository) {
    operator fun invoke(token: String) = authRepository.removeSavedRefreshToken(token)
}
