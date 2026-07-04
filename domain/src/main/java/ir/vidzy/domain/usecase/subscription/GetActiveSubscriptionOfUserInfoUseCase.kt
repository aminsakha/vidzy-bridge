package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class GetActiveSubscriptionOfUserInfoUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(): Result<PurchasedSubscription> {
        return repository.getActiveSubscriptionOfUserInfo()
    }
}
