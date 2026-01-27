package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class IsUserLoggedInUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(): Boolean = authRepository.isLoggedIn()
}
