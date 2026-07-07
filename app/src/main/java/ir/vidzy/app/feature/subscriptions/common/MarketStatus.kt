package ir.vidzy.app.feature.subscriptions.common

import android.content.Context
import ir.vidzy.domain.model.Subscription

sealed interface MarketStatus {
    data object Idle : MarketStatus
    data object Loading : MarketStatus
    data class Success(val context: Context, val purchaseToken: String, val plan: Subscription) :
        MarketStatus

    data class Error(val message: String?) : MarketStatus
    data object Consumed : MarketStatus
    data class NotPurchased(val context: Context) : MarketStatus
}
