package ir.vidzy.tv.subscription.planList.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.input.VidzyInput
import ir.kidzyland.core.ui.components.input.VidzyInputSize
import ir.kidzyland.core.ui.components.input.VidzyInputState
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.tvFocusableScale

@Composable
fun AddVoucher(value: String, onValueChange: (String) -> Unit, onAddVoucherClick: () -> Unit) {

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.width(430.dp),
    ) {
        VidzyInput(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.tvFocusableScale(),
            size = VidzyInputSize.Medium,
            state = VidzyInputState.Plain,
            showLabel = false,
            prefixText = stringResource(R.string.subscription_add_voucher_hint_text),
        )

        Spacer(modifier = Modifier.width(16.dp))

        VidzyButton(
            modifier = Modifier.tvFocusableScale(),
            text = stringResource(R.string.subscription_voucher_button_text),
            onClick = onAddVoucherClick,
            style = VidzyButtonStyle.Text.Filled.Secondary,
            buttonSpec = VidzyButtonSpec.Large,
            enabled = true,
        )
    }
}

@Preview
@Composable
private fun AddVoucher() {
    AddVoucher(value = "سلام", onValueChange = {}, onAddVoucherClick = {})
}
