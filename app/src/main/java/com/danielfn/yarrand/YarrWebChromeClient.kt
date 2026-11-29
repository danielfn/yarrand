package com.danielfn.yarrand

import android.content.Intent
import android.net.Uri
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView

class YarrWebChromeClient(
    private val onProgress: (Int) -> Unit,
    private val onTitle: (String?) -> Unit,
    private val showFileChooser: (Intent) -> Boolean,
    private val onFileChooserPending: (ValueCallback<Array<Uri>>) -> Unit,
) : WebChromeClient() {

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)
        onProgress(newProgress)
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        super.onReceivedTitle(view, title)
        onTitle(title)
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        val intent = fileChooserParams?.createIntent() ?: run {
            filePathCallback.onReceiveValue(null)
            return false
        }

        // Resolve any callback still pending from a previous chooser invocation
        // (exactly once) and hand the new one to the activity.
        onFileChooserPending(filePathCallback)

        // If the launch fails, [showFileChooser] resolves the callback with null.
        return showFileChooser(intent)
    }
}
