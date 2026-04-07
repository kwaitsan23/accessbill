package com.demo.kwaitsan.util

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Logger {
    private const val LOG_DIR = "logs"
    private const val LOG_FILE = "accessbill.log"
    private const val MAX_LOG_LINES = 5000

    private var logFile: File? = null

    fun init(context: Context) {
        val dir = File(context.filesDir, LOG_DIR)
        if (!dir.exists()) dir.mkdirs()
        logFile = File(dir, LOG_FILE)
    }

    fun log(level: String, tag: String, message: String) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault()).format(Date())
        val line = "[$timestamp] [$level] [$tag] $message\n"

        android.util.Log.println(android.util.Log.DEBUG, "AccessBill", line.trim())

        val file = logFile ?: return
        try {
            val lines = file.readLines().toMutableList()
            lines.add(line)
            if (lines.size > MAX_LOG_LINES) {
                val toRemove = lines.size - MAX_LOG_LINES
                repeat(toRemove) { lines.removeAt(0) }
            }
            file.writeText(lines.joinToString(""))
        } catch (_: Exception) {
        }
    }

    fun info(tag: String, message: String) = log("INFO", tag, message)
    fun warn(tag: String, message: String) = log("WARN", tag, message)
    fun error(tag: String, message: String) = log("ERROR", tag, message)

    fun getLogFile(): File? = logFile

    fun getLogContent(): String {
        val file = logFile ?: return "日誌尚未初始化"
        return try {
            if (file.exists() && file.length() > 0) file.readText() else "暫無日誌記錄"
        } catch (_: Exception) {
            "無法讀取日誌文件"
        }
    }

    fun clearLogs() {
        val file = logFile ?: return
        try {
            file.writeText("")
        } catch (_: Exception) {
        }
    }
}
