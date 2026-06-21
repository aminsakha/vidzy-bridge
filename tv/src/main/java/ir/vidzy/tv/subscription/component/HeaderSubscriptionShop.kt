package ir.vidzy.tv.subscription.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.util.subscriptionDetailItem

@Composable
fun HeaderSubscriptionShop() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_subs_header),
            contentDescription = null,
            modifier = Modifier
                .height(117.dp)
                .width(220.dp)
                .size(200.dp),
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
            items(subscriptionDetailItem.size) { SubscriptionDescItem(subscriptionDetailItem[it]) }
        }
    }
}
