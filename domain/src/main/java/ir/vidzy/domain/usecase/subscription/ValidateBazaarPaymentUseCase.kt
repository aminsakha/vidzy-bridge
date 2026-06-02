package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class ValidateBazaarPaymentUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(
        id: Long,
        cafeBazaarProductId: String,
        purchaseToken: String,
        remainedTime: Long,
        voucherHash: String,
    ): Result<Boolean> {
        return repository.validateBazarPaymentAndActivatePodSubscription(
            id,
            cafeBazaarProductId,
            purchaseToken,
            remainedTime,
            voucherHash,
        )
    }
}
