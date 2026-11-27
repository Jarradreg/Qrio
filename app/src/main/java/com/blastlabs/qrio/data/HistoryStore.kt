package com.blastlabs.qrio.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

data class ScanRecord(
    val id: Long,
    val value: String,
    val format: String,
    val timestamp: Long,
)

class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("qrio_history", Context.MODE_PRIVATE)

    var records by mutableStateOf(load())
        private set

    fun add(value: String, format: String) {
        if (value.isBlank()) return
        val existing = records.firstOrNull { it.value == value }
        val next = buildList {
            if (existing != null) add(existing.copy(timestamp = System.currentTimeMillis(), format = format))
            else add(ScanRecord(System.currentTimeMillis(), value, format, System.currentTimeMillis()))
            addAll(records.filter { it.value != value })
        }.take(250)
        records = next
        save()
    }

    fun remove(id: Long) {
        records = records.filterNot { it.id == id }
        save()
    }

    fun clear() {
        records = emptyList()
        save()
    }

    /** Removes scans older than the chosen retention window. 0 keeps everything. */
    fun prune(days: Int) {
        if (days <= 0) return
        val cutoff = System.currentTimeMillis() - days.toLong() * 24L * 60L * 60L * 1_000L
        val kept = records.filter { it.timestamp >= cutoff }
        if (kept.size != records.size) {
            records = kept
            save()
        }
    }

    private fun load(): List<ScanRecord> = try {
        val array = JSONArray(prefs.getString("items", "[]") ?: "[]")
        (0 until array.length()).mapNotNull { i ->
            val o = array.getJSONObject(i)
            ScanRecord(
                id = o.getLong("id"),
                value = o.getString("value"),
                format = o.getString("format"),
                timestamp = o.getLong("ts"),
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun save() {
        val array = JSONArray()
        records.forEach { r ->
            array.put(JSONObject().apply {
                put("id", r.id)
                put("value", r.value)
                put("format", r.format)
                put("ts", r.timestamp)
            })
        }
        prefs.edit().putString("items", array.toString()).apply()
    }
}
