package com.danielfn.yarrand

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView

interface RefreshCallbacks {
    fun onStarted()                 // refresh request accepted
    fun onPending(pending: Int)     // one call per status poll
    fun onFinished()                // running == 0
    fun onFailed()                  // POST failed, network error, timeout
}

class FeedRefresher(
    private val webView: WebView,
    private val callbacks: RefreshCallbacks,
    private val serverUrl: () -> String,
) {
    private val context get() = webView.context
    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var running = false

    private val safetyReset = Runnable {
        if (running) {
            running = false
            callbacks.onFailed()
        }
    }

    init {
        webView.addJavascriptInterface(RefreshStatusInterface(), "AndroidRefreshStatus")
    }

    // Interface for JS to call with refresh status
    private inner class RefreshStatusInterface {
        @JavascriptInterface
        fun onStatusUpdate(pending: Int) {
            webView.post {
                callbacks.onPending(pending)
            }
        }

        @JavascriptInterface
        fun onComplete(failed: Boolean) {
            webView.post {
                finish(failed)
            }
        }
    }

    fun refreshFeeds() {
        if (running) return

        val url = webView.url
        if (url == null || !ServerUrlMatcher.isInternal(url, serverUrl())) {
            callbacks.onFailed()
            return
        }

        running = true
        handler.postDelayed(safetyReset, SAFETY_TIMEOUT_MS)
        callbacks.onStarted()
        // Call the Yarr API to refresh feeds, then poll /api/status until running==0
        webView.evaluateJavascript(JsAssets.load(context, "refresh.js"), null)
    }

    fun stop() {
        handler.removeCallbacks(safetyReset)
    }

    private fun finish(failed: Boolean) {
        stop()
        running = false
        if (failed) {
            callbacks.onFailed()
        } else {
            callbacks.onFinished()
        }
    }

    private companion object {
        const val SAFETY_TIMEOUT_MS = 90_000L
    }
}
