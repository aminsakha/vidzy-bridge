package ir.vidzy.app.feature.subscriptions.successpayment.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.common.component.RowKyValue
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel

@Composable
fun SubscriptionPaymentReceipt(
    modifier: Modifier = Modifier,
    data: SubscriptionPaymentReceiptModel
) {
    VidzyDialog(
        modifier = modifier
            .fillMaxWidth(),
        sizeMode = DialogSizeMode.WrapHeight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            RowKyValue(
                key = stringResource(R.string.subscription_payment_tracking_code_text),
                value = data.trackingCode
            )

            RowKyValue(
                modifier = Modifier.padding(top = 12.dp),
                key = stringResource(R.string.subscription_payment_amount_paid_text),
                value = data.amountPaid
            )

            RowKyValue(
                modifier = Modifier.padding(top = 12.dp),
                key = stringResource(R.string.subscription_payment_product_type_text),
                value = data.productName
            )

            Text(
                text = stringResource(R.string.subscription_activate_time_text),
                style = VidzyTheme.typography.titleMedium,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Preview
@Composable
private fun SubscriptionPaymentReceiptPreview() {
    ProvideVidzyTheme {
        SubscriptionPaymentReceipt(
            data = SubscriptionPaymentReceiptModel(
                trackingCode = "237453453",
                amountPaid = "27500 تومان",
                productName = "اشتراک یک ماهه"
            )
        )
    }
}