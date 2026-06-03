package ir.kidzyland.core.ui.components.dialog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeDialogSize(
    val width: Dp,
    val contentTopPadding: Dp,
    val buttonSpec: ParandeButtonSpec,
) {
    Small(width = 506.dp, contentTopPadding = 45.dp, buttonSpec = ParandeButtonSpec.Medium),
    Medium(width = 600.dp, contentTopPadding = 46.dp, buttonSpec = ParandeButtonSpec.Large),
}

@Composable
fun ParandeDialog(
    title: String,
    description: String,
    primaryButtonText: String,
    onPrimaryClick: (() -> Unit)?,
    secondaryButtonText: String,
    onSecondaryClick: (() -> Unit)?,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes cornerImage: Int? = R.drawable.parande_standing,
    @DrawableRes topCenterImage: Int? = R.drawable.no_wifi,
    centerContent: (@Composable () -> Unit)? = null,
    size: ParandeDialogSize,
) {
    val colors = ParandeTheme.colors
    val outerShape = RoundedCornerShape(17.dp)
    val innerShape = RoundedCornerShape(15.dp)

    Box(
        modifier

            .width(size.width)

            .height(270.dp)
    ) {
        Box(
            modifier =
                modifier
                    .width(size.width)
                    .height(270.dp)
                    .dropShadow(
                        shape = outerShape,
                        shadow =
                            Shadow(
                                radius = 6.dp,
                                spread = 0.dp,
                                color = Color.Black.copy(alpha = 0.20f),
                                offset = DpOffset(x = 0.dp, y = 4.dp),
                            ),
                    )
                    .clip(outerShape)
                    .background(colors.brandSecondary, outerShape)
                    .padding(4.dp)
                    .clip(innerShape)
                    .background(
                        Brush.linearGradient(
                            colorStops =
                                arrayOf(
                                    0.0978f to colors.surfaceVariant,
                                    0.8004f to colors.surfaceCardContainer,
                                ),
                            start = Offset(x = 0f, y = Float.POSITIVE_INFINITY),
                            end = Offset(x = Float.POSITIVE_INFINITY, y = 0f),
                        ),
                        innerShape,
                    )
                    .border(3.dp, colors.borderDivider, innerShape)
        ) {
            cornerImage?.let {
                Ring(
                    modifier =
                        Modifier
                            .zIndex(1f)
                            .size(if (size == ParandeDialogSize.Medium) 260.dp else 220.dp)
                            .align(Alignment.BottomStart)
                            .offset(
                                x = if (size == ParandeDialogSize.Medium) -80.dp else -90.dp,
                                y = 72.dp,
                            ),
                    childSize = size,
                )
            }

            ParandeIconButton(
                icon = R.drawable.close,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(start = 20.dp, top = 19.dp),
                onClick = onCloseClick,
                buttonSpec = ParandeButtonSpec.Small,
                style = ParandeButtonStyle.Icon.Primary,
                enabled = true,
            )

            topCenterImage?.let { imageRes ->
                Image(
                    painter = painterResource(imageRes),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 14.dp)
                        .size(32.dp),
                    contentDescription = "",
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = size.contentTopPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style =
                        ParandeTheme.typography.titleMedium.copy(
                            color = colors.textOnSurface,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 1,
                )

                Text(
                    modifier = Modifier.padding(top = 12.dp),
                    text = description,
                    style =
                        ParandeTheme.typography.paragraphMedium.copy(
                            color = colors.textOnSurface,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 2,
                )

                DialogActions(
                    modifier = Modifier.padding(top = 22.dp),
                    primaryButtonText = primaryButtonText,
                    onPrimaryClick = onPrimaryClick,
                    secondaryButtonText = secondaryButtonText,
                    onSecondaryClick = onSecondaryClick,
                    centerContent = centerContent,
                    size = size,
                )
            }

            cornerImage?.let { mascotRes ->
                Image(
                    modifier =
                        Modifier
                            .height(104.dp)
                            .align(Alignment.BottomStart)
                            .zIndex(1f)
                            .offset(x = 4.dp),
                    painter = painterResource(mascotRes),
                    contentDescription = "",
                )
            }

            Box(
                modifier =
                    Modifier
                        .height(18.dp)
                        .align(Alignment.BottomCenter)
                        .background(ParandeTheme.colors.brandSecondary)
                        .zIndex(1f)
                        .offset(x = 114.dp, y = 118.dp)
            )
        }

        Box(
            Modifier
                .height(18.dp)
                .zIndex(1f)
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(
                    ParandeTheme.colors.brandSecondary,
                    RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                )
        )
    }
}

@Composable
private fun DialogActions(
    primaryButtonText: String,
    onPrimaryClick: (() -> Unit)?,
    secondaryButtonText: String,
    onSecondaryClick: (() -> Unit)?,
    centerContent: (@Composable () -> Unit)?,
    size: ParandeDialogSize,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(220.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (onPrimaryClick != null && centerContent == null) {
            ParandeButton(
                modifier = Modifier.fillMaxWidth(),
                text = primaryButtonText,
                onClick = onPrimaryClick,
                style = ParandeButtonStyle.Filled.Primary,
                buttonSpec = size.buttonSpec,
            )
        }

        centerContent?.invoke()

        onSecondaryClick?.let { secondaryClick ->
            ParandeButton(
                modifier = Modifier.fillMaxWidth(),
                text = secondaryButtonText,
                onClick = secondaryClick,
                style = ParandeButtonStyle.Filled.Secondary,
                buttonSpec = size.buttonSpec,
            )
        }
    }
}

@Composable
private fun Ring(
    modifier: Modifier = Modifier,
    childSize: ParandeDialogSize,
) {
    val size = if (childSize == ParandeDialogSize.Small) 4.dp else (-44).dp

    Box(
        modifier = modifier
            .offset {
                IntOffset(x = size.roundToPx(), y = 0)
            }
            .size(130.dp)
            .border(
                width = 44.dp,
                color = ParandeTheme.colors.surfaceCardContainer,
                shape = CircleShape,
            ),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 840, heightDp = 1220)
@Composable
private fun ParandeDialogLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ParandeDialog(
                title = "اینترنت شما قطعه",
                description = "میتونی قصه های آفلاین یا دانلود شده رو گوش کنی",
                primaryButtonText = "برو به صفحه دانلودها",
                onPrimaryClick = {},
                secondaryButtonText = "ارسال مجدد",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = R.drawable.parande_standing,
                size = ParandeDialogSize.Small,
            )

            ParandeDialog(
                title = "اینترنت شما قطعه",
                description = "میتونی قصه های آفلاین یا دانلود شده رو گوش کنی",
                primaryButtonText = "برو به صفحه دانلودها",
                onPrimaryClick = {},
                secondaryButtonText = "ارسال مجدد",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = R.drawable.parande_standing,
                size = ParandeDialogSize.Medium,
            )

            ParandeDialog(
                title = "نظرت رو بهمون بگو",
                description = "با امتیاز دادن به پرنده کمک می‌کنی بهتر بشیم",
                primaryButtonText = "",
                onPrimaryClick = null,
                secondaryButtonText = "ثبت امتیاز",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = null,
                centerContent = {
                    Image(
                        modifier = Modifier.size(width = 200.dp, height = 40.dp),
                        painter = painterResource(R.drawable.rate),
                        contentDescription = "",
                    )
                },
                size = ParandeDialogSize.Small,
            )

            ParandeDialog(
                title = "نظرت رو بهمون بگو",
                description = "با امتیاز دادن به پرنده کمک می‌کنی بهتر بشیم",
                primaryButtonText = "",
                onPrimaryClick = {},
                secondaryButtonText = "ثبت امتیاز",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = null,
                centerContent = {
                    Text(
                        text = "★ ★ ★ ★ ★",
                        style =
                            ParandeTheme.typography.titleMedium.copy(
                                color = ParandeTheme.colors.yellow,
                                textAlign = TextAlign.Center,
                            ),
                    )
                },
                size = ParandeDialogSize.Small,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 840, heightDp = 1220)
@Composable
private fun ParandeDialogDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ParandeDialog(
                title = "اینترنت شما قطعه",
                description = "میتونی قصه های آفلاین یا دانلود شده رو گوش کنی",
                primaryButtonText = "برو به صفحه دانلودها",
                onPrimaryClick = {},
                secondaryButtonText = "ارسال مجدد",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = R.drawable.parande_standing,
                size = ParandeDialogSize.Small,
            )

            ParandeDialog(
                title = "اینترنت شما قطعه",
                description = "میتونی قصه های آفلاین یا دانلود شده رو گوش کنی",
                primaryButtonText = "برو به صفحه دانلودها",
                onPrimaryClick = {},
                secondaryButtonText = "ارسال مجدد",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = R.drawable.parande_standing,
                size = ParandeDialogSize.Medium,
            )

            ParandeDialog(
                title = "نظرت رو بهمون بگو",
                description = "با امتیاز دادن به پرنده کمک می‌کنی بهتر بشیم",
                primaryButtonText = "",
                onPrimaryClick = null,
                secondaryButtonText = "ثبت امتیاز",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = null,
                centerContent = {
                    Image(
                        modifier = Modifier.size(width = 200.dp, height = 40.dp),
                        painter = painterResource(R.drawable.rate),
                        contentDescription = "",
                    )
                },
                size = ParandeDialogSize.Small,
            )

            ParandeDialog(
                title = "نظرت رو بهمون بگو",
                description = "با امتیاز دادن به پرنده کمک می‌کنی بهتر بشیم",
                primaryButtonText = "",
                onPrimaryClick = {},
                secondaryButtonText = "ثبت امتیاز",
                onSecondaryClick = {},
                onCloseClick = {},
                cornerImage = null,
                centerContent = {
                    Text(
                        text = "★ ★ ★ ★ ★",
                        style =
                            ParandeTheme.typography.titleMedium.copy(
                                color = ParandeTheme.colors.yellow,
                                textAlign = TextAlign.Center,
                            ),
                    )
                },
                size = ParandeDialogSize.Small,
            )
        }
    }
}
