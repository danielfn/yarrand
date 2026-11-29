package com.danielfn.yarrand

import java.net.URI

/**
 * Origin comparator for URLs: two URLs are the same origin when scheme, host and
 * effective (default-resolved) port match. This prevents prefix tricks such as
 * `http://host:7070.evil.com` passing for `http://host:7070`.
 */
object ServerUrlMatcher {
    /**
     * "scheme://host:port" with lowercase scheme/host and default ports resolved
     * (https -> 443, http -> 80), or null for non-http(s) or unparseable URLs.
     */
    private fun origin(url: String): String? = try {
        val u = URI(url.trim())
        val scheme = u.scheme?.lowercase()
        val host = u.host?.lowercase()
        when {
            scheme != "http" && scheme != "https" -> null
            host == null -> null
            else -> {
                val port = u.port.takeIf { it != -1 } ?: if (scheme == "https") 443 else 80
                "$scheme://$host:$port"
            }
        }
    } catch (e: Exception) {
        null
    }

    fun isValid(url: String): Boolean = origin(url) != null

    /** Same scheme, host and effective port as the configured server. */
    fun isInternal(url: String, serverUrl: String): Boolean {
        val o = origin(url) ?: return false
        return o == origin(serverUrl)
    }
}
