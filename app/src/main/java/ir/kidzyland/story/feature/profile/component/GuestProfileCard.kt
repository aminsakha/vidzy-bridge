package ir.kidzyland.story.feature.profile.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@Composable
internal fun GuestProfileCard(onLoginClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainer)
            .border(2.dp, colors.borderDefault, shape),
    ) {
        Column(
            modifier= Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.parandehappy),
                contentDescription = null,
                modifier = Modifier.size(148.dp, 155.dp),
                contentScale = ContentScale.Fit,
            )

            Text(
                text = stringResource(R.string.profile_guest_title),
                style = ParandeTheme.typography.titleLarge,
                color = colors.textOnSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.profile_guest_description),
                style = ParandeTheme.typography.titleMedium,
                color = colors.textBrand,
                textAlign = TextAlign.Center,
            )
            ParandeButton(
                text = stringResource(R.string.profile_guest_login),
                onClick = rememberParandeClickAfterPress(onLoginClick),
                modifier = Modifier.fillMaxWidth(),
                size = ParandeButtonSize.Medium,
            )
        }

    }
}
