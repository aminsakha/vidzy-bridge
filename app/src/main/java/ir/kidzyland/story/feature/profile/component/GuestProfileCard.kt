package ir.kidzyland.story.feature.profile.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.core.ui.R as CoreR

@Composable
internal fun GuestProfileCard(onLoginClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier.widthIn(max = 400.dp).fillMaxWidth()
            .background(colors.borderDefault, shape)
            .padding(start = 4.dp, bottom = 6.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().clip(shape)
                .background(colors.surfaceCard)
                .border(2.dp, colors.borderDefault, shape),
        ) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 24.dp, y = (-24).dp)
                    .size(80.dp).background(colors.secondaryContainer, CircleShape)
                    .border(2.dp, colors.borderVariant, CircleShape),
            )
            Box(
                Modifier.align(Alignment.BottomStart).offset(x = (-24).dp, y = 24.dp)
                    .size(72.dp).rotate(-12f)
                    .background(colors.tertiaryContainer, RoundedCornerShape(16.dp))
                    .border(2.dp, colors.borderVariant, RoundedCornerShape(16.dp)),
            )
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(Modifier.size(96.dp)) {
                    Box(
                        Modifier.matchParentSize().background(colors.borderDefault, CircleShape)
                            .padding(start = 3.dp, bottom = 3.dp)
                            .background(colors.primaryContainer, CircleShape)
                            .border(2.dp, colors.borderDefault, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.mipmap.ic_launcher_foreground),
                            contentDescription = null,
                            modifier = Modifier.size(72.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Image(
                        painter = painterResource(CoreR.drawable.ic_parande_nav_profile),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.onBrandSecondary),
                        modifier = Modifier.align(Alignment.BottomStart).size(28.dp)
                            .background(colors.brandSecondary, CircleShape)
                            .border(2.dp, colors.borderDefault, CircleShape).padding(5.dp),
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.profile_guest_title),
                        style = ParandeTheme.typography.titleLarge,
                        color = colors.textOnSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.profile_guest_description),
                        style = ParandeTheme.typography.bodyLarge,
                        color = colors.textOnSurface,
                        textAlign = TextAlign.Center,
                    )
                }
                ParandeButton(
                    text = stringResource(R.string.profile_guest_login),
                    onClick = rememberParandeClickAfterPress(onLoginClick),
                    modifier = Modifier.fillMaxWidth(),
                    size = ParandeButtonSize.Large,
                )
            }
        }
    }
}
