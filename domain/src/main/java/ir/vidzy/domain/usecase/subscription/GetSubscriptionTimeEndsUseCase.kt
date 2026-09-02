package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class GetSubscriptionTimeEndsUseCase
@Inject
constructor(private val repository: ISubscriptionRepository) {
    operator fun invoke(): Long {
        return repository.getSubscriptionTimeEnds()
    }
}
