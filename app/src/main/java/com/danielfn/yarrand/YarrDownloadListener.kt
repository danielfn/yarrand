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

        val fileName = fileName(contentDisposition, url)
        val request = DownloadManager.Request(Uri.parse(url)).apply {
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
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

    /**
     * Preferred: the filename Yarr sends in Content-Disposition
     * (e.g. `attachment; filename="subscriptions_2026-11-29_11-14-36.opml"`).
     * Fallback: last URL path segment, then a timestamped default.
     */
    private fun fileName(contentDisposition: String?, url: String): String {
        val fromHeader = contentDisposition
            ?.let { FILENAME_REGEX.find(it)?.groupValues?.get(1) }
            ?.takeIf { it.isNotBlank() }
        if (fromHeader != null) return sanitize(fromHeader)

        val fromUrl = Uri.parse(url).lastPathSegment
            ?.substringAfterLast('/')
            ?.takeIf { it.isNotBlank() && it.contains('.') }
        if (fromUrl != null) return sanitize(fromUrl)

        val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US)
            .format(java.util.Date())
        return sanitize("subscriptions_$stamp.opml")
    }

    private fun sanitize(name: String): String = name.replace(Regex("[^A-Za-z0-9._-]"), "_").take(120)

    private companion object {
        val FILENAME_REGEX = Regex("""filename="([^"]+)"""")
        const val DEFAULT_FILE_NAME = "yarr.opml"
    }
}
