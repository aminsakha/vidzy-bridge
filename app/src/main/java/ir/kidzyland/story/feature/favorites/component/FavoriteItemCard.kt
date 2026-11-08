package ir.kidzyland.story.feature.favorites.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.R

@Composable
internal fun FavoriteItemCard(
    story: Story,
    onPlayClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(12.dp)
    val imageShape = RoundedCornerShape(8.dp)
    val colors = ParandeTheme.colors
    val isInspection = LocalInspectionMode.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier.fillMaxWidth().height(88.dp).background(colors.borderDefault, cardShape)
    ) {
        Row(
            modifier =
                Modifier.fillMaxSize()
                    .padding(bottom = 2.dp)
                    .background(colors.surfaceCard, cardShape)
                    .border(1.dp, colors.borderDefault, cardShape)
                    .clip(cardShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = rememberParandeClickAfterPress(onPlayClick),
                    )
                    .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier.size(69.dp).clip(imageShape).background(colors.surface, imageShape)
            ) {
                SubcomposeAsyncImage(
                    model = story.imageUrl,
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(
                            Modifier.fillMaxSize()
                                .condition(!isInspection) { shimmer() }
                                .background(colors.surface)
                        )
                    },
                    error = { Box(Modifier.fillMaxSize().background(colors.surface)) },
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = story.title,
                    style = ParandeTheme.typography.bodyMedium,
                    color = colors.textOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ParandeIconButton(
                    icon = R.drawable.ic_player_play,
                    onClick = onPlayClick,
                    color = ParandeButtonColor.Primary,
                    size = ParandeButtonSize.Small,
                )
                ParandeIconButton(
                    icon = R.drawable.ic_challenge_file_trash,
                    onClick = onDeleteClick,
                    color = ParandeButtonColor.Secondary,
                    iconGlyphSize = 24.dp,
                    size = ParandeButtonSize.Small,
                )
            }
        }
    }
}
