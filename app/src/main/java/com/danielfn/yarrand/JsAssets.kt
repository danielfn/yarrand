package com.danielfn.yarrand

import android.content.Context

object JsAssets {
    fun load(context: Context, name: String): String =
        context.assets.open("js/$name").bufferedReader().use { it.readText() }
}
