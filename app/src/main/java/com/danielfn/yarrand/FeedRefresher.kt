package com.danielfn.yarrand

import android.webkit.JavascriptInterface
import android.webkit.WebView
import org.json.JSONObject

interface RefreshCallbacks {
    fun onStarted()                 // refresh request accepted
    fun onPending(pending: Int)     // one call per status poll
    fun onFinished()                // running == 0
    fun onFailed()                  // POST failed, network error
}

class FeedRefresher(
    private val webView: WebView,
    private val callbacks: RefreshCallbacks,
    private val serverUrl: () -> String,
) {
    private val context get() = webView.context

    init {
        webView.addJavascriptInterface(RefreshStatusInterface(), "AndroidRefreshStatus")
    }

    // Interface for JS to call with refresh status
    private inner class RefreshStatusInterface {
        @JavascriptInterface
        fun onStatusUpdate(pending: Int) {
            webView.post {
                if (pending > 0) {
                    callbacks.onPending(pending)
                } else {
                    callbacks.onFinished()
                }
            }
        }

        @JavascriptInterface
        fun onComplete() {
            webView.post {
                callbacks.onFailed()
            }
        }
    }

    fun refreshFeeds() {
        // Call the Yarr API to refresh feeds, then poll /api/status until running==0
        val serverUrl = JSONObject.quote(serverUrl())
        val script = JsAssets.load(context, "refresh.js")
            .replace("\"__SERVER_URL__\"", serverUrl)
        webView.evaluateJavascript(script, null)
    }
}
