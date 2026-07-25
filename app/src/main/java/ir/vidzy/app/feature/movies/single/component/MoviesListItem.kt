package ir.vidzy.app.feature.movies.single.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.model.DownloadUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.model.ProductType

@Composable
fun MoviesListItem(
    modifier: Modifier = Modifier,
    data: VideoUiModel,
    onItemClick: (Long) -> Unit
) {
    Column(
        modifier = modifier
            .padding(bottom = 16.dp)
            .width(122.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onItemClick(data.entityId) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        AsyncImage(
            model = createImageUrl(data.image),
            contentDescription = null,
            modifier = Modifier
                .width(122.dp)
                .height(80.dp)
                .padding(1.dp)
                .shadow(4.dp, RoundedCornerShape(6.dp))
                .clip(RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.ic_image_placeholder)
        )

        Text(
            text = data.title,
            style = VidzyTheme.typography.titleMedium,
            color = VidzyTheme.colors.textOnPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MoviesListItemLoadingShimmer(
    modifier: Modifier = Modifier
) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    Column(
        modifier =
            modifier
                .padding(bottom = 16.dp)
                .width(122.dp)
                .height(80.dp)
                .clip(RoundedCornerShape(6.dp))
                .shimmer(shimmer)
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(105.dp)
                    .background(Color.Gray.copy(alpha = 0.9f))
        )
    }
}

@Preview
@Composable
private fun MoviesListItemPreview() {
    ProvideVidzyTheme {
        MoviesListItem(
            data = VideoUiModel(
                0, 0, ProductType.Film, "تام و جری", "", "", false, 0, 0, "",
                DownloadUiModel(0, "", null, 0, 0)
            ),
            onItemClick = {}
        )
    }
}
