package ir.vidzy.app.feature.subscriptions.subscriptionPlans.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.subscriptionPlans.model.SubscriptionDetailItemModel

private val subscriptionDetailItem =
    listOf(
        SubscriptionDetailItemModel(
            title = R.string.subscription_detail_offline_watch_text,
            icon = R.drawable.ic_watching_without_internet,
        ),
        SubscriptionDetailItemModel(
            title = R.string.subscription_detail_unlimited_watch_text,
            icon = R.drawable.ic_unlimited_watching,
        ),
        SubscriptionDetailItemModel(
            title = R.string.subscription_detail_no_ads_text,
            icon = R.drawable.ic_no_ads,
        ),
    )

@Composable
fun SubscriptionHeader(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_subscription_yellow),
            contentDescription = null,
            modifier = Modifier
                .height(97.dp)
                .width(156.5.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.subscription_detail_shop_title_text),
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.subscription_detail_shop_desc_text),
            style = VidzyTheme.typography.titleSmall,
            color = VidzyTheme.colors.textOnPrimary,
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            items(subscriptionDetailItem.size) {
                SubscriptionDescItem(
                    subscriptionDetailItem[it]
                )
            }
        }
    }
}

@Preview
@Composable
private fun SubscriptionHeaderPreview() {
    ProvideVidzyTheme {
        SubscriptionHeader()
    }
}