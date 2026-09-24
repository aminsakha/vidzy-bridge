package ir.vidzy.app.feature.search.component

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video

@Composable

internal fun SearchResultItem(
    result: Video,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefix =
        stringResource(
            if (result.type == ProductType.Serial) {
                R.string.fragment_home_serial_searched_prefix
            } else {
                R.string.fragment_home_movie_searched_prefix
            },
        )

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        val context = LocalContext.current

        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(
                    result.thumbnail
                        ?.takeIf(String::isNotBlank)
                        ?.let(::createImageUrl)
                        ?: R.drawable.ic_image_placeholder,
                )
                .crossfade(300)
                .build(),
            contentDescription = result.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(100f / 54f)
                .clip(RoundedCornerShape(7.dp)),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.ic_image_placeholder),
            error = painterResource(R.drawable.ic_image_placeholder),
        )

        Text(
            text =
                buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = VidzyTheme.colors.brandSecondary,
                            fontWeight = FontWeight.Bold,
                        ),
                    ) {
                        append(prefix)
                    }

                    append(" ")

                    withStyle(
                        SpanStyle(
                            color = VidzyTheme.colors.textOnPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    ) {
                        append(result.name)
                    }
                },
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .basicMarquee(),
            style = VidzyTheme.typography.overline,
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun SearchResultItemPreview() {
    ProvideVidzyTheme {
        SearchResultItem(
            result =
                Video(
                    postId = 1,
                    entityId = 1,
                    type = ProductType.Serial,
                    name = "تام ویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوو ویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیوویدیووجری",
                    description = "توضیحات ویدیو",
                    thumbnail = null,
                    isFaved = false,
                    videoHash = null,
                    ageRange = 3,
                    duration = 120,
                    desktopCover = null
                ),
            onClick = {},
        )
    }
}
