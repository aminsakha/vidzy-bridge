package ir.vidzy.tv.coreUi.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.model.FilmDetailModel
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Dimens
import ir.vidzy.tv.coreUi.theme.warningColorYellow

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun FilmDetail(
    detail: FilmDetailModel,
    modifier: Modifier = Modifier,
    isDownloadButtonVisible: Boolean = true,
    isFavoriteButtonVisible: Boolean = true,
    onDownloadClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f, label = "scaleAnim"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalAlignment = AbsoluteAlignment.Right,
        verticalArrangement = Arrangement.Top
    ) {

        detail.title?.let { title ->
            Text(
                text = title,
                style = AppTextStyles.textTitleWhiteBold,
                modifier = Modifier
                    .onFocusChanged { isFocused = it.isFocused }
                    .graphicsLayer(
                        scaleX = scale, scaleY = scale
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {})
        }

        if (!detail.description.isNullOrEmpty()) {
            Text(
                text = stringResource(R.string.serial_detail_description_text),
                style = AppTextStyles.textWhite,
                modifier = Modifier.padding(top = 14.dp)
            )

            Text(
                text = detail.description,
                style = AppTextStyles.textWhite,
                modifier = Modifier.padding(top = 6.dp)
            )

        }

        detail.ageRange?.let { ageRange ->
            Row(
                modifier = Modifier.padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "$ageRange +",
                    style = AppTextStyles.textEnglishSmall,
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dimens.cornerRadiusButton))
                        .background(warningColorYellow)
                        .padding(4.dp)

                )

                Text(
                    text = stringResource(R.string.serial_detail_age_range_text, ageRange),
                    style = AppTextStyles.textWhiteSmall,
                    modifier = Modifier.padding(start = 8.dp)
                )

            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Row(
            horizontalArrangement = Arrangement.Absolute.Right,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.Start)
        ) {

            if (isDownloadButtonVisible)
                WhiteButton(
                    textRes = R.string.movie_download_button_text,
                    icon = R.drawable.ic_download,
                    modifier = Modifier
                        .width(135.dp)
                        .height(30.dp),
                    onClick = onDownloadClick
                )

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            if (isFavoriteButtonVisible)
                detail.isFaved?.let {
                    if (it) DarkPurpleButton(
                        text = R.string.movie_un_fave_button_text,
                        icon = R.drawable.ic_favorite,
                        modifier = Modifier
                            .width(135.dp)
                            .height(30.dp),
                        onClick = onFavoriteClick
                    )
                    else WhiteButton(
                        textRes = R.string.movie_fave_button_text,
                        icon = R.drawable.ic_favorite,
                        modifier = Modifier
                            .width(130.dp)
                            .height(30.dp),
                        onClick = onFavoriteClick
                    )
                }
        }
    }
}