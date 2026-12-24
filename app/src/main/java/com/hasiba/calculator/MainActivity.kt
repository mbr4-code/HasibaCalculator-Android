package com.hasiba.calculator

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var updater: Updater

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
        updater = Updater(this)
        web.addJavascriptInterface(object {
            @JavascriptInterface fun version(): String = updater.versionName()
            @JavascriptInterface fun checkUpdate() = updater.check(true)
            // يفتح تطبيق حِسابي مباشرة ويرسل له الحساب. يرجع false إذا ما هو مثبت.
            @JavascriptInterface fun sendToHesabi(text: String): Boolean {
                val pkg = "sd.hesabi.app"
                try { this@MainActivity.packageManager.getPackageInfo(pkg, 0) } catch (e: Exception) { return false }
                this@MainActivity.runOnUiThread {
                    this@MainActivity.startActivity(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        setPackage(pkg)
                        putExtra(Intent.EXTRA_TEXT, text)
                    })
                }
                return true
            }
        }, "Android")
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.loadUrl("file:///android_asset/index.html")
        updater.check(false)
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
