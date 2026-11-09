package ir.kidzyland.story.feature.profile.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.profile.ProfileContract
import ir.kidzyland.core.ui.R as CoreR

@Composable
internal fun UserProfileCard(
    state: ProfileContract.State,
    onDownloadsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.widthIn(max = 400.dp).fillMaxWidth()
            .background(colors.primaryContainer, shape)
            .border(2.dp, colors.borderDefault, shape).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Image(
            painter = painterResource(CoreR.drawable.ic_parande_nav_profile),
            contentDescription = null,
            colorFilter = ColorFilter.tint(colors.brandPrimary),
            modifier = Modifier.size(64.dp).background(colors.surfaceCard, CircleShape)
                .border(2.dp, colors.borderDefault, CircleShape).padding(16.dp),
        )
        if (state.isProfileLoading) {
            ParandeLoadingIndicator(modifier = Modifier.size(24.dp))
        } else if (state.name.isNotBlank()) {
            Text(
                text = state.name,
                style = ParandeTheme.typography.titleLarge,
                color = colors.textOnSurface,
                textAlign = TextAlign.Center,
            )
        }
        ParandeButton(
            text = stringResource(R.string.downloads_title),
            onClick = onDownloadsClick,
            leadingIcon = R.drawable.ic_player_download,
        )
        state.ssoId?.let { ssoId ->
            HorizontalDivider(color = colors.borderVariant)
            ProfileDetailRow(
                label = stringResource(R.string.profile_sso_id),
                value = ssoId.toString(),
            )
        }
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = ParandeTheme.typography.bodyLarge,
            color = ParandeTheme.colors.textOnSurface,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = ParandeTheme.typography.labelSmall,
            color = ParandeTheme.colors.textBrand,
            textAlign = TextAlign.End,
        )
    }
}
