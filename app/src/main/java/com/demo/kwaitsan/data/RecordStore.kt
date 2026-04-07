package com.demo.kwaitsan.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SkipRecord(
    val appName: String,
    val ruleName: String,
    val timestamp: Long
) {
    fun formattedTime(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
    }
}

object RecordStore {
    private const val MAX_RECORDS = 500
    private const val PREFS_NAME = "skip_records"
    private const val KEY_COUNT = "record_count"

    private lateinit var prefs: android.content.SharedPreferences
    private val _records = mutableListOf<SkipRecord>()

    val records: List<SkipRecord> get() = _records

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _records.clear()
        val count = prefs.getInt(KEY_COUNT, 0)
        for (i in 0 until count) {
            val name = prefs.getString("record_name_$i", "") ?: continue
            val rule = prefs.getString("record_rule_$i", "") ?: continue
            val time = prefs.getLong("record_time_$i", 0L)
            if (time > 0) {
                _records.add(SkipRecord(name, rule, time))
            }
        }
    }

    fun addRecord(appName: String, ruleName: String) {
        val record = SkipRecord(appName, ruleName, System.currentTimeMillis())
        _records.add(0, record)
        if (_records.size > MAX_RECORDS) {
            _records.removeAt(_records.size - 1)
        }
        saveRecords()
    }

    fun clearRecords() {
        _records.clear()
        saveRecords()
    }

    fun getTodayCount(): Int {
        val todayStart = getStartOfDayMillis()
        return _records.count { it.timestamp >= todayStart }
    }

    private fun getStartOfDayMillis(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun saveRecords() {
        val editor = prefs.edit()
        editor.putInt(KEY_COUNT, _records.size)
        for (i in _records.indices) {
            editor.putString("record_name_$i", _records[i].appName)
            editor.putString("record_rule_$i", _records[i].ruleName)
            editor.putLong("record_time_$i", _records[i].timestamp)
        }
        for (i in _records.size until MAX_RECORDS) {
            editor.remove("record_name_$i")
            editor.remove("record_rule_$i")
            editor.remove("record_time_$i")
        }
        editor.apply()
    }
}
