package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class SetZypodSubscriptionDialogSkippedUseCase @Inject constructor(
    private val repository: ISubscriptionRepository
) {
    operator fun invoke(isSkipped: Boolean) {
        repository.setZypodSubscriptionDialogSkipped(isSkipped)
    }
}