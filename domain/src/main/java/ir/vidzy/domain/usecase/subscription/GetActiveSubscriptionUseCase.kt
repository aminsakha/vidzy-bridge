package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetActiveSubscriptionUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    operator fun invoke(needUpdate: Boolean): Flow<Result<PurchasedSubscription>> {
        return repository.getActiveSubscriptionOfUser(needUpdate)
    }
}
