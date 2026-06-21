package ir.vidzy.tv.common.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import ir.kidzyland.core.ui.components.button.VidzyButton
import ir.kidzyland.core.ui.components.button.VidzyButtonSpec
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.model.FilmDetailModel

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun FilmDetail(
    detail: FilmDetailModel,
    modifier: Modifier = Modifier,
    isDownloadButtonVisible: Boolean = true,
    isFavoriteButtonVisible: Boolean = true,
    onDownloadClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalAlignment = AbsoluteAlignment.Right,
        verticalArrangement = Arrangement.Top,
    ) {
        detail.title?.let { title ->
            Text(
                text = title,
                style = VidzyTheme.typography.titleLarge,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.noRippleClick {},
            )
        }

        if (!detail.description.isNullOrEmpty()) {
            Text(
                text = detail.description,
                style = VidzyTheme.typography.bodySmall,
                color = VidzyTheme.colors.textOnPrimary,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        detail.ageRange?.let { ageRange ->
            Row(
                modifier = Modifier.padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$ageRange +",
                    style = VidzyTheme.typography.labelSmall,
                    color = VidzyTheme.colors.textBrand,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(VidzyTheme.colors.brandSecondary)
                            .padding(4.dp),
                )

                Text(
                    text = stringResource(R.string.serial_detail_age_range_text, ageRange),
                    style = VidzyTheme.typography.bodySmall,
                    color = VidzyTheme.colors.textOnPrimary,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Absolute.Right,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.Start),
        ) {
            if (isDownloadButtonVisible)
                VidzyButton(
                    text = stringResource(R.string.movie_download_button_text),
                    modifier = Modifier
                        .tvFocusableScale()
                        .noRippleClick { onDownloadClick() },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_download),
                            contentDescription = null,
                            tint = VidzyTheme.colors.brandPrimary,
                        )
                    },
                    onClick = onDownloadClick,
                    style = VidzyButtonStyle.Text.Tonal,
                    buttonSpec = VidzyButtonSpec.Small,
                )

            Spacer(modifier = Modifier.width(16.dp))

            if (isFavoriteButtonVisible)
                detail.isFaved?.let {
                    if (it)
                        VidzyButton(
                            text = stringResource(R.string.movie_un_fave_button_text),
                            modifier =
                                Modifier
                                    .tvFocusableScale()
                                    .noRippleClick { onFavoriteClick() },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_favorite),
                                    contentDescription = null,
                                    tint = VidzyTheme.colors.onError,
                                )
                            },
                            onClick = onFavoriteClick,
                            style = VidzyButtonStyle.Text.Filled.Error,
                            buttonSpec = VidzyButtonSpec.Small,
                        )
                    else
                        VidzyButton(
                            text = stringResource(R.string.movie_fave_button_text),
                            modifier =
                                Modifier
                                    .tvFocusableScale()
                                    .noRippleClick { onFavoriteClick() },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_favorite),
                                    contentDescription = null,
                                    tint = VidzyTheme.colors.brandPrimary,
                                )
                            },
                            onClick = onFavoriteClick,
                            style = VidzyButtonStyle.Text.Tonal,
                            buttonSpec = VidzyButtonSpec.Small,
                        )
                }
        }
    }
}
