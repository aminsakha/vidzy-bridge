package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class LoginAuthorizedChildUseCase @Inject constructor(private val repository: IAuthRepository) {
    suspend operator fun invoke(childSSOId: Long, deviceId: String?): Result<Boolean> {
        return repository.loginAuthorizedChild(childSSOId, deviceId)
    }
}