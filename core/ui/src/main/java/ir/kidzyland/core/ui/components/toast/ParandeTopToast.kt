package ir.kidzyland.core.ui.components.toast

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import kotlinx.coroutines.delay

enum class ParandeTopToastType {
    Primary,
    Error,
    Success,
    Secondary,
    Info,
}

enum class ParandeTopToastDuration(internal val milliseconds: Long) {
    Short(2_000L),
    Long(3_500L),
}

@Composable
fun ParandeTopToast(
    message: String,
    modifier: Modifier = Modifier,
    type: ParandeTopToastType = ParandeTopToastType.Primary,
    duration: ParandeTopToastDuration = ParandeTopToastDuration.Short,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    onLeadingIconClick: (() -> Unit)? = null,
    onTrailingIconClick: (() -> Unit)? = null,
) {
    val visibilityState =
        remember {
            MutableTransitionState(false).apply {
                targetState = true
            }
        }

    LaunchedEffect(message, duration) {
        visibilityState.targetState = true
        delay(duration.milliseconds)
        visibilityState.targetState = false
    }

    if (visibilityState.currentState || visibilityState.targetState) {
        Popup(
            alignment = Alignment.TopCenter,
            onDismissRequest = {},
            properties =
                PopupProperties(
                    focusable = false,
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                ),
        ) {
            AnimatedVisibility(
                visibleState = visibilityState,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            ) {
                ParandeTopToastContent(
                    message = message,
                    modifier = modifier,
                    type = type,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    onLeadingIconClick = onLeadingIconClick,
                    onTrailingIconClick = onTrailingIconClick,
                )
            }
        }
    }
}

@Composable
fun ParandeTopToastContent(
    message: String,
    modifier: Modifier = Modifier,
    type: ParandeTopToastType = ParandeTopToastType.Primary,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    onLeadingIconClick: (() -> Unit)? = null,
    onTrailingIconClick: (() -> Unit)? = null,
) {
    val containerColor =
        when (type) {
            ParandeTopToastType.Primary -> ParandeTheme.colors.brandPrimary
            ParandeTopToastType.Error -> ParandeTheme.colors.error
            ParandeTopToastType.Success -> ParandeTheme.colors.success
            ParandeTopToastType.Secondary -> ParandeTheme.colors.brandSecondary
            ParandeTopToastType.Info -> ParandeTheme.colors.tertiary
        }
    val contentColor =
        when (type) {
            ParandeTopToastType.Primary -> ParandeTheme.colors.onBrandPrimary
            ParandeTopToastType.Error -> ParandeTheme.colors.onError
            ParandeTopToastType.Success -> ParandeTheme.colors.onSuccess
            ParandeTopToastType.Secondary -> ParandeTheme.colors.onBrandSecondary
            ParandeTopToastType.Info -> ParandeTheme.colors.onTertiary
        }
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier =
            modifier.semantics {
                liveRegion = LiveRegionMode.Polite
            }
    ) {
        Box(
            modifier =
                Modifier.matchParentSize()
                    .padding(bottom = 1.dp)
                    .offset { IntOffset(x = 0, y = 1.dp.roundToPx()) }
                    .background(ParandeTheme.colors.borderDefault, shape)
        )
        Box(
            modifier =
                Modifier.matchParentSize()
                    .padding(bottom = 1.dp)
                    .background(containerColor, shape)
                    .border(
                        BorderStroke(1.dp, ParandeTheme.colors.borderDefault),
                        shape,
                    )
        )
        Row(
            modifier = Modifier.heightIn(min = 40.dp).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingIcon?.let {
                ParandeTopToastIcon(
                    icon = it,
                    tint = contentColor,
                    onClick = onLeadingIconClick,
                )
            }

            BasicText(
                text = message,
                modifier = Modifier.weight(1f, fill = false),
                style =
                    ParandeTheme.typography.labelTiny.copy(
                        color = contentColor,
                        textAlign = TextAlign.Center,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            trailingIcon?.let {
                ParandeTopToastIcon(
                    icon = it,
                    tint = contentColor,
                    onClick = onTrailingIconClick,
                )
            }
        }
    }
}

@Composable
private fun ParandeTopToastIcon(
    @DrawableRes icon: Int,
    tint: Color,
    onClick: (() -> Unit)?,
) {
    Image(
        painter = painterResource(icon),
        contentDescription = null,
        modifier =
            Modifier.size(24.dp).then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        colorFilter = ColorFilter.tint(tint),
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 320)
@Composable
private fun ParandeTopToastPreview() {
    ProvideParandeTheme {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .background(ParandeTheme.colors.surfaceCard)
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ParandeTopToastType.entries.forEach { type ->
                ParandeTopToastContent(
                    message = "رفت تو لیست قصه‌هایی که دوست داری",
                    type = type,
                    leadingIcon = R.drawable.arrow,
                    trailingIcon = R.drawable.arrow,
                )
            }
        }
    }
}
