package ir.vidzy.app.market

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.vidzy.app.model.SubscriptionUiModel
import ir.vidzy.app.model.toDomain
import ir.vidzy.app.subscription.IBuySubscription
import ir.vidzy.app.subscription.MarketStatus
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.subscription.ActiveSubscriptionPlanUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class BuySubscription @Inject constructor(
    private val activeSubscriptionPlanUseCase: ActiveSubscriptionPlanUseCase
) : IBuySubscription {

    private val _purchaseStatus = MutableStateFlow<MarketStatus>(MarketStatus.Idle)
    override val purchaseStatus = _purchaseStatus.asStateFlow()

    override suspend fun launchPurchaseFlow(
        context: Context,
        registry: ActivityResultRegistry,
        plan: SubscriptionUiModel,
        voucher: String
    ) {
        _purchaseStatus.value = MarketStatus.Loading

        val result = activeSubscriptionPlanUseCase(
            plan.toDomain(),
            voucher,
            "",
            false
        )

        _purchaseStatus.value = when (result) {
            is Result.Success -> MarketStatus.Success(result.data.paymentURL.orEmpty(), plan)
            is Result.Error -> MarketStatus.Error(result.error.message)
        }
    }

    override suspend fun checkExistingPurchases(
        context: Context,
        plans: List<SubscriptionUiModel>
    ) {
        _purchaseStatus.value = MarketStatus.NotPurchased
    }

    override fun consumeProduct(context: Context, token: String) {
        _purchaseStatus.value = MarketStatus.Consumed
    }

    override fun resetStatus() {
        _purchaseStatus.value = MarketStatus.Idle
    }

    override fun dispose() = Unit
}
