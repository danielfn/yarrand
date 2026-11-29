package com.danielfn.yarrand

object ServerUrlMatcher {
    fun isInternal(url: String, serverUrl: String): Boolean = url.startsWith(serverUrl)
    fun isValid(url: String): Boolean = url.startsWith("http://") || url.startsWith("https://")
}
