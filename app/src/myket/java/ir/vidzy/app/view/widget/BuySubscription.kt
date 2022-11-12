package ir.vidzy.app.view.widget

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultRegistry
import ir.myket.billingclient.IabHelper
import ir.vidzy.app.BuildConfig
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import javax.inject.Inject


//myekt
class BuySubscription @Inject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase
) {
    suspend fun activeSubscriptionPlan(
        id: Long,
        voucher: String,
        createRedirectUrl: String,
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?
    ): Result<SubscriptionRequest> {

        val mHelper = IabHelper(context, BuildConfig.IAB_PUBLIC_KEY)
        if (BuildConfig.DEBUG)
            mHelper.enableDebugLogging(true);

        mHelper.startSetup() { iabResult ->

            Log.d("myketinitialization", " successful state : ${iabResult.isSuccess}  ")
            Log.d("myketinitialization", " successful message is  : ${iabResult.message}  ")

            if (mHelper == null)
                Result.Error(Error.Unknown)
            try {
                mHelper.launchPurchaseFlow(
                    context as Activity,
                    "kidzy_vidzy_subscription_1m"
                ) { purchaseResult, purchase ->
                    if (purchaseResult.isSuccess) {
                        Log.d(
                            "myketinitialization",
                            "purchase : ${purchase.originalJson.toString()}"
                        )
                    } else {
                        Log.d("myketinitialization", "launchPurchaseFlow failed : message : ${purchaseResult.message}: ")
                    }
                }

            } catch (e: Exception) {
//                complain("Error launching purchase flow. Another async operation in progress.")
                Log.d("myketinitialization", " successful failed , message is :  ${e.message}  ")

            }

        }
        return Result.Error(Error.Unknown)

    }
}