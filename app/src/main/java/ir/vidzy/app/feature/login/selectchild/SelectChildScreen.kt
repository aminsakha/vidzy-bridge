package ir.vidzy.app.feature.login.selectchild

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.appbar.VidzyAppBar
import ir.kidzyland.core.ui.components.avatar.VidzyAvatar
import ir.kidzyland.core.ui.components.avatar.VidzyAvatarSize
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.progress.VidzyLoadingOverlay
import ir.kidzyland.core.ui.components.surface.VidzySurface
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.domain.model.User

@Composable
fun SelectChildScreenRoot(
    viewModel: SelectChildViewModel = hiltViewModel(),
    authorizedChildren: List<User>,
    onNavigateBack: () -> Unit,
    onFinishLogin: () -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(authorizedChildren) {
        onAction(SelectChildContract.Action.Initialize(authorizedChildren))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            SelectChildContract.Effect.NavigateBack -> onNavigateBack()

            SelectChildContract.Effect.FinishLogin -> onFinishLogin()

            is SelectChildContract.Effect.ShowMessage -> {
                val text = effect.message.asString(context)
                if (text.isNotBlank()) {
                    Toaster.error(context, text)
                }
            }
        }
    }

    SelectChildScreen(state = state, onAction = onAction)
}

@Composable
private fun SelectChildScreen(
    state: SelectChildContract.State,
    onAction: (SelectChildContract.Action) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .conditional(state.isLoading) { blur(8.dp) }
                    .background(VidzyTheme.colors.surfaceBackground)
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VidzyAppBar(
                modifier = Modifier
                    .padding(top = 16.dp, end = 16.dp, start = 16.dp)
                    .fillMaxWidth(),
                title = stringResource(R.string.child_choose),
                onBackClick = { onAction(SelectChildContract.Action.BackClicked) },
            )

            VidzySurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, start = 16.dp, end = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 50.dp, bottom = 72.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 40.dp),
                        text = stringResource(R.string.login_select_child_title),
                        style =
                            VidzyTheme.typography.paragraphSmall.copy(
                                color = VidzyTheme.colors.textBrand,
                                textAlign = TextAlign.Center,
                            ),
                        maxLines = 1,
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 40.dp),
                        text = stringResource(R.string.login_select_child_subtitle),
                        style =
                            VidzyTheme.typography.paragraphSmall.copy(
                                color = VidzyTheme.colors.textBrand,
                                textAlign = TextAlign.Center,
                            ),
                        maxLines = 1,
                    )

                    Spacer(Modifier.height(43.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                    ) {
                        itemsIndexed(
                            items = state.authorizedChildUiModels,
                            key = { index, child -> "${child.ssoId}:$index" },
                        ) { _, child ->
                            SelectChildItem(
                                authorizedChildUiModel = child,
                                isSelected = state.selectedChildSsoId == child.ssoId,
                                enabled = !state.isLoading,
                                onClick = {
                                    onAction(SelectChildContract.Action.ChildClicked(child))
                                },
                            )
                        }
                    }

                    Spacer(Modifier.height(60.dp))

                    VidzyButton(
                        text = stringResource(R.string.login_confirm_button),
                        onClick = { onAction(SelectChildContract.Action.SubmitClicked) },
                        style = VidzyButtonStyle.Text.Filled.Primary,
                        buttonSpec = VidzyButtonSpec.Medium,
                        enabled = state.canSubmit,
                    )
                }
            }
        }

        if (state.isLoading) {
            VidzyLoadingOverlay()
        }
    }
}

@Composable
private fun SelectChildItem(
    authorizedChildUiModel: SelectChildContract.AuthorizedChildUiModel,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val borderAlpha by
    animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(durationMillis = SELECT_CHILD_BORDER_ANIMATION_DURATION),
        label = "SelectChildBorderAlpha",
    )
    val borderScale by
    animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.9f,
        animationSpec = tween(durationMillis = SELECT_CHILD_BORDER_ANIMATION_DURATION),
        label = "SelectChildBorderScale",
    )

    Column(
        modifier = Modifier
            .width(96.dp)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.size(70.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            alpha = borderAlpha
                            scaleX = borderScale
                            scaleY = borderScale
                        }
                        .border(
                            width = 3.dp,
                            color = VidzyTheme.colors.borderDefault,
                            shape = CircleShape,
                        )
            )

            VidzyAvatar(
                size = VidzyAvatarSize.Large,
                imageUrl = authorizedChildUiModel.avatar,
                contentDescription = authorizedChildUiModel.name,
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = authorizedChildUiModel.name,
            style =
                VidzyTheme.typography.caption.copy(
                    color = VidzyTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val SELECT_CHILD_BORDER_ANIMATION_DURATION = 150

@Preview(name = "Select Child Screen", showBackground = true, device = "id:Nexus S")
@Preview(name = "Select Child Screen", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SelectChildScreenPreview() {
    ProvideVidzyTheme {
        SelectChildScreen(
            state =
                SelectChildContract.State(
                    authorizedChildUiModels =
                        listOf(
                            SelectChildContract.AuthorizedChildUiModel(
                                ssoId = 1,
                                name = "ندا رستم پور ۱۲۱۲",
                                avatar = null,
                            ),
                            SelectChildContract.AuthorizedChildUiModel(
                                ssoId = 2,
                                name = "ندا رستم پور ۱۲.34",
                                avatar = null,
                            ),
                        ),
                    selectedChildSsoId = 2,
                ),
            onAction = {},
        )
    }
}
