package ir.vidzy.app.view.widget

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest

interface IBuySubscription {

    suspend fun activeSubscriptionPlan(
        selectedPlan: SubscriptionModel,
        voucher: String,
        createRedirectUrl: String,
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?,
    ): Result<SubscriptionRequest>

}