package dev.thegreat.greatsys

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.StatFs
import android.os.SystemClock
import android.util.Log
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

/** One reading of everything the widget shows. Null means the phone didn't give a value. */
class Stats(
    val ramFree: Long,
    val ramTotal: Long,
    val storageFree: Long,
    val storageTotal: Long,
    val watts: Double?,
    val load: List<String>?,
    val uptimeMs: Long,
) {
    companion object {
        fun read(context: Context): Stats {
            val memory = ActivityManager.MemoryInfo()
            context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
            val storage = StatFs(context.filesDir.path)
            return Stats(
                ramFree = memory.availMem,
                ramTotal = memory.totalMem,
                storageFree = storage.availableBytes,
                storageTotal = storage.totalBytes,
                watts = readWatts(context),
                load = readLoad(),
                uptimeMs = SystemClock.elapsedRealtime(),
            )
        }

        /** Power into (+) or out of (-) the battery. */
        private fun readWatts(context: Context): Double? {
            val microAmps = context.getSystemService(BatteryManager::class.java)
                .getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            val milliVolts = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                ?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
            if (microAmps == Long.MIN_VALUE || milliVolts <= 0) return null
            return toWatts(microAmps, milliVolts)
        }

        /** Apps can't read /proc/loadavg, but the uptime tool gets the same numbers from sysinfo(). */
        private fun readLoad(): List<String>? {
            val process = try {
                ProcessBuilder("/system/bin/uptime").redirectErrorStream(true).start()
            } catch (e: IOException) {
                Log.w(TAG, "Can't run uptime", e)
                return null
            }
            try {
                if (!process.waitFor(2, TimeUnit.SECONDS)) {
                    Log.w(TAG, "uptime timed out")
                    return null
                }
                val output = process.inputStream.bufferedReader().readText()
                return parseLoad(output).also { if (it == null) Log.w(TAG, "Unexpected uptime output: $output") }
            } finally {
                process.destroy()
            }
        }
    }
}

const val TAG = "SysMonitor"

private val LOAD = Regex("""load average: *([\d.]+), *([\d.]+), *([\d.]+)""")

fun parseLoad(uptimeOutput: String): List<String>? = LOAD.find(uptimeOutput)?.destructured?.toList()

/** Drops the second decimal from 10 up so the value fits its column. */
fun formatLoad(load: String): String = if (load.indexOf('.') >= 2) load.substringBefore('.') + load.substring(load.indexOf('.')).take(2) else load

fun toWatts(microAmps: Long, milliVolts: Int): Double = microAmps / 1e6 * (milliVolts / 1e3)

fun formatWatts(watts: Double): String {
    val size = String.format(Locale.US, "%.1f", Math.abs(watts))
    val sign = if (size == "0.0") "" else if (watts > 0) "+" else "−"
    return "$sign$size W"
}

fun formatGb(bytes: Long): String {
    val gb = bytes / (1024.0 * 1024 * 1024)
    return String.format(Locale.US, if (gb < 10) "%.1f" else "%.0f", gb)
}

fun formatUptime(ms: Long): String {
    val minutes = ms / 60_000
    val days = minutes / 1440
    val hours = minutes / 60 % 24
    return if (days > 0) "${days}d ${hours}h" else "${hours}h ${minutes % 60}m"
}

fun percent(part: Long, total: Long): Int = if (total <= 0) 0 else (part * 100 / total).toInt()
