package ir.vidzy.app.feature.subscriptions.subscriptionplans.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionPlanItemModel
import ir.vidzy.app.util.extension.toCurrency

@Composable
fun SubscriptionPlanItem(
    data: SubscriptionPlanItemModel,
    onItemClick: (SubscriptionPlanItemModel) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(6.dp),
                ambientColor = Color.Black.copy(alpha = 0.2f),
                spotColor = Color.Black.copy(alpha = 0.2f)
            )
            .background(VidzyTheme.colors.primaryContainer)
            .clickable { onItemClick(data) }
            .padding(vertical = 10.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Absolute.SpaceBetween
    ) {

        Text(
            text = data.name,
            style = VidzyTheme.typography.labelMedium,
            color = VidzyTheme.colors.textOnSurface,
        )

        if (data.isDiscountPrice)
            Text(
                text = stringResource(
                    R.string.subscription_plan_price,
                    data.afterDiscountPrice.toCurrency()
                ),
                style = VidzyTheme.typography.labelMedium,
                color = VidzyTheme.colors.textBrand
            )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_edit_profile_arrow),
                tint = VidzyTheme.colors.textBrand,
                modifier = Modifier.rotate(180f),
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(18.dp))

            Text(
                text = stringResource(R.string.subscription_plan_price, data.price.toCurrency()),
                style = VidzyTheme.typography.labelMedium,
                color = VidzyTheme.colors.textBrand,
                textDecoration = if (data.isDiscountPrice) TextDecoration.LineThrough
                else TextDecoration.None
            )
        }
    }
}

@Preview
@Composable
private fun SubscriptionPlanItemPreview() {
    val fakeSubscriptionPlans = listOf(
        SubscriptionPlanItemModel(
            id = 1L,
            name = "اشتراک ماهانه",
            price = 99000,
            isDiscountPrice = true,
            cafeBazarProductId = "monthly_plan_bazaar",
            myketProductId = "monthly_plan_myket",
            productId = 101L,
            afterDiscountPrice = 88000,
            taxRate = 10f
        ),
        SubscriptionPlanItemModel(
            id = 2L,
            name = "اشتراک سه ماهه",
            price = 249000,
            cafeBazarProductId = "quarterly_plan_bazaar",
            myketProductId = "quarterly_plan_myket",
            productId = 102L,
            afterDiscountPrice = 88000,
            taxRate = 10f
        ),
        SubscriptionPlanItemModel(
            id = 3L,
            name = "اشتراک سالانه",
            price = 799000,
            cafeBazarProductId = "yearly_plan_bazaar",
            myketProductId = "yearly_plan_myket",
            productId = 103L,
            afterDiscountPrice = 88000,
            taxRate = 10f
        ),
    )

    ProvideVidzyTheme {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(fakeSubscriptionPlans.size) {
                SubscriptionPlanItem(
                    data = fakeSubscriptionPlans[it],
                    onItemClick = {}
                )
            }
        }
    }
}