package ir.vidzy.tv.common.component.susbcription

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.tvFocusableScale

@Composable
fun UserWithoutSubscription(onBuySubscription: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.profile_download_see_free_video_text),
            style = VidzyTheme.typography.titleSmall,
            color = VidzyTheme.colors.textBrand,
        )

        VidzyButton(
            text = stringResource(R.string.profile_buy_subscription_Button_text),
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .tvFocusableScale(1.05f),
            style = VidzyButtonStyle.Text.Filled.Secondary,
            buttonSpec = VidzyButtonSpec.Medium,
            onClick = onBuySubscription,
        )
    }
}
