package com.complexity.panoramajournal.data

import android.content.Context
import org.json.JSONArray

/** Un lieu du journal : un panorama 360° (assets/panoramas/<id>.jpg) et une note. */
data class Entry(val id: String, val title: String, val date: String, val note: String)

object Journal {
    fun parse(json: String): List<Entry> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            Entry(
                id = o.getString("id"),
                title = o.getString("title"),
                date = o.optString("date"),
                note = o.optString("note"),
            )
        }.sortedByDescending { it.date }
    }

    fun load(context: Context): List<Entry> =
        parse(context.assets.open("journal.json").bufferedReader().use { it.readText() })
}
