package ir.vidzy.app.feature.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.domain.model.home.HomeSectionEntity

@Composable
internal fun ThumbnailRail(
    title: String,
    entities: List<HomeSectionEntity>,
    showMore: Boolean,
    onThumbnailClick: (HomeSectionEntity) -> Unit,
    onShowMoreClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(
            title = title,
            showMore = showMore,
            onShowMoreClick = onShowMoreClick,
        )
        Spacer(Modifier.height(16.dp))

        LazyRow(
            modifier = Modifier.heightIn(min = 110.dp),
            contentPadding = PaddingValues(horizontal = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            itemsIndexed(
                items = entities,
                key = { index, entity -> "${entity.entityId}:${entity.title}:$index" },
            ) { _, entity ->
                ThumbnailItem(
                    entity = entity,
                    onClick = { onThumbnailClick(entity) },
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    showMore: Boolean,
    onShowMoreClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = 15.dp,
                    end = 15.dp,
                ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style =
                VidzyTheme.typography.titleMedium.copy(
                    color = VidzyTheme.colors.textOnPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                ),
        )

        if (showMore) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onShowMoreClick)
                            .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_more_items),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = androidx.compose.ui.res.stringResource(
                            R.string.activity_profile_more_item
                        ),
                        style =
                            VidzyTheme.typography.titleMedium.copy(
                                color = VidzyTheme.colors.textOnPrimary,
                                fontWeight = FontWeight.Normal,
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThumbnailItem(
    entity: HomeSectionEntity,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .width(130.dp)
                .clickable(onClick = onClick),
    ) {
        HomeImage(
            imageHash = entity.thumbnailImageHash,
            contentDescription = entity.title,
            modifier =
                Modifier
                    .width(130.dp)
                    .height(85.dp)
                    .clip(RoundedCornerShape(7.dp)),
        )
        Text(
            text = entity.title,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 2.dp,
                        top = 6.dp,
                        end = 2.dp,
                        bottom = 4.dp,
                    ),
            style =
                VidzyTheme.typography.bodySmall.copy(
                    color = VidzyTheme.colors.textOnPrimary,
                    textAlign = TextAlign.Start,
                ),
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
