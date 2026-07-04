package ir.vidzy.tv.subscription.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.tv.common.model.SubscriptionDetailItemModel

@Composable
fun SubscriptionDescItem(data: SubscriptionDetailItemModel) {

    Column(
        modifier = Modifier.padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(data.icon),
            contentDescription = null,
            tint = VidzyTheme.colors.onPrimary,
            modifier = Modifier.size(25.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(data.title),
            style = VidzyTheme.typography.labelSmall,
            color = VidzyTheme.colors.textOnPrimary,
        )
    }
}
