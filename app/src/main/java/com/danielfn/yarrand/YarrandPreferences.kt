package com.danielfn.yarrand

import android.content.Context
import android.content.SharedPreferences

class YarrandPreferences(context: Context) {
    private val preferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME = "yarrand_prefs"
        private const val KEY_SERVER_URL = "server_url"
        private const val KEY_ALLOW_SELF_SIGNED = "allow_self_signed"
        private const val KEY_PERSIST_AUTH = "persist_auth"
        private const val KEY_BLOCK_EXTERNAL_LINKS = "block_external_links"
        private const val DEFAULT_URL = ""
    }

    fun getServerUrl(): String {
        return preferences.getString(KEY_SERVER_URL, DEFAULT_URL) ?: DEFAULT_URL
    }

    fun setServerUrl(url: String) {
        preferences.edit().putString(KEY_SERVER_URL, url.trim()).apply()
    }

    fun isPersistAuthEnabled(): Boolean {
        return preferences.getBoolean(KEY_PERSIST_AUTH, true)
    }

    fun setPersistAuth(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_PERSIST_AUTH, enabled).apply()
    }

    fun isAllowSelfSignedEnabled(): Boolean {
        return preferences.getBoolean(KEY_ALLOW_SELF_SIGNED, false)
    }

    fun setAllowSelfSigned(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_ALLOW_SELF_SIGNED, enabled).apply()
    }

    fun isBlockExternalLinksEnabled(): Boolean {
        // false = open external links outside the app (browser or matching app)
        return preferences.getBoolean(KEY_BLOCK_EXTERNAL_LINKS, false)
    }

    fun setBlockExternalLinks(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_BLOCK_EXTERNAL_LINKS, enabled).apply()
    }
}
