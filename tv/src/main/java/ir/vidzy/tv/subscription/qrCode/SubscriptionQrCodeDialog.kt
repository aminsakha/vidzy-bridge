package ir.vidzy.tv.subscription.qrCode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.dialog.VidzyDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.subscription.qrCode.SubscriptionQrCodeViewModel.Event
import ir.vidzy.tv.subscription.qrCode.component.QrCodeGenerator

@Composable
fun SubscriptionQrCodeDialog(url: String?, productName: String?, price: String?) {
    val viewModel = hiltViewModel<SubscriptionQrCodeViewModel>()
    val toast = LocalToast.current
    val navigation = LocalNavigation.current

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            is Event.Toast -> toast.showToast(event.message)
            Event.NavigateToSubscriptionProfile -> {
                navigation.navigate(Screen.SubscriptionProfile.route) {
                    popUpTo(Screen.SubscriptionQrCodeDialog.route) { inclusive = true }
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
        onPayLater = { navigation.popBackStack() },
    )
}

@Composable
fun SubscriptionQrCodeDialogContent(
    url: String?,
    productName: String?,
    price: String?,
    onPayed: () -> Unit,
    onPayLater: () -> Unit,
    onDismiss: () -> Unit,
) {
    VidzyDialog(
        modifier = Modifier,
        size = VidzyDialogSize.Giant,
        onDismissRequest = onDismiss,
        content = {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.subscription_scan_by_mobile_text),
                    style = VidzyTheme.typography.labelLarge,
                    color = VidzyTheme.colors.textBrand,
                )

                productName?.let {
                    Text(
                        it,
                        style = VidzyTheme.typography.titleLarge,
                        color = VidzyTheme.colors.surfaceCardDesktop,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }

                price?.let {
                    Text(
                        it,
                        style = VidzyTheme.typography.titleLarge,
                        color = VidzyTheme.colors.surfaceCardDesktop,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                url?.let { link -> QrCodeGenerator(url = link) }
                    ?: run { QrCodeGenerator(url = "", true) }

                Spacer(modifier = Modifier.padding(bottom = 22.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    VidzyButton(
                        text = stringResource(R.string.subscription_payment_success_button_text),
                        modifier =
                            Modifier
                                .width(150.dp)
                                .tvFocusableScale()
                                .noRippleClick { onPayed() },
                        buttonSpec = VidzyButtonSpec.Medium,
                        onClick = onPayed,
                    )

                    VidzyButton(
                        text = stringResource(R.string.subscription_payment_later_button_text),
                        modifier =
                            Modifier
                                .width(150.dp)
                                .tvFocusableScale()
                                .noRippleClick {
                                    onPayLater()
                                },
                        style = VidzyButtonStyle.Text.Tonal,
                        buttonSpec = VidzyButtonSpec.Medium,
                        onClick = onPayLater,
                    )
                }
            }
        },
    )
}
