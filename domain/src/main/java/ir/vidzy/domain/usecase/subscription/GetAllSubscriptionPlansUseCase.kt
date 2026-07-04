package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class GetAllSubscriptionPlansUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(page: Int = 0, pageSize: Int = 100): Result<List<Subscription>> {
        return repository.getAllSubscriptionPlans(page, pageSize)
    }
}
