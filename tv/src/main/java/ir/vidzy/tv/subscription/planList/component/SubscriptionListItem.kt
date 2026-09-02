package ir.vidzy.tv.subscription.planList.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.model.SubscriptionModel

@Composable
fun SubscriptionListItem(data: SubscriptionModel, onItemClick: (plan: SubscriptionModel) -> Unit) {

    Column(
        modifier =
            Modifier
                .padding(horizontal = 10.dp)
                .padding(top = 20.dp)
                .width(180.dp)
                .tvFocusableScale()
                .noRippleClick { onItemClick(data) }
                .clip(RoundedCornerShape(4.dp))
                .background(VidzyTheme.colors.primaryContainer)
                .padding(horizontal = 10.dp)
                .padding(vertical = 15.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = data.name,
            style = VidzyTheme.typography.labelMedium,
            color = VidzyTheme.colors.surfaceCardDesktop,
        )

        Text(
            text = data.formatBalanceBeforeDiscount(),
            style =
                VidzyTheme.typography.labelMedium.copy(
                    textDecoration =
                        if (data.discountPrice != 0) TextDecoration.LineThrough
                        else TextDecoration.None
                ),
            color = VidzyTheme.colors.textBrand,
            modifier = Modifier.padding(top = 14.dp),
        )

        if (data.discountPrice != 0)
            Text(
                text = data.formatBalanceAfterDiscount(),
                style = VidzyTheme.typography.labelMedium,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier.padding(top = 8.dp),
            )
    }
}
