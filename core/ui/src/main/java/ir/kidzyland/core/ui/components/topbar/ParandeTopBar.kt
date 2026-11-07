package ir.kidzyland.core.ui.components.topbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeTopBarStyle {
    Default,
    Clear,
}

@Composable
fun ParandeTopBar(
    modifier: Modifier = Modifier,
    style: ParandeTopBarStyle = ParandeTopBarStyle.Default,
    title: String? = null,
    @DrawableRes actionOneIcon: Int? = null,
    @DrawableRes actionTwoIcon: Int? = null,
    onActionOneClick: (() -> Unit)? = null,
    onActionTwoClick: (() -> Unit)? = null,
    imageModel: Any? = null,
    onImageClick: (() -> Unit)? = null,
    isLoading: Boolean = false,
) {
    val shape = RoundedCornerShape(8.dp)

    Box(modifier = modifier
        .fillMaxWidth()
        .height(48.dp).condition(isLoading) { blur(3.dp) }) {
        if (style == ParandeTopBarStyle.Default) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(bottom = 1.dp)
                        .offset { IntOffset(x = 0, y = 1.dp.roundToPx()) }
                        .background(ParandeTheme.colors.borderDefault, shape)
            )
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(bottom = 1.dp)
                        .background(ParandeTheme.colors.primaryContainer, shape)
                        .border(
                            BorderStroke(1.dp, ParandeTheme.colors.borderDefault),
                            shape,
                        )
            )
        }

        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (title != null || imageModel != null) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    imageModel?.let {
                        TopBarImage(
                            model = it,
                            onClick = onImageClick,
                        )
                    }
                    title?.let {
                        BasicText(
                            text = it,
                            modifier = Modifier.weight(1f, fill = false).basicMarquee(),
                            style =
                                ParandeTheme.typography.titleSmall.copy(
                                    color = ParandeTheme.colors.onPrimaryContainer
                                ),
                            maxLines = 1,
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (actionOneIcon != null || actionTwoIcon != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actionOneIcon?.let {
                        TopBarAction(
                            icon = it,
                            onClick = onActionOneClick,
                        )
                    }
                    actionTwoIcon?.let {
                        TopBarAction(
                            icon = it,
                            onClick = onActionTwoClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBarImage(
    model: Any,
    onClick: (() -> Unit)?,
) {
    val imageModifier =
        Modifier
            .size(32.dp)
            .dropShadow(
                shape = CircleShape,
                shadow =
                    Shadow(
                        radius = 2.667.dp,
                        spread = 0.dp,
                        color = Color.Black.copy(alpha = 0.35f),
                        offset = DpOffset(x = 0.dp, y = 1.333.dp),
                    ),
            )
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .border(1.333.dp, ParandeTheme.colors.borderDivider, CircleShape)

    // Skip shimmer animation in Compose Preview mode to prevent remeasurement issues on unattached nodes during subcomposition
    val isInspection = LocalInspectionMode.current
    SubcomposeAsyncImage(
        model = model,
        contentDescription = null,
        modifier = imageModifier,
        contentScale = ContentScale.Crop,
        loading = {
            ImagePlaceholder(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (!isInspection) Modifier.shimmer() else Modifier)
            )
        },
        error = { ImagePlaceholder() },
        success = { SubcomposeAsyncImageContent() },
    )
}

@Composable
private fun TopBarAction(
    @DrawableRes icon: Int,
    onClick: (() -> Unit)?,
) {
    ParandeIconButton(
        icon = icon,
        onClick = onClick ?: {},
        style = ParandeButtonStyle.Filled,
        color = ParandeButtonColor.Primary,
        size = ParandeButtonSize.Small,
        enabled = onClick != null,
    )
}

@Composable
private fun ImagePlaceholder(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_placeholder_avatar_core_version),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Crop,
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 320)
@Composable
private fun ParandeTopBarPreview() {
    ProvideParandeTheme {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(ParandeTheme.colors.surfaceCard)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ParandeTopBar(
                title = "بامزه‌هامون",
                imageModel = "https://example.com/image.png",
                actionOneIcon = R.drawable.arrow,
                actionTwoIcon = R.drawable.arrow,
                onActionOneClick = {},
                onActionTwoClick = {},
            )
            ParandeTopBar(
                style = ParandeTopBarStyle.Clear,
                title = "بامزه‌هامون",
                imageModel = "https://example.com/image.png",
                actionOneIcon = R.drawable.arrow,
                actionTwoIcon = R.drawable.arrow,
                onActionOneClick = {},
                onActionTwoClick = {},
            )
            ParandeTopBar(title = "عنوان صفحه")
            ParandeTopBar(
                style = ParandeTopBarStyle.Clear,
                actionOneIcon = R.drawable.arrow,
                actionTwoIcon = R.drawable.arrow,
                onActionOneClick = {},
                onActionTwoClick = {},
            )
            ParandeTopBar(
                title = "عنوانی طولانی که متناسب با فضای در دسترس کوتاه می‌شود",
                actionOneIcon = R.drawable.arrow,
                onActionOneClick = {},
            )
        }
    }
}
