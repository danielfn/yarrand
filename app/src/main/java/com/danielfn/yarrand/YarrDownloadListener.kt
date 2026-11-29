package com.danielfn.yarrand

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.widget.Toast

/**
 * Handles downloads triggered by the WebView (e.g. Yarr's OPML export, served with
 * Content-Disposition: attachment).
 *
 * DownloadManager runs outside the WebView, so it does not share the WebView cookie
 * jar: the session cookie is copied manually, otherwise an authenticated Yarr would
 * return the login page as the .opml file.
 */
class YarrDownloadListener(
    private val context: Context,
    private val serverUrl: () -> String,
    private val userAgent: () -> String?
) : DownloadListener {

    override fun onDownloadStart(
        url: String?,
        userAgent: String?,
        contentDisposition: String?,
        mimetype: String?,
        contentLength: Long
    ) {
        if (url == null || !ServerUrlMatcher.isInternal(url, serverUrl())) {
            Toast.makeText(context, R.string.download_not_allowed, Toast.LENGTH_SHORT).show()
            return
        }

        val request = DownloadManager.Request(Uri.parse(url)).apply {
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            // Content-Disposition is not surfaced to a DownloadListener (except via a
            // ContentRange/headers workaround), so derive a file name from the URL path.
            setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileNameFromUrl(url))
            // DownloadManager does not use the WebView cookie jar.
            CookieManager.getInstance().getCookie(url)?.let { cookie ->
                addRequestHeader("Cookie", cookie)
            }
            this@YarrDownloadListener.userAgent()?.let { ua ->
                addRequestHeader("User-Agent", ua)
            }
        }

        try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(context, R.string.download_started, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, R.string.download_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun fileNameFromUrl(url: String): String {
        val path = Uri.parse(url).lastPathSegment ?: return DEFAULT_FILE_NAME
        val name = path.substringAfterLast('/')
        return if (name.isBlank()) DEFAULT_FILE_NAME else name
    }

    private companion object {
        const val DEFAULT_FILE_NAME = "yarr.opml"
    }
}
