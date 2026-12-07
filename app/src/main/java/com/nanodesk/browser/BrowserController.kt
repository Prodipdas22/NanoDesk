package com.nanodesk.browser

import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import java.net.URLEncoder

object BrowserController {
    fun resolveAddress(input: String): String {
        val value = input.trim()
        if (value.isEmpty()) return "https://www.google.com"
        val looksLikeUrl = value.contains(".") && !value.contains(" ") &&
            !value.startsWith(".") && !value.endsWith(".")
        return when {
            value.startsWith("https://", true) || value.startsWith("http://", true) -> value
            looksLikeUrl -> "https://$value"
            else -> "https://www.google.com/search?q=" + URLEncoder.encode(value, "UTF-8")
        }
    }

    fun userAgent(desktop: Boolean): String? {
        if (!desktop) return null
        return "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }

    fun configure(
        webView: WebView,
        desktopMode: Boolean,
        initialUrl: String,
        onPageStarted: (String) -> Unit,
        onPageFinished: (String, String) -> Unit,
        onProgress: (Int) -> Unit
    ) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            userAgentString = userAgent(desktopMode)
                ?: android.webkit.WebSettings.getDefaultUserAgent(webView.context)
        }
        webView.isSaveEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val scheme = request.url.scheme?.lowercase()
                return scheme != "http" && scheme != "https"
            }
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                onPageStarted(url)
            }
            override fun onPageFinished(view: WebView, url: String) {
                onPageFinished(url, view.title.orEmpty())
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                onProgress(newProgress)
            }
        }
        if (webView.url == null) webView.loadUrl(initialUrl)
    }
}
