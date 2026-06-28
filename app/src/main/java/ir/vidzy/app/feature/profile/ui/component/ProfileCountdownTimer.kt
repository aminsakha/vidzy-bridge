package ir.vidzy.app.feature.profile.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.model.FormattedTimeUiModel

@Composable
internal fun ProfileCountdownTimer(remainingTime: FormattedTimeUiModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Top,
    ) {
        CountdownGroup(
            value = remainingTime.day.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_day),
        )
        CountdownGroup(
            value = remainingTime.hour.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_hour),
        )
        CountdownGroup(
            value = remainingTime.minute.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_minute),
        )
        CountdownGroup(
            value = remainingTime.seconds.toString().padStart(2, '0'),
            label = stringResource(R.string.layout_count_down_timer_second),
        )
    }
}

@Composable
private fun CountdownGroup(
    value: String,
    label: String,
) {
    Column(
        modifier = Modifier.width(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CountdownNumber(value = value)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style =
                VidzyTheme.typography.caption.copy(
                    color = VidzyTheme.colors.textBrand,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

@Composable
private fun CountdownNumber(value: String) {
    val fontSize = if (value.length > 2) 16.sp else 20.sp
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(35.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(VidzyTheme.colors.countdownContainer)
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(17.5.dp)
                    .align(Alignment.TopCenter)
                    .background(VidzyTheme.colors.countdownContainerVariant)
        )
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.Center)
                    .background(VidzyTheme.colors.onPrimary.copy(alpha = 0.22f))
        )
        Text(
            text = value,
            modifier = Modifier.align(Alignment.Center),
            style =
                VidzyTheme.typography.titleLarge.copy(
                    color = VidzyTheme.colors.onPrimary,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}
