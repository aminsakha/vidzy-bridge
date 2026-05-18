package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.ISubscriptionRepository
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull

class UpdateSubscriptionStatusUseCase
@Inject
constructor(
    private val repository: ISubscriptionRepository,
    private val getUserProfileUseCase: GetUserProfileUseCase,
) {
    suspend operator fun invoke(): Result<Long> {
        val profile =
            runCatching { getUserProfileUseCase().firstOrNull() }
                .getOrNull()

        if (profile?.isAuthorized == true) {
            val cachedSubscriptionTimeEnds = repository.getSubscriptionTimeEnds()
            val activeAccessTimeEnds = maxOf(cachedSubscriptionTimeEnds, System.currentTimeMillis() + 1)
            return Result.Success(activeAccessTimeEnds)
        }

        return repository.updateSubscriptionStatus()
    }
}
