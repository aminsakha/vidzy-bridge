package ir.vidzy.app.feature.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.compose.ui.text.style.TextAlign
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R

@Composable
internal fun HomeErrorContent(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.bg_problem_purple),
            contentDescription = null,
            modifier = Modifier.size(dimensionResource(R.dimen.nodata_icon_size)),
        )

        Text(
            text = stringResource(R.string.server_error_layout_description),
            modifier =
                Modifier
                    .padding(horizontal = dimensionResource(R.dimen.nodata_side_margin))
                    .padding(
                        top = dimensionResource(R.dimen.margin_padding_small),
                        bottom = dimensionResource(R.dimen.margin_padding_xNormal),
                    ),
            style = VidzyTheme.typography.paragraphMedium,
            color = VidzyTheme.colors.textOnPrimary,
            textAlign = TextAlign.Center,
        )

        VidzyButton(
            text = stringResource(R.string.Button_retry_text),
            onClick = onRetryClick,
            style = VidzyButtonStyle.Text.Tonal,
            buttonSpec = VidzyButtonSpec.Medium,
        )
    }
}
