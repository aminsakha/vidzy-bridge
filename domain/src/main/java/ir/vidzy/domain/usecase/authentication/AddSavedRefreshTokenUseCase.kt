package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class AddSavedRefreshTokenUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    operator fun invoke(token: String, name: String?) =
        authRepository.addSavedRefreshToken(token, name)
}
