package ir.kidzyland.story.feature.login.selectchild

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.lerp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.avatar.ParandeAvatar
import ir.kidzyland.core.ui.components.avatar.ParandeAvatarSize
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.component.LoginCard
import ir.kidzyland.story.feature.login.component.LoginScreenScaffold
import ir.kidzyland.story.feature.login.model.AuthorizedChildNavigationData

@Composable
fun SelectChildScreenRoot(
    authorizedChildren: List<AuthorizedChildNavigationData>,
    onNavigateToPhoneNumber: () -> Unit,
    onFinishLogin: () -> Unit,
    onNavigateToAboutUs: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SelectChildViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastHost = LocalParandeToastHost.current

    LaunchedEffect(authorizedChildren) {
        viewModel.onAction(SelectChildContract.Action.Initialize(authorizedChildren))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            SelectChildContract.Effect.NavigateToPhoneNumber -> onNavigateToPhoneNumber()
            SelectChildContract.Effect.NavigateToAboutUs -> onNavigateToAboutUs()
            SelectChildContract.Effect.NavigateToPrivacyPolicy -> onNavigateToPrivacyPolicy()
            SelectChildContract.Effect.FinishLogin -> onFinishLogin()
            is SelectChildContract.Effect.ShowMessage -> {
                toastHost.show(effect.message, ParandeTopToastType.Error)
            }
        }
    }

    SelectChildScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectChildScreen(
    state: SelectChildContract.State,
    onAction: (SelectChildContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowCount = (state.authorizedChildren.size + 2) / 3
    val cardHeight =
        when {
            rowCount > 1 -> 375.dp
            state.errorMessage != null -> 275.dp
            else -> 251.dp
        }

    LoginScreenScaffold(
        modifier = modifier,
        showInformationCard = false,
        onBackClick = { onAction(SelectChildContract.Action.BackClicked) },
        onAboutUsClick = { onAction(SelectChildContract.Action.AboutUsClicked) },
        onPrivacyPolicyClick = {
            onAction(SelectChildContract.Action.PrivacyPolicyClicked)
        },
    ) {
        LoginCard(modifier = Modifier.height(cardHeight)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.login_select_child_title),
                    style = ParandeTheme.typography.titleMedium,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                FlowRow(
                    modifier = Modifier.width(264.dp),
                    maxItemsInEachRow = 3,
                    horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    state.authorizedChildren.forEach { child ->
                        SelectChildItem(
                            child = child,
                            isSelected = child.ssoId == state.selectedChildSsoId,
                            enabled = !state.isLoading,
                            onClick = {
                                onAction(SelectChildContract.Action.ChildClicked(child.ssoId))
                            },
                        )
                    }
                }
                Spacer(Modifier.height(if (rowCount > 1) 28.dp else 32.dp))
                ParandeButton(
                    text = stringResource(R.string.login_select_child_confirm),
                    onClick = { onAction(SelectChildContract.Action.SubmitClicked) },
                    modifier = Modifier.width(215.dp),
                    size = ParandeButtonSize.Small,
                    enabled = state.canSubmit || state.isLoading,
                    loading = state.isLoading,
                )
                state.errorMessage?.let { errorMessage ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMessage.asString(),
                        modifier = Modifier.width(215.dp),
                        style = ParandeTheme.typography.overlineSmall,
                        color = ParandeTheme.colors.error,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectChildItem(
    child: SelectChildContract.AuthorizedChildUiModel,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val ringColor = ParandeTheme.colors.tertiary
    val selectionTransition =
        updateTransition(targetState = isSelected, label = "SelectChildSelection")
    val ringScale by
        selectionTransition.animateFloat(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            },
            label = "SelectChildRingScale",
        ) { selected ->
            if (selected) 1f else 0.88f
        }
    val ringAlpha by
        selectionTransition.animateFloat(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                )
            },
            label = "SelectChildRingAlpha",
        ) { selected ->
            if (selected) 1f else 0f
        }
    val textStyleProgress by
        selectionTransition.animateFloat(
            transitionSpec = { tween(durationMillis = 150) },
            label = "SelectChildTextStyle",
        ) { selected ->
            if (selected) 1f else 0f
        }

    Column(
        modifier = Modifier.width(72.dp).clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier.size(72.dp)
                    .drawBehind {
                        drawCircle(
                            color = ringColor.copy(alpha = ringAlpha),
                            radius = size.minDimension / 2f * ringScale,
                        )
                    },
            contentAlignment = Alignment.Center,
        ) {
            ParandeAvatar(
                size = ParandeAvatarSize.Giant,
                imageModel = child.avatar,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = child.name,
            modifier = Modifier.fillMaxWidth(),
            style =
                lerp(
                    ParandeTheme.typography.bodyLarge,
                    ParandeTheme.typography.titleMedium,
                    textStyleProgress,
                ),
            color = ParandeTheme.colors.textBrand,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private val previewChildren =
    listOf(
        SelectChildContract.AuthorizedChildUiModel(1, "پارسا", null),
        SelectChildContract.AuthorizedChildUiModel(2, "سارا", null),
        SelectChildContract.AuthorizedChildUiModel(3, "آراد", null),
        SelectChildContract.AuthorizedChildUiModel(4, "رها", null),
        SelectChildContract.AuthorizedChildUiModel(5, "سام", null),
    )

@Preview(name = "انتخاب کودک - دو کودک", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SelectTwoChildrenPreview() {
    ProvideParandeTheme {
        SelectChildScreen(
            state = SelectChildContract.State(authorizedChildren = previewChildren.take(2)),
            onAction = {},
        )
    }
}

@Preview(name = "انتخاب کودک - پنج کودک", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SelectFiveChildrenPreview() {
    ProvideParandeTheme {
        SelectChildScreen(
            state = SelectChildContract.State(authorizedChildren = previewChildren),
            onAction = {},
        )
    }
}

@Preview(
    name = "انتخاب کودک - تعاملی",
    showBackground = true,
    widthDp = 360,
    heightDp = 760,
)
@Composable
private fun SelectChildSelectedPreview() {
    var selectedChildSsoId by remember { mutableStateOf<Long?>(2L) }

    ProvideParandeTheme {
        SelectChildScreen(
            state =
                SelectChildContract.State(
                    authorizedChildren = previewChildren.take(2),
                    selectedChildSsoId = selectedChildSsoId,
                    canSubmit = selectedChildSsoId != null,
                ),
            onAction = { action ->
                if (action is SelectChildContract.Action.ChildClicked) {
                    selectedChildSsoId = action.ssoId
                }
            },
        )
    }
}

@Preview(name = "انتخاب کودک - در حال بارگذاری", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SelectChildLoadingPreview() {
    ProvideParandeTheme {
        SelectChildScreen(
            state =
                SelectChildContract.State(
                    authorizedChildren = previewChildren.take(2),
                    selectedChildSsoId = 2,
                    isLoading = true,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "انتخاب کودک - خطا", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SelectChildErrorPreview() {
    ProvideParandeTheme {
        SelectChildScreen(
            state =
                SelectChildContract.State(
                    authorizedChildren = previewChildren.take(2),
                    selectedChildSsoId = 2,
                    errorMessage = UiText.DynamicString("اینترنت رو چک کن"),
                    canSubmit = true,
                ),
            onAction = {},
        )
    }
}
