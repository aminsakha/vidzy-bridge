package ir.kidzyland.story.feature.interactivestories.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.banner.BannerImage
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.interactivestories.model.InteractiveStoryUiModel

@Composable
internal fun InteractiveStoriesList(
    stories: List<InteractiveStoryUiModel>,
    banner: Banner?,
    onBannerLinkClick: (String) -> Unit,
    onStoryClick: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(18.dp))
                BannerImage(
                    imageUrl = banner?.imageUrl,
                    link = banner?.link,
                    onLinkClick = onBannerLinkClick,
                    modifier = Modifier.fillMaxWidth().height(184.dp),
                    fallbackImage = R.drawable.interactivebannerfallback,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.interactive_stories_heading),
                    style = ParandeTheme.typography.titleMedium,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.interactive_stories_description),
                    style = ParandeTheme.typography.titleSmall,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.interactive_stories_note),
                    style = ParandeTheme.typography.labelTiny,
                    color = ParandeTheme.colors.textOnSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
        if (stories.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.interactive_stories_empty),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    style = ParandeTheme.typography.bodyLarge,
                    color = ParandeTheme.colors.textOnSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
        itemsIndexed(stories, key = { index, story -> "${story.id}-$index" }) { _, story ->
            InteractiveStoryCard(story, onClick = { onStoryClick(story.id) })
        }
    }
}

@Composable
private fun InteractiveStoryCard(story: InteractiveStoryUiModel, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val isInspection = LocalInspectionMode.current
    SubcomposeAsyncImage(
        model = story.imageUrl,
        contentDescription = story.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(88.dp).clip(shape)
            .border(1.dp, ParandeTheme.colors.borderDivider, shape)
            .clickable(role = Role.Button, onClick = onClick),
        loading = {
            Box(Modifier.fillMaxSize().condition(!isInspection) { shimmer() }
                .background(ParandeTheme.colors.surfaceDisable))
        },
        error = { Box(Modifier.fillMaxSize()) },
    )
}
