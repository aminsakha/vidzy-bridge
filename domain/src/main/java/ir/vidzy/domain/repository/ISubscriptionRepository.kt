package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PeriodType
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest

interface ISubscriptionRepository {

    suspend fun getSubscriptionStatus(): Result<Long>

    suspend fun getAllSubscriptionPlans(page: Int, pageSize: Int) : Result<List<Subscription>>

    suspend fun activeSubscriptionPlan(planId: Long, redirectUri: String) : Result<SubscriptionRequest>

}