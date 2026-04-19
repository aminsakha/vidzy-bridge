package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class GetZypodSubscriptionDialogSkippedUseCase @Inject constructor(
    private val repository: ISubscriptionRepository
) {
    operator fun invoke(): Boolean = repository.isZypodSubscriptionDialogSkipped()
}