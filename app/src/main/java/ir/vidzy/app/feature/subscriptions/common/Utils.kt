package ir.vidzy.app.feature.subscriptions.common

import android.content.Context
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import ir.vidzy.app.util.extension.isPackageInstalled
import ir.vidzy.app.util.extension.toCurrency
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration

const val FLAVOR_BAZAAR = "bazaar"
const val FLAVOR_MYKET = "myket"
const val FLAVOR_DIRECT = "direct"
const val FLAVOR_PLAY_STORE = "playstore"
const val PACKAGE_BAZAAR = "com.farsitel.bazaar"
const val PACKAGE_MYKET = "ir.mservices.market"

fun createReceipt(bill: SubscriptionBillModel?): SubscriptionPaymentReceiptModel {
    return SubscriptionPaymentReceiptModel(
        trackingCode = System.currentTimeMillis().toString(),
        amountPaid = bill?.finalPrice?.toCurrency() ?: "0",
        productName = bill?.name ?: "اشتراک ویدزی"
    )
}

fun createRedirectUrl(
    bill: SubscriptionBillModel,
    customRedirectUrl: String?,
    entityId: String?
): String {
    val secondsLeft = 0L
    val isFree = bill.finalPrice == 0
    val baseUrl = customRedirectUrl ?: BuildConfig.PAYMENT_REDIRECT_URL

    return "$baseUrl?timeLeft=$secondsLeft&isFree=$isFree&entityId=${entityId.orEmpty()}&name=${bill.name}&price=${bill.finalPrice}&trackingId=${bill.productId}"
}

fun checkMarketInstallation(
    context: Context,
    onAction: (showMarketNotInstalledDialog: Boolean, marketName: Int) -> Unit
): Boolean {
    val (packageName, marketName) = when (BuildConfig.FLAVOR) {
        FLAVOR_BAZAAR -> PACKAGE_BAZAAR to R.string.bazaar
        FLAVOR_MYKET -> PACKAGE_MYKET to R.string.myket
        else -> return true
    }

    return context.isPackageInstalled(packageName).also { isInstalled ->
        if (!isInstalled) {
            onAction(true, marketName)
        }
    }
}

fun Subscription.calculateDuration(): Long {
    val weight = when (periodType) {
        SubscriptionDuration.DAILY -> 24 * 60 * 60 * 1000L
        SubscriptionDuration.MONTHLY -> 30 * 24 * 60 * 60 * 1000L
        SubscriptionDuration.YEARLY -> 365 * 24 * 60 * 60 * 1000L
    }
    return periodCount * weight
}
