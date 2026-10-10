package ir.vidzy.app.feature.serial.seasonlist.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.extensions.animateToggleScale
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.model.ActivityInfoUiModel

@Composable
fun VideoReactionButtons(
    modifier: Modifier = Modifier,
    serialInfo: ActivityInfoUiModel?,
    onLikeClick: () -> Unit,
    onDislikeClick: () -> Unit,
    isLoading: Boolean = false,
) {
    Crossfade(
        modifier = modifier,
        targetState = if (serialInfo != null) true else if (isLoading) false else null,
        animationSpec = tween(durationMillis = 180),
        label = "VideoReactionsAvailability",
    ) { available ->
        if (available == null) return@Crossfade
        val data = serialInfo
        Box {
            Row(
                modifier = Modifier
                    .alpha(if (available) 1f else 0f)
                    .conditional(!available) { clearAndSetSemantics {} },
                verticalAlignment = Alignment.CenterVertically
            ) {
                /** like action */
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .border(
                            width = 1.dp, color = VidzyTheme.colors.borderDefault,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable(enabled = available) { onLikeClick() }
                        .padding(vertical = 4.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(likeSrc(data?.liked == true)),
                        modifier = Modifier.animateToggleScale(data?.liked == true),
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = (data?.numOfLikes ?: 0).toString(),
                        style = VidzyTheme.typography.labelMedium,
                        color = VidzyTheme.colors.textOnPrimary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                /** dislike action */
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .border(
                            width = 1.dp, color = VidzyTheme.colors.borderDefault,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable(enabled = available) { onDislikeClick() }
                        .padding(vertical = 4.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(dislikeSrc(data?.disliked == true)),
                        modifier = Modifier.animateToggleScale(data?.disliked == true),
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = (data?.numOfDisLikes ?: 0).toString(),
                        style = VidzyTheme.typography.labelMedium,
                        color = VidzyTheme.colors.textOnPrimary
                    )
                }
            }
            if (!available) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .shimmer()
                        .background(VidzyTheme.colors.surfaceCardContainer),
                )
            }
        }
    }
}

@Composable
private fun likeSrc(liked: Boolean): Int =
    if (liked) R.drawable.ic_like_white else R.drawable.ic_like_purple

@Composable
private fun dislikeSrc(disliked: Boolean): Int =
    if (disliked) R.drawable.ic_dislike_white else R.drawable.ic_dislike_purple

@Preview
@Composable
private fun VideoReactionButtonsPreview() {
    ProvideVidzyTheme {
        Column {
            VideoReactionButtons(
                serialInfo = ActivityInfoUiModel(
                    disliked = true,
                    entityId = 0,
                    liked = false,
                    numOfDisLikes = 1200,
                    numOfLikes = 3320,
                    postId = 0
                ),
                onLikeClick = {},
                onDislikeClick = {}
            )

            Spacer(modifier = Modifier.height(18.dp))

            VideoReactionButtons(
                serialInfo = ActivityInfoUiModel(
                    disliked = false,
                    entityId = 0,
                    liked = true,
                    numOfDisLikes = 1200,
                    numOfLikes = 3320,
                    postId = 0
                ),
                onLikeClick = {},
                onDislikeClick = {}
            )
        }
    }
}