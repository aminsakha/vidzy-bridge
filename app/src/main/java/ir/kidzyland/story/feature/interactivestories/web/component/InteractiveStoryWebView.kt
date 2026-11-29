package ir.kidzyland.story.feature.interactivestories.web.component

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import ir.kidzyland.story.feature.interactivestories.web.InteractiveStoryWebContract.Action
import ir.kidzyland.story.feature.interactivestories.web.validatedStoryUrl

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun InteractiveStoryWebView(
    url: String,
    onAction: (Action) -> Unit,
    onCreated: (WebView) -> Unit,
    onReleased: (WebView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnAction by rememberUpdatedState(onAction)
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    allowFileAccess = false
                    allowContentAccess = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val blocked = request.url.toString().validatedStoryUrl() == null
                        if (blocked && request.isForMainFrame) currentOnAction(Action.NavigationBlocked)
                        return blocked
                    }

                    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                        if (url.validatedStoryUrl() == null) {
                            view.stopLoading()
                            currentOnAction(Action.NavigationBlocked)
                        } else currentOnAction(Action.PageStarted(url))
                    }

                    override fun onPageCommitVisible(view: WebView, url: String) {
                        currentOnAction(Action.PageCommitVisible(url))
                    }

                    override fun onPageFinished(view: WebView, url: String) {
                        currentOnAction(Action.PageFinished(url, view.canGoBack()))
                    }

                    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                        currentOnAction(Action.HistoryChanged(view.canGoBack()))
                    }

                    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                        if (request.isForMainFrame) currentOnAction(Action.PageError(request.url.toString(), error.errorCode))
                    }

                    override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
                        if (request.isForMainFrame) currentOnAction(Action.PageError(request.url.toString(), response.statusCode))
                    }

                    override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                        handler.cancel()
                        currentOnAction(Action.PageError(error.url, ERROR_FAILED_SSL_HANDSHAKE))
                    }

                    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                        onReleased(view)
                        currentOnAction(Action.RendererGone)
                        return true
                    }
                }
                onCreated(this)
                val safeUrl = url.validatedStoryUrl()
                if (safeUrl != null) {
                    currentOnAction(Action.PageStarted(safeUrl))
                    loadUrl(safeUrl)
                } else currentOnAction(Action.NavigationBlocked)
            }
        },
        onRelease = onReleased,
    )
}
