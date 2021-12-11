package ir.vidzy.app.view.activity

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import ir.vidzy.app.R
import kotlinx.android.synthetic.main.activity_pooya_live_show_ativity.*

class PooyaLiveShowActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pooya_live_show_ativity)
        initializeWebView()
        pooyaWebView.loadUrl("https://sepehr.irib.ir/frame/t/pouya")

    }

    override fun onDestroy() {

        try {
            pooyaWebView.loadUrl("")
            pooyaWebView.destroy()
        } catch (e: Exception) {
        }

        super.onDestroy()
    }

    private fun initializeWebView() {
        pooyaWebView.apply {
            setBackgroundColor(Color.BLACK)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    return super.shouldOverrideUrlLoading(view, url)
                }
            }
            isScrollbarFadingEnabled = true
            isClickable = true
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            //add settings
            settings.apply {
                setAppCacheEnabled(true)
                allowFileAccess = true
                allowContentAccess = true
                javaScriptEnabled = true
            }
        }
    }

}