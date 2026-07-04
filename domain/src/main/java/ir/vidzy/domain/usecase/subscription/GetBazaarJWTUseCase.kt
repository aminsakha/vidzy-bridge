package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class GetBazaarJWTUseCase @Inject constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String,
    ): String? {
        return repository.getBazaarJWT(subscriptionPlanId, bazarProductId, voucher)
    }
}
