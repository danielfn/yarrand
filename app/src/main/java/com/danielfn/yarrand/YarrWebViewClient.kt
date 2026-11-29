package com.danielfn.yarrand

import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class YarrWebViewClient(
    private val isInternal: (String) -> Boolean,
    private val blockExternal: () -> Boolean,
    private val onExternalBlocked: () -> Unit,
    private val openExternal: (String) -> Boolean,
    private val onMainFrameError: (String?) -> Unit,
    private val onPageStarted: () -> Unit,
    private val onPageFinished: () -> Unit,
    private val allowSelfSigned: () -> Boolean,
    private val configuredHost: () -> String,
    private val onSslErrorBlocked: () -> Unit,
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?
    ): Boolean {
        val url = request?.url?.toString() ?: return false

        // Only allow navigation within the configured Yarr server
        return if (isInternal(url)) {
            false // Let WebView handle it
        } else {
            // External links - check preference
            if (blockExternal()) {
                onExternalBlocked()
                true // Block the navigation
            } else {
                // Open external link in browser/app
                openExternal(url)
                true // Prevent WebView from loading
            }
        }
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        onPageStarted()
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        onPageFinished()
        // Removed swipeRefresh.isRefreshing
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            onMainFrameError(error?.description?.toString())
        }
    }

    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
        // If the user has enabled allowing self-signed certs, permit it for localhost or the configured host
        try {
            val allow = allowSelfSigned()
            val sslError = error
            val sslHandler = handler
            val urlHost = sslError?.url?.let { android.net.Uri.parse(it).host } ?: ""
            val configuredHost = configuredHost()

            if (allow && (urlHost == "localhost" || urlHost == "127.0.0.1" || urlHost == configuredHost)) {
                sslHandler?.proceed()
                return
            }
        } catch (e: Exception) {
            // Fall through to cancel below
        }

        // Default: cancel and show a helpful message
        try {
            handler?.cancel()
        } catch (_: Exception) {}
        onSslErrorBlocked()
    }
}
