package ir.kidzyland.story.feature.login.selectchild

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.component.LoginCard
import ir.kidzyland.story.feature.login.component.LoginScreenScaffold

@Composable
fun SelectChildScreenRoot(
    authorizedChildren: List<User>,
    onNavigateToPhoneNumber: () -> Unit,
    onFinishLogin: (displayName: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SelectChildViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(authorizedChildren) {
        viewModel.onAction(SelectChildContract.Action.Initialize(authorizedChildren))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            SelectChildContract.Effect.NavigateToPhoneNumber -> onNavigateToPhoneNumber()
            is SelectChildContract.Effect.FinishLogin -> onFinishLogin(effect.displayName)
            is SelectChildContract.Effect.ShowMessage -> {
                val message = effect.message.asString(context)
                if (message.isNotBlank()) Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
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
                    horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.Start),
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
//    val previewAvatar = if (LocalInspectionMode.current) ir.kidzyland.core.ui.R.drawable.ic_placeholder_avatar_core_version else null

    Column(
        modifier = Modifier.width(72.dp).clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier.size(72.dp)
                    .then(
                        if (isSelected) {
                            Modifier.border(3.dp, ParandeTheme.colors.tertiary, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
            contentAlignment = Alignment.Center,
        ) {
            ParandeAvatar(
                size = ParandeAvatarSize.Giant,
                imageModel =  child.avatar,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = child.name,
            modifier = Modifier.fillMaxWidth(),
            style =
                if (isSelected) {
                    ParandeTheme.typography.titleMedium
                } else {
                    ParandeTheme.typography.bodyLarge
                },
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

@Preview(name = "انتخاب کودک - انتخاب‌شده", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SelectChildSelectedPreview() {
    ProvideParandeTheme {
        SelectChildScreen(
            state =
                SelectChildContract.State(
                    authorizedChildren = previewChildren.take(2),
                    selectedChildSsoId = 2,
                ),
            onAction = {},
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
                ),
            onAction = {},
        )
    }
}
