package com.danielfn.yarrand

import android.content.Context
import android.webkit.WebView
import org.json.JSONObject

object JsAssets {
    fun load(context: Context, name: String): String =
        context.assets.open("js/$name").bufferedReader().use { it.readText() }

    /** JavaScript that appends a stylesheet from assets/css, once per page load. */
    fun cssInjectionScript(context: Context, name: String): String {
        val css = context.assets.open("css/$name").bufferedReader().use { it.readText() }
        return """
            (function() {
                var id = 'yarrand-css-$name';
                if (document.getElementById(id)) return 'already';
                var style = document.createElement('style');
                style.id = id;
                style.textContent = ${JSONObject.quote(css)};
                document.head.appendChild(style);
                return 'injected';
            })();
        """.trimIndent()
    }

    fun injectCss(webView: WebView, name: String) {
        webView.evaluateJavascript(cssInjectionScript(webView.context, name), null)
    }
}
