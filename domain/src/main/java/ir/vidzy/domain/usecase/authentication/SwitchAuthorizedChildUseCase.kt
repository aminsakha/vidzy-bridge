package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class SwitchAuthorizedChildUseCase @Inject constructor(private val repository: IAuthRepository) {
    suspend operator fun invoke(childSSOId: Long, deviceId: String?): Result<String> {
        return repository.switchAuthorizedChild(childSSOId, deviceId)
    }
}