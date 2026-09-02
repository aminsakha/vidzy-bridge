package ir.vidzy.tv.subscription.planList.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.model.SubscriptionModel
import kotlinx.collections.immutable.ImmutableList

@Composable
fun SubscriptionList(
    subscriptionPlans: ImmutableList<SubscriptionModel>,
    onItemClick: (plan: SubscriptionModel) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.subscription_product_list_unlimited_time_title_text),
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary,
        )

        LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            items(subscriptionPlans.size) {
                SubscriptionListItem(subscriptionPlans[it]) { plane -> onItemClick(plane) }
            }
        }
    }
}
