package ir.kidzyland.story.feature.interactivestories.web

import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.interactivestories.web.component.InteractiveStoryBackButton
import ir.kidzyland.story.feature.interactivestories.web.component.InteractiveStoryWebView

@Composable
fun InteractiveStoryWebScreenRoot(
    entityId: Long,
    url: String,
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InteractiveStoryWebViewModel = hiltViewModel<
        InteractiveStoryWebViewModel,
        InteractiveStoryWebViewModel.Factory,
    >(
        creationCallback = { factory -> factory.create(entityId) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var webView by remember { mutableStateOf<WebView?>(null) }
    BackHandler { viewModel.onAction(InteractiveStoryWebContract.Action.BackClicked) }
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(InteractiveStoryWebContract.Action.ScreenResumed)
        onPauseOrDispose { viewModel.onAction(InteractiveStoryWebContract.Action.ScreenPaused) }
    }
    LifecycleResumeEffect(webView) {
        val view = webView
        view?.onResume()
        onPauseOrDispose { if (webView === view) view?.onPause() }
    }
    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            InteractiveStoryWebContract.Effect.NavigateBack -> onNavigateBack()
            InteractiveStoryWebContract.Effect.GoBack -> {
                if (webView?.canGoBack() == true) webView?.goBack() else onNavigateBack()
            }
            is InteractiveStoryWebContract.Effect.Reload -> webView?.let { view ->
                if (view.url == effect.url) view.reload() else view.loadUrl(effect.url)
            }
        }
    }
    InteractiveStoryWebScreen(state, title, url, viewModel::onAction, modifier) {
        if (webView != null || state.errorMessage == null) {
            InteractiveStoryWebView(
                url = url,
                onAction = viewModel::onAction,
                onCreated = { webView = it },
                onReleased = { view ->
                    if (webView === view) {
                        webView = null
                        (view.parent as? ViewGroup)?.removeView(view)
                        view.destroy()
                    }
                },
                modifier = Modifier.fillMaxSize().alpha(if (state.isLoading || state.errorMessage != null) 0f else 1f),
            )
        }
    }
}

@Composable
private fun InteractiveStoryWebScreen(
    state: InteractiveStoryWebContract.State,
    title: String,
    url: String,
    onAction: (InteractiveStoryWebContract.Action) -> Unit,
    modifier: Modifier = Modifier,
    webContent: @Composable () -> Unit,
) {
    val pageTitle = title.ifBlank { stringResource(R.string.interactive_stories_title) }
    Box(
        modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .semantics { paneTitle = pageTitle },
    ) {
        webContent()
        if (state.isLoading || state.errorMessage != null) {
            Box(Modifier.matchParentSize().background(ParandeTheme.colors.surfaceBackground)
                .pointerInput(Unit) { detectTapGestures {} })
        }
        Box(Modifier.fillMaxSize()) {
            if (state.errorMessage != null) {
                ParandeFullScreenError(
                    onRetryClick = { onAction(InteractiveStoryWebContract.Action.RetryClicked(url)) },
                    description = state.errorMessage,
                )
            } else if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ParandeLoadingIndicator(modifier = Modifier.size(48.dp), showContainer = true)
                }
            }
        }
        InteractiveStoryBackButton(
            onClick = { onAction(InteractiveStoryWebContract.Action.BackClicked) },
            isContentReady = !state.isLoading && state.errorMessage == null,
            modifier = Modifier.matchParentSize().padding(12.dp),
        )
    }
}

@Preview(name = "بارگذاری داستان تعاملی", locale = "fa", widthDp = 360, heightDp = 760)
@Composable
private fun InteractiveStoryWebPreview() {
    ProvideParandeTheme {
        InteractiveStoryWebScreen(
            state = InteractiveStoryWebContract.State(),
            title = stringResource(R.string.interactive_stories_title),
            url = "",
            onAction = {},
            webContent = {},
        )
    }
}
