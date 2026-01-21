package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class RequestParentOtpUseCase @Inject constructor(private val repository: IAuthRepository) {
    suspend operator fun invoke(parentPhoneNumber: String): Result<Int> {
        return repository.requestOtpForParent(parentPhoneNumber)
    }
}