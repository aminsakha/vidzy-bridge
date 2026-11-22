package ir.kidzyland.story.feature.login.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R

@Composable
internal fun LoginCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val borderColor = ParandeTheme.colors.borderDefault

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ParandeTheme.colors.surface)
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                .drawBehind {
                    drawLine(
                        color = borderColor,
                        start = androidx.compose.ui.geometry.Offset(10.dp.toPx(), size.height - 0.5.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 10.dp.toPx(), size.height - 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
internal fun LoginInformationCard() {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .height(272.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ParandeTheme.colors.surfaceContainer)
                .border(1.dp, ParandeTheme.colors.borderDefault, RoundedCornerShape(10.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.login_info_title),
            style = ParandeTheme.typography.titleLarge,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.login_info_description),
            modifier = Modifier.padding(horizontal = 24.dp),
            style = ParandeTheme.typography.paragraphLarge,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        Image(
            painter = painterResource(R.drawable.login_bottom_image),
            contentDescription = null,
            modifier = Modifier.size(width = 310.dp, height = 115.dp),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
        )
    }
}
