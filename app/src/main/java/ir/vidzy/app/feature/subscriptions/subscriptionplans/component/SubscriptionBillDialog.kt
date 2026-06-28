package ir.vidzy.app.feature.subscriptions.subscriptionplans.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.util.extension.toCurrency

@Composable
fun SubscriptionBillDialog(
    data: SubscriptionBillModel,
    onDismissRequest: () -> Unit
) {

    VidzyCommonDialog(
        confirmButtonText = stringResource(R.string.subscription_voucher_action_button),
        size = VidzyDialogSize.Medium,
        onDismissRequest = onDismissRequest,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.subscription_plan_price,
                            data.price.toCurrency()
                        ),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand,
                    )

                    Text(
                        text = ":${data.name}",
                        style = VidzyTheme.typography.titleSmall,
                        color = VidzyTheme.colors.textOnSurface
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .background(VidzyTheme.colors.borderVariant)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.subscription_plan_price,
                            data.discountPrice.toCurrency()
                        ),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )

                    Text(
                        text = stringResource(R.string.subscription_invoice_discount_label),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .background(VidzyTheme.colors.borderVariant)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.subscription_plan_price,
                            data.taxPrice.toCurrency()
                        ),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )

                    Text(
                        text = stringResource(R.string.subscription_voucher_tax_title),
                        style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                        color = VidzyTheme.colors.textBrand
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .background(VidzyTheme.colors.borderVariant)
                )

                Text(
                    text = stringResource(
                        R.string.subscription_final_payment_price,
                        data.finalPrice.toCurrency()
                    ),
                    style = VidzyTheme.typography.titleMedium,
                    color = VidzyTheme.colors.textOnSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp)
                        .background(VidzyTheme.colors.primaryContainer)
                        .padding(vertical = 10.dp)
                )

            }
        }
    )
}

@Preview
@Composable
private fun VidzyCommonDialogPreview() {
    ProvideVidzyTheme {
        SubscriptionBillDialog(
            data = SubscriptionBillModel(
                id = 0,
                productId = 0,
                marketProductId = "",
                name = "اشتراک یک ماهه",
                price = 25000,
                afterDiscountPrice = 20000,
                taxRate = 10f
            ),
            onDismissRequest = {}
        )
    }
}
