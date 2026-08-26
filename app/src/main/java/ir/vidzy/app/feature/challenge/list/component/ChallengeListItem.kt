package ir.vidzy.app.feature.challenge.list.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.model.ChallengeUiModel
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.model.ChallengeDisplayType

@Composable
fun ChallengeListItem(
    challenge: ChallengeUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.margin_padding_xLarge),
                    vertical = dimensionResource(R.dimen.margin_padding_normal) / 2,
                )
                .aspectRatio(296f / 120f),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(4.dp, VidzyTheme.colors.primaryContainer),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model =
                    challenge.backgroundImage
                        .takeUnless { it.isNullOrBlank() }
                        ?.let(::createImageUrl),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ic_image_placeholder),
                error = painterResource(R.drawable.ic_image_placeholder),
            )

            if (challenge.expired) {
                Box(
                    modifier =
                        Modifier
                            .padding(
                                start = dimensionResource(R.dimen.margin_padding_xSmall),
                                top = dimensionResource(R.dimen.margin_padding_xSmall),
                            )
                            .width(90.dp)
                            .height(35.dp)
                            .background(
                                color = VidzyTheme.colors.brandSecondary,
                                shape = RoundedCornerShape(10.dp),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.challenge_is_not_active_item_text),
                        style = VidzyTheme.typography.labelMedium,
                        color = VidzyTheme.colors.textBrand,
                    )
                }
            }
        }
    }
}

@Preview(name = "Expired Challenge")
@Composable
private fun ChallengeListItemPreview() {
    ProvideVidzyTheme {
        ChallengeListItem(
            challenge =
                ChallengeUiModel(
                    entityId = 1,
                    name = "چالش ویدزی",
                    termsAndConditions = null,
                    targetProducts = emptyList(),
                    fromDateTime = 0,
                    toDateTime = 0,
                    winnersPageUrl = null,
                    backgroundImage = null,
                    winnersAnnouncementDateTime = 0,
                    expired = true,
                    prize = null,
                    displayType = ChallengeDisplayType.CLASSIC,
                ),
            onClick = {},
        )
    }
}
