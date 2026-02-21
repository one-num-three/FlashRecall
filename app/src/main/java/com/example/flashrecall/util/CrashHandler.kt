package com.example.flashrecall.util

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CrashHandler(private val context: Context) : Thread.UncaughtExceptionHandler {
    private val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        Log.e("CrashHandler", "CRASH DETECTED: ${throwable.message}", throwable)
        saveCrashLog(throwable)
        defaultHandler?.uncaughtException(thread, throwable)
    }

    private fun saveCrashLog(throwable: Throwable) {
        try {
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            throwable.printStackTrace(pw)
            val stackTrace = sw.toString()

            val timestamp =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val logContent =
                    "\n\n=== Crash Log [$timestamp] ===\n$stackTrace\n============================\n"

            val file = File(context.filesDir, "crash_logs.txt")
            FileOutputStream(file, true).use { it.write(logContent.toByteArray()) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
