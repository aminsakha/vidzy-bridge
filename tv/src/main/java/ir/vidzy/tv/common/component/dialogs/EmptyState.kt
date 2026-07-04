package ir.vidzy.tv.common.component.dialogs

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R

@Composable
fun EmptyState(
    @DrawableRes image: Int? = R.drawable.ic_no_data,
    @StringRes title: Int? = R.string.empty_state_desc_text,
    @StringRes description: Int? = null,
) {
    Column(
        modifier = Modifier.background(VidzyTheme.colors.brandPrimary),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        image?.let {
            Image(
                painter = painterResource(it),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(170.dp),
            )
        }

        title?.let {
            Text(
                text = stringResource(it),
                style = VidzyTheme.typography.titleLarge,
                color = VidzyTheme.colors.textOnPrimary,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        description?.let {
            Text(
                text = stringResource(it),
                style = VidzyTheme.typography.bodyMedium,
                color = VidzyTheme.colors.textOnPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@PreviewLightDark
@Composable
fun EmptyStatePreview() {
    ProvideVidzyTheme {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            EmptyState()
        }
    }
}
