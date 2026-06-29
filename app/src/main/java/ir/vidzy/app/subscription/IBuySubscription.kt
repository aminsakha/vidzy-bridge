package ir.vidzy.app.subscription

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.vidzy.domain.model.Subscription
import kotlinx.coroutines.flow.StateFlow

interface IBuySubscription {

    val purchaseStatus: StateFlow<MarketStatus>

    suspend fun launchPurchaseFlow(
        context: Context,
        registry: ActivityResultRegistry,
        plan: Subscription,
        voucher: String = ""
    )

    suspend fun checkExistingPurchases(context: Context, plans: List<Subscription>)

    fun consumeProduct(context: Context, token: String)

    fun resetStatus()

    fun dispose()
}
