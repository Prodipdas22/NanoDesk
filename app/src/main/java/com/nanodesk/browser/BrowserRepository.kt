package com.nanodesk.browser

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedPage(val title: String, val url: String)

class BrowserRepository(context: Context) {
    private val prefs = context.getSharedPreferences("nanodesk_prefs", Context.MODE_PRIVATE)

    var darkMode: Boolean
        get() = prefs.getBoolean("dark_mode", true)
        set(value) { prefs.edit().putBoolean("dark_mode", value).apply() }

    var desktopMode: Boolean
        get() = prefs.getBoolean("desktop_mode", false)
        set(value) { prefs.edit().putBoolean("desktop_mode", value).apply() }

    val bookmarks: List<SavedPage>
        get() = readList("bookmarks")

    val history: List<SavedPage>
        get() = readList("history")

    fun addBookmark(title: String, url: String) {
        val items = bookmarks.toMutableList()
        if (items.none { it.url == url }) items.add(0, SavedPage(title, url))
        writeList("bookmarks", items)
    }

    fun addHistory(title: String, url: String) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return
        val items = history.toMutableList()
        items.removeAll { it.url == url }
        items.add(0, SavedPage(title, url))
        writeList("history", items.take(300))
    }

    private fun readList(key: String): List<SavedPage> {
        return try {
            val array = JSONArray(prefs.getString(key, "[]"))
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                SavedPage(item.optString("title"), item.optString("url"))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeList(key: String, items: List<SavedPage>) {
        val array = JSONArray()
        items.forEach {
            array.put(JSONObject().put("title", it.title).put("url", it.url))
        }
        prefs.edit().putString(key, array.toString()).apply()
    }
}
