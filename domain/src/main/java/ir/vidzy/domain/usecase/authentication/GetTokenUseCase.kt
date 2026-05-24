package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class GetTokenUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(): String? = authRepository.getToken()
}
