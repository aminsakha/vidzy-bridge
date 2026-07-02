package ir.vidzy.app.feature.subscriptions.subscriptionplans.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.dialog.DialogSizeMode
import ir.kidzyland.core.ui.components.dialog.VidzyCommonDialog
import ir.kidzyland.core.ui.components.dialog.VidzyDialogSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.model.FormattedTimeUiModel

@Composable
fun ActiveSubscriptionDialog(
    subscriptionName: String,
    remainTimer: FormattedTimeUiModel?,
    onDismiss: () -> Unit
) {
    VidzyCommonDialog(
        size = VidzyDialogSize.Small,
        sizeMode = DialogSizeMode.Fixed,
        modifier = Modifier.height(249.dp),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.profile_activity_subscription_status_active),
                    color = VidzyTheme.colors.brandSecondary,
                    style = VidzyTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = subscriptionName,
                    style = VidzyTheme.typography.titleSmall,
                    color = VidzyTheme.colors.textBrand
                )
            }

            if (remainTimer != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    FlipClockUnit(
                        remainTimer.day.toString(),
                        stringResource(R.string.layout_count_down_timer_day)
                    )
                    FlipClockUnit(
                        remainTimer.getHour(),
                        stringResource(R.string.layout_count_down_timer_hour)
                    )
                    FlipClockUnit(
                        remainTimer.getMinute(),
                        stringResource(R.string.layout_count_down_timer_minute)
                    )
                    FlipClockUnit(
                        remainTimer.seconds.toString(),
                        stringResource(R.string.layout_count_down_timer_second)
                    )
                }
            }

            Text(
                text = stringResource(R.string.subscription_no_need_to_purchase),
                style = VidzyTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = stringResource(R.string.subscription_time_remaining),
                style = VidzyTheme.typography.titleSmall.copy(textDirection = TextDirection.Rtl),
                textAlign = TextAlign.Center,
                color = VidzyTheme.colors.textBrand,
                modifier = Modifier.padding(top = 2.dp)
            )

            VidzyButton(
                text = stringResource(R.string.ok),
                onClick = onDismiss,
                style = VidzyButtonStyle.Text.Filled.Primary,
                buttonSpec = VidzyButtonSpec.Medium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun FlipClockUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 44.dp)
                .background(Color(0xFF9575CD), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Horizontal divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.4f))
                    .align(Alignment.Center)
            )

            // Side dots (small dots at the ends of the divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FlipClockDot()
                FlipClockDot()
            }

            Text(
                text = value,
                color = Color.White,
                style = VidzyTheme.typography.titleLarge,
                fontSize = 24.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
        }

        Text(
            text = label,
            style = VidzyTheme.typography.overline,
            color = VidzyTheme.colors.textBrand,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun FlipClockDot() {
    Box(
        modifier = Modifier
            .size(3.dp)
            .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
    )
}

@Preview
@Composable
private fun ActiveSubscriptionDialogPreview() {
    ProvideVidzyTheme {
        ActiveSubscriptionDialog(
            "اشتراک یک ماهه",
            FormattedTimeUiModel(1, 2, 3, 4),
            onDismiss = {}
        )
    }
}