package ir.kidzyland.story.feature.info

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.info.component.INFO_ILLUSTRATION_ASPECT_RATIO
import ir.kidzyland.story.feature.info.component.InfoContent

@Composable
fun InfoScreenRoot(
    pageType: InfoPageType,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InfoViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(pageType) {
        viewModel.onAction(InfoContract.Action.PageRequested(pageType))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            InfoContract.Effect.NavigateBack -> onNavigateBack()
        }
    }

    InfoScreen(
        state = state.takeIf { it.pageType != null } ?: state.copy(pageType = pageType),
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun InfoScreen(
    state: InfoContract.State,
    onAction: (InfoContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageType = state.pageType ?: return
    val title =
        stringResource(
            when (pageType) {
                InfoPageType.AboutUs -> R.string.info_about_title
                InfoPageType.PrivacyPolicy -> R.string.info_privacy_title
            }
        )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxHeight().fillMaxWidth().widthIn(max = 360.dp)
            ) {
                val illustrationHeight = maxWidth / INFO_ILLUSTRATION_ASPECT_RATIO

                Crossfade(
                    targetState = state.isLoading to (state.errorMessage != null),
                    modifier = Modifier.fillMaxSize(),
                    label = "InfoContentState",
                ) { (isLoading, hasError) ->
                    when {
                        isLoading ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                ParandeLoadingIndicator()
                            }
                        hasError ->
                            ParandeFullScreenError(
                                onRetryClick = { onAction(InfoContract.Action.RetryClicked) },
                                description =
                                    state.errorMessage
                                        ?: UiText.StringResource(
                                            ir.kidzyland.core.ui.R.string
                                                .full_screen_error_description
                                        ),
                            )
                        else ->
                            Box(Modifier.fillMaxSize()) {
                                if (pageType == InfoPageType.PrivacyPolicy) {
                                    SubcomposeAsyncImage(
                                        model = R.drawable.info_privacy_bottom_illustration,
                                        contentDescription = null,
                                        modifier =
                                            Modifier.align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .aspectRatio(INFO_ILLUSTRATION_ASPECT_RATIO),
                                        contentScale = ContentScale.FillWidth,
                                    )
                                }
                                InfoContent(
                                    content = state.content,
                                    modifier =
                                        Modifier.fillMaxSize()
                                            .padding(
                                                top = 96.dp,
                                                start = 24.dp,
                                                end = 24.dp,
                                                bottom =
                                                    if (pageType == InfoPageType.PrivacyPolicy)
                                                        illustrationHeight
                                                    else 24.dp,
                                            ),
                                )
                            }
                    }
                }
                ParandeTopBar(
                    title = title,
                    actionOneIcon = R.drawable.ic_login_back,
                    onActionOneClick = { onAction(InfoContract.Action.BackClicked) },
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                )
            }
        }
    }
}

@Preview(name = "درباره پرنده", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun AboutUsPreview() {
    ProvideParandeTheme {
        InfoScreen(
            state =
                InfoContract.State(
                    pageType = InfoPageType.AboutUs,
                    content =
                        "<b>پرنده؛ قصه‌های صوتی کودکانه</b><br><br>" +
                            "دوران کودکی همه ما با قصه گره خورده است؛ قصه‌هایی که ما را به دنیای خیال می‌برند.",
                    isLoading = false,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "حریم خصوصی", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun PrivacyPolicyPreview() {
    ProvideParandeTheme {
        InfoScreen(
            state =
                InfoContract.State(
                    pageType = InfoPageType.PrivacyPolicy,
                    content =
                        "در پرنده، امنیت و حفظ اطلاعات شخصی شما مهم است و از آن‌ها با دقت و مسئولیت‌پذیری محافظت می‌کنیم.",
                    isLoading = false,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "اطلاعات - خطا", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun InfoErrorPreview() {
    ProvideParandeTheme {
        InfoScreen(
            state =
                InfoContract.State(
                    pageType = InfoPageType.AboutUs,
                    isLoading = false,
                    errorMessage = UiText.DynamicString("اینترنت رو چک کن"),
                ),
            onAction = {},
        )
    }
}

@Preview(name = "اطلاعات - بارگذاری", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun InfoLoadingPreview() {
    ProvideParandeTheme {
        InfoScreen(
            state = InfoContract.State(pageType = InfoPageType.AboutUs),
            onAction = {},
        )
    }
}
