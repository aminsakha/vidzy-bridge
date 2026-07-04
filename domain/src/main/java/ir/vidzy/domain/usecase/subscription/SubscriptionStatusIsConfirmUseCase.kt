package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class SubscriptionStatusIsConfirmUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    operator fun invoke(): Boolean {
        return repository.subscriptionStatusIsConfirm()
    }
}
