package ir.vidzy.app.feature.subscriptions.common.model

data class MarketOptions(
    val redirectUrl: String? = null,
    val sendLinkToParent: Boolean = false,
    val entityId: String? = null
)
