package com.apporganiser.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Remembers your list (package + name) so it can be shown instantly on launch. */
class MyAppsStore(context: Context) {

    private val prefs = context.getSharedPreferences("my_apps", Context.MODE_PRIVATE)

    fun load(): List<AppEntry> {
        try {
            prefs.getString(KEY_APPS, null)?.let { raw ->
                val array = JSONArray(raw)
                return (0 until array.length()).map {
                    val o = array.getJSONObject(it)
                    AppEntry(o.getString("p"), o.getString("l"))
                }
            }
            // Older version stored package names only; names get filled in on refresh.
            prefs.getString(KEY_OLD, null)?.let { raw ->
                val array = JSONArray(raw)
                return (0 until array.length()).map {
                    val p = array.getString(it)
                    AppEntry(p, p.substringAfterLast('.'))
                }
            }
        } catch (e: Exception) {
        }
        return emptyList()
    }

    fun save(apps: List<AppEntry>) {
        val array = JSONArray()
        apps.forEach { array.put(JSONObject().put("p", it.packageName).put("l", it.label)) }
        prefs.edit().putString(KEY_APPS, array.toString()).apply()
    }

    private companion object {
        const val KEY_APPS = "apps"
        const val KEY_OLD = "packages"
    }
}
