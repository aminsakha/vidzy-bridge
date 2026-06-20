package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class ValidateMyketPaymentUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime: Long,
    ): Result<Boolean> {
        return repository.validateMyketPaymentAndActivatePodSubscription(
            id,
            myketProductId,
            purchaseToken,
            remainedTime,
        )
    }
}
