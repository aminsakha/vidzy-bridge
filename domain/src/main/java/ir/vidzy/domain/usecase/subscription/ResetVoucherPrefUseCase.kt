package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class ResetVoucherPrefUseCase @Inject constructor(private val repository: ISubscriptionRepository) {
    operator fun invoke() {
        repository.resetVoucherPref()
    }
}