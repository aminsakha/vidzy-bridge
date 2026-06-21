package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class ActiveSubscriptionPlanUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(
        selectedPlan: Subscription,
        voucher: String,
        redirectUri: String,
        sendLinkToParent: Boolean,
    ): Result<SubscriptionRequest> {
        return repository.activeSubscriptionPlan(
            selectedPlan.id,
            voucher,
            redirectUri,
            sendLinkToParent,
        )
    }
}
