package com.hasiba.calculator

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true   // needed so saved calculations persist (localStorage)
            allowFileAccess = true
            allowContentAccess = false
        }
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.loadUrl("file:///android_asset/index.html")
    }

    // Back button: close an open popup first, then leave the app.
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript(
            "(function(){var o=document.querySelectorAll('.sheet.open');" +
            "o.forEach(function(s){s.classList.remove('open')});return o.length;})()"
        ) { result ->
            if (result == null || result == "0") finish()
        }
    }
}
