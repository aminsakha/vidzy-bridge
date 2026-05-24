package ir.vidzy.tv.subscription

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.HoverPurpleButton
import ir.vidzy.tv.coreUi.component.PurpleButton
import ir.vidzy.tv.coreUi.component.dialogs.BaseDialog
import ir.vidzy.tv.coreUi.component.qrCode.QrCodeGenerator
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.subscription.SubscriptionQrCodeViewModel.Event
import kotlinx.coroutines.delay

@Composable
fun SubscriptionQrCodeDialog(
    url: String?,
    productName: String?,
    price: String?
) {
    val viewModel = hiltViewModel<SubscriptionQrCodeViewModel>()
    val toast = LocalToast.current
    val navigation = LocalNavigation.current

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is Event.Toast -> toast.showToast(event.message)
            Event.NavigateToSubscriptionProfile -> {
                navigation.navigate(Screen.SubscriptionProfile.route) {
                    popUpTo(Screen.SubscriptionQrCodeDialog.route) {
                        inclusive = true
                    }
                }
            }
        }
    }

    SubscriptionQrCodeDialogContent(
        url = url,
        productName = productName,
        price = price,
        onPayed = viewModel::getLastActiveSubscriptionOfUserRemainedTime,
        onDismiss = { navigation.popBackStack() },
        onPayLater = { navigation.popBackStack() }
    )

}

@Composable
fun SubscriptionQrCodeDialogContent(
    url: String?,
    productName: String?,
    price: String?,
    onPayed: () -> Unit,
    onPayLater: () -> Unit,
    onDismiss: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(300)
        isVisible = true
    }
    BaseDialog(
        showDialog = isVisible,
        onDismiss = onDismiss,
        content = {

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .wrapContentHeight()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.subscription_scan_by_mobile_text),
                        style = AppTextStyles.textPurple
                    )

                    productName?.let {
                        Text(
                            it,
                            style = AppTextStyles.textPurpleDarkBold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    price?.let {
                        Text(
                            it,
                            style = AppTextStyles.textPurpleBold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    url?.let { link ->
                        QrCodeGenerator(url = link)
                    } ?: run {
                        QrCodeGenerator(url = "", true)
                    }

                    Spacer(
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {

                        PurpleButton(
                            textRes = R.string.subscription_payment_success_button_text,
                            modifier = Modifier.width(130.dp),
                            onClick = onPayed
                        )

                        HoverPurpleButton(
                            text = R.string.subscription_payment_later_button_text,
                            modifier = Modifier.width(130.dp),
                            onClick = onPayLater
                        )
                    }
                }

            }
        }
    )
}