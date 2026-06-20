package ir.vidzy.tv.common.util

import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.model.SubscriptionDetailItemModel

val subscriptionDetailItem =
    listOf(
        SubscriptionDetailItemModel(
            title = R.string.subscription_detail_offline_watch_text,
            icon = R.drawable.ic_offline_watch,
        ),
        SubscriptionDetailItemModel(
            title = R.string.subscription_detail_unlimited_watch_text,
            icon = R.drawable.ic_unlim_watch,
        ),
        SubscriptionDetailItemModel(
            title = R.string.subscription_detail_no_ads_text,
            icon = R.drawable.ic_no_ads,
        ),
    )
