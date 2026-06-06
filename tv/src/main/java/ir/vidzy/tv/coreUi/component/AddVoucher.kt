package ir.vidzy.tv.coreUi.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import ir.vidzy.app.tv.R

@Composable
fun AddVoucher(value: String, onValueChange: (String) -> Unit, onAddVoucherClick: () -> Unit) {

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.width(400.dp),
    ) {
        BaseTextField(
            value = value,
            hint = R.string.subscription_add_voucher_hint_text,
            modifier = Modifier.height(48.dp).weight(1f),
            focusRequester = focusRequester,
        ) {
            onValueChange(it)
        }

        Spacer(modifier = Modifier.width(15.dp))

        YellowButton(
            text = R.string.subscription_voucher_button_text,
            modifier = Modifier.height(50.dp).weight(1f),
            elevation = 0.dp,
        ) {
            onAddVoucherClick()
        }
    }
}
