package ir.kidzyland.core.ui.components.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.avatar.ParandeAvatar
import ir.kidzyland.core.ui.components.avatar.ParandeAvatarSize
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParandeProfileSelector(
    user: ParandeProfileUser,
    state: ParandeProfileSelectorState,
    size: ParandeProfileSelectorSize,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean,
    children: List<ParandeProfileUser> = emptyList(),
) {
    val isStranger =
        state == ParandeProfileSelectorState.Stranger || user.userType == ParandeProfileUserType.Parent
    val innerShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .width(size.width)
            .clip(innerShape)
            .background(
                ParandeTheme.colors.surfaceBackground,
                innerShape,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            CurrentProfileRow(
                user = user,
                state = state,
                expanded = isExpanded,
                onClick = onToggleExpanded,
            )

            AnimatedVisibility(
                visible = isExpanded && !isStranger,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                ) + fadeIn(),
                exit = shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                ) + fadeOut(),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    maxItemsInEachRow = size.maxChildrenInRow,
                ) {
                    if (children.isNotEmpty())
                        children.forEach { child ->
                            UserBadge(
                                name = child.displayName(),
                                imageUrl = child.avatar,
                            )
                        }
                    else
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 4.dp),
                            text = stringResource(R.string.no_other_authorized_child),
                            style = ParandeTheme.typography.titleMedium.copy(
                                color = ParandeTheme.colors.textOnSurface,
                                textAlign = TextAlign.Center,
                            ),
                            maxLines = 1,
                        )
                }
            }
        }
    }
}

@Composable
private fun CurrentProfileRow(
    user: ParandeProfileUser,
    state: ParandeProfileSelectorState,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val isStranger =
        state == ParandeProfileSelectorState.Stranger || user.userType == ParandeProfileUserType.Parent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .conditional(!isStranger) {
                clickable(onClick = onClick)
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ParandeAvatar(
            size = ParandeAvatarSize.Giant,
            imageUrl = user.avatar,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = user.displayHeaderText(state),
            style = ParandeTheme.typography.titleMedium.copy(
                color = ParandeTheme.colors.textOnSurface,
            ),
            maxLines = 1,
        )

        Spacer(modifier = Modifier.weight(1f))

        if (!isStranger)
            SelectorToggle(
                expanded = expanded,
            )
    }
}

@Composable
private fun SelectorToggle(
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = ParandeTheme.colors

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.login_with_other_children),
            style = ParandeTheme.typography.titleSmall,
            color = colors.textOnSurface
        )
        SelectorArrow(expanded = expanded)
    }
}

@Composable
private fun SelectorArrow(expanded: Boolean) {
    val rotation = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "profileSelectorArrowRotation",
    )

    Icon(
        modifier = Modifier
            .size(16.dp)
            .rotate(rotation.value),
        imageVector = Icons.Filled.KeyboardArrowDown,
        contentDescription = null,
        tint = ParandeTheme.colors.brandPrimary,
    )
}

private fun ParandeProfileUser.displayName(): String =
    name?.takeIf { it.isNotBlank() }
        ?: phoneNumber.orEmpty()

@Composable
private fun ParandeProfileUser.displayHeaderText(state: ParandeProfileSelectorState): AnnotatedString =
    when (state) {
        ParandeProfileSelectorState.Authorized -> {
            val safeName = displayName()
            val safeAge = age?.let { "$it ساله" }.orEmpty()

            if (safeAge.isBlank()) {
                AnnotatedString(safeName)
            } else {
                buildAnnotatedString {
                    append(safeName)
                    append("  ")
                    withStyle(
                        SpanStyle(color = ParandeTheme.colors.textOnSurfaceVariant),
                    ) {
                        append(safeAge)
                    }
                }
            }
        }

        ParandeProfileSelectorState.Stranger ->
            AnnotatedString(phoneNumber?.takeIf { it.isNotBlank() } ?: displayName())
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileSelectorPreviewContent() {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        ProfileSelectorPreviewGroup(size = ParandeProfileSelectorSize.Small)
        ProfileSelectorPreviewGroup(size = ParandeProfileSelectorSize.Medium)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, heightDp = 1150, widthDp = 700)
@Composable
private fun ParandeProfileSelectorLightPreview() {
    ProvideParandeTheme(darkTheme = false) { ProfileSelectorPreviewContent() }
}

@Preview(showBackground = true, heightDp = 1150, widthDp = 700)
@Composable
private fun ParandeProfileSelectorDarkPreview() {
    ProvideParandeTheme(darkTheme = true) { ProfileSelectorPreviewContent() }
}

@Composable
private fun ProfileSelectorPreviewGroup(size: ParandeProfileSelectorSize) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileSelectorPreviewItem(
            user = PreviewChildUser,
            state = ParandeProfileSelectorState.Authorized,
            size = size,
            children = PreviewChildren,
        )

        ProfileSelectorPreviewItem(
            user = PreviewChildUser,
            state = ParandeProfileSelectorState.Stranger,
            size = size,
            children = PreviewChildren,
        )

        ProfileSelectorPreviewItem(
            user = PreviewChildUser,
            state = ParandeProfileSelectorState.Authorized,
            size = size,
        )

        ProfileSelectorPreviewItem(
            user = PreviewParentUser,
            state = ParandeProfileSelectorState.Stranger,
            size = size,
        )
    }
}

@Composable
private fun ProfileSelectorPreviewItem(
    user: ParandeProfileUser,
    state: ParandeProfileSelectorState,
    size: ParandeProfileSelectorSize,
    children: List<ParandeProfileUser> = emptyList(),
) {
    var isExpanded by remember { mutableStateOf(false) }

    ParandeProfileSelector(
        user = user,
        state = state,
        size = size,
        onToggleExpanded = { isExpanded = !isExpanded },
        isExpanded = isExpanded,
        children = children,
    )
}
