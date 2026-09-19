package ir.kidzyland.story.feature.info

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R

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
                modifier = Modifier.fillMaxHeight().fillMaxWidth().widthIn(max = 360.dp),
            ) {
                val illustrationHeight = maxWidth / INFO_ILLUSTRATION_ASPECT_RATIO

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

                ParandeTopBar(
                    title = title,
                    actionOneIcon = R.drawable.ic_login_back,
                    onActionOneClick = { onAction(InfoContract.Action.BackClicked) },
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                )

                InfoBody(
                    state = state,
                    onRetryClick = { onAction(InfoContract.Action.RetryClicked) },
                    modifier =
                        Modifier.fillMaxSize()
                            .padding(
                                top = 96.dp,
                                start = 24.dp,
                                end = 24.dp,
                                bottom =
                                    if (pageType == InfoPageType.PrivacyPolicy) {
                                        illustrationHeight
                                    } else {
                                        24.dp
                                    },
                            ),
                )
            }
        }
    }
}

@Composable
private fun InfoBody(
    state: InfoContract.State,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when {
            state.isLoading -> ParandeLoadingIndicator()
            state.errorMessage != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = state.errorMessage.asString(),
                        style = ParandeTheme.typography.bodyMedium,
                        color = ParandeTheme.colors.textOnSurface,
                        textAlign = TextAlign.Center,
                    )
                    ParandeButton(
                        text = stringResource(R.string.info_retry),
                        onClick = onRetryClick,
                        size = ParandeButtonSize.Small,
                    )
                }
            }

            else -> InfoContent(content = state.content)
        }
    }
}

@Composable
private fun InfoContent(content: String) {
    val textColor = ParandeTheme.colors.textOnSurface
    val annotatedContent =
        remember(content, textColor) {
            AnnotatedString.fromHtml(
                htmlString = content,
                linkStyles =
                    TextLinkStyles(
                        style =
                            SpanStyle(
                                color = textColor,
                                textDecoration = TextDecoration.Underline,
                            )
                    ),
            )
        }

    Text(
        text = annotatedContent,
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        style = ParandeTheme.typography.bodyMedium,
        color = textColor,
        textAlign = TextAlign.Right,
    )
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

private const val INFO_ILLUSTRATION_ASPECT_RATIO = 360f / 257f
