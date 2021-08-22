package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class SubscriptionRepositoryUseCase @Inject constructor(private val iSubscriptionRepository: ISubscriptionRepository) {

    suspend fun getSubscriptionStatus() = iSubscriptionRepository.getSubscriptionStatus()

    suspend fun getAllSubscriptionPlans(page: Int = 0, pageSize: Int = 100) = iSubscriptionRepository.getAllSubscriptionPlans(page, pageSize)

    suspend fun activeSubscriptionPlan(planId: Long, redirectUri: String) = iSubscriptionRepository.activeSubscriptionPlan(planId, redirectUri)

}