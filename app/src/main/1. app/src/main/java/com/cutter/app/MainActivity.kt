package com.cutter.app

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val webView = WebView(this)
            setContentView(webView)

            webView.settings.javaScriptEnabled = true
            webView.settings.domStorageEnabled = true
            webView.addJavascriptInterface(Bridge(), "AndroidBridge")

            webView.webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        showError("Ошибка загрузки index.html: ${error?.description}")
                    }
                }
            }
            webView.loadUrl("file:///android_asset/index.html")
        } catch (e: Throwable) {
            showError("Ошибка запуска: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private fun showError(msg: String) {
        val tv = TextView(this).apply {
            text = msg
            setPadding(40, 80, 40, 80)
            textSize = 15f
        }
        setContentView(tv)
    }

    inner class Bridge {
        @JavascriptInterface
        fun copyText(text: String) {
            runOnUiThread {
                val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("cutter", text))
            }
        }

        @JavascriptInterface
        fun shareText(text: String) {
            runOnUiThread {
                val i = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(i, "Открыть в Termux / заметках"))
            }
        }
    }
}
