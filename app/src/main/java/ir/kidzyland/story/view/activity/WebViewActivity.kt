package ir.kidzyland.story.view.activity

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.ActivityWebViewBinding
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show
import ir.kidzyland.story.view.widget.Toaster

@AndroidEntryPoint
class WebViewActivity : BaseActivity() {

    override fun activityName(): String = "WebViewActivity"

    private lateinit var binding: ActivityWebViewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val url = intent.getStringExtra(EXTRA_URL)?.trim()
        if (url.isNullOrBlank()) {
            AppLog.e("WebViewActivity -> Empty url")
            Toaster.error(this, R.string.error_server_unknown)
            finish()
            return
        }

        registerBackPressHandler()
        initializeViews()
        loadPage(url)
    }

    private fun initializeViews() = with(binding) {
        btnBack.setStoryClickListener { handleBackNavigation() }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadPage(url: String) = with(binding) {
        loading.show()
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                loading.show()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                loading.gone()
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == false) return
                loading.gone()
                AppLog.e("WebViewActivity -> onReceivedError: ${error?.description}")
                Toaster.error(this@WebViewActivity, R.string.error_no_network_try_again)
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?
            ) {
                if (request?.isForMainFrame == false) return
                loading.gone()
                AppLog.e(
                    "WebViewActivity -> onReceivedHttpError: ${
                        errorResponse?.reasonPhrase ?: errorResponse?.statusCode
                    }"
                )
                Toaster.error(this@WebViewActivity, R.string.error_server_unknown)
            }
        }

        try {
            webView.loadUrl(url)
        } catch (throwable: Throwable) {
            loading.gone()
            AppLog.e("WebViewActivity -> loadUrl failed: ${throwable.message}")
            Toaster.error(this@WebViewActivity, R.string.error_server_unknown)
            finish()
        }
    }

    private fun handleBackNavigation() {
        if (::binding.isInitialized && binding.webView.canGoBack()) {
            binding.webView.goBack()
        } else {
            finish()
        }
    }

    override fun onDestroy() {
        if (::binding.isInitialized) {
            binding.webView.apply {
                stopLoading()
                destroy()
            }
        }
        super.onDestroy()
    }

    private fun registerBackPressHandler() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackNavigation()
                }
            })
    }

    companion object {
        private const val EXTRA_URL = "extra.url"

        fun show(context: Context, url: String) {
            context.startActivity(Intent(context, WebViewActivity::class.java).apply {
                putExtra(EXTRA_URL, url)
            })
        }
    }
}
