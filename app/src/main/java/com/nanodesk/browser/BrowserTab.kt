package com.nanodesk.browser

import android.webkit.WebView

/**
 * A tab owns its WebView instance. Developer and automation modules can later
 * attach to this model without changing the browser UI contract.
 */
data class BrowserTab(
    val id: String,
    var title: String = "New tab",
    var url: String = "https://www.google.com",
    var progress: Int = 0,
    var webView: WebView? = null
)
