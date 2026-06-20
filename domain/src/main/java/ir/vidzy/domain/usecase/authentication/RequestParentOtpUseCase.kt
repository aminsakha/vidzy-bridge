package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import javax.inject.Inject

class RequestParentOtpUseCase
@Inject
constructor(
    private val repository: IAuthRepository,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase,
) {
    suspend operator fun invoke(parentPhoneNumber: String): Result<Int> {
        updateSubscriptionStatusUseCase()
        return repository.requestOtpForParent(parentPhoneNumber)
    }
}
