package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class CheckAndActiveZypodSubscriptionUseCase @Inject constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(): Result<Boolean> {
        return repository.checkAndActiveZypodCollaborationSubscription()
    }
}