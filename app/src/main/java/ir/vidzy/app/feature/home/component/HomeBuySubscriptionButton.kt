package ir.vidzy.app.feature.home.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.kidzyland.core.ui.components.button.*
import ir.vidzy.app.R

@Composable
internal fun HomeBuySubscriptionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VidzyButton(
        text = stringResource(R.string.dialog_update_buy_subscription),
        onClick = onClick,
        modifier = modifier,
        style = VidzyButtonStyle.Text.Filled.Secondary,
        buttonSpec = VidzyButtonSpec.Medium,
    )
}
