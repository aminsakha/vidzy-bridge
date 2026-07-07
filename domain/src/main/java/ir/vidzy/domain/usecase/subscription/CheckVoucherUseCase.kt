package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class CheckVoucherUseCase @Inject constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(
        voucherHash: String,
        subscriptionPlans: List<Subscription>
    ): Result<List<Subscription>> {
        return checkVoucher(voucherHash, subscriptionPlans)
    }

    private suspend fun checkVoucher(
        voucherHash: String,
        subscriptionPlans: List<Subscription>
    ): Result<List<Subscription>> {
        return when (val result = repository.checkVoucher(voucherHash)) {
            is Result.Success -> {
                val data = result.data

                if (data.active.not())
                    return Result.Error(Error.AlreadyUsed)

                Result.Success(
                    calculatePricesAfterVoucher(
                        subscriptionPlans = subscriptionPlans,
                        discountPercent = data.discountPercentage.toFloat(),
                        voucherHash = voucherHash,
                        ignoreSubscriptionPlans = data.ignoreSubscriptionPlans.toSet()
                    )
                )
            }

            is Result.Error -> Result.Error(result.error)
        }
    }

    private fun calculatePricesAfterVoucher(
        subscriptionPlans: List<Subscription>?,
        ignoreSubscriptionPlans: Set<Int>,
        discountPercent: Float,
        voucherHash: String,
    ): List<Subscription> {
        val subscriptions = subscriptionPlans ?: return emptyList()

        return subscriptions.map { item ->
            if (
                ignoreSubscriptionPlans.isNotEmpty() &&
                item.productId.toInt() !in ignoreSubscriptionPlans
            ) {
                item.copy()
            } else {
                val discountPrice = (item.price * discountPercent / 100).toInt()

                item.copy(
                    price = item.price,
                    afterDiscountPrice = discountPrice,
                    voucher = voucherHash,
                    isDiscountPrice = true
                )
            }
        }
    }
}
