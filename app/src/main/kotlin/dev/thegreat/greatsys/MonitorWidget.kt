package dev.thegreat.greatsys

import android.app.ForegroundServiceStartNotAllowedException
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import kotlin.concurrent.thread

/**
 * Default size is 5 x 2 (widget_info.xml): some launchers only offer a widget for a stack when its
 * default size equals the stack's current size. Don't rename this class: placed widgets are tied to its name.
 */
class MonitorWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED ->
                if (widgetIds(context).isNotEmpty()) refresh(context)
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)

    override fun onDisabled(context: Context) {
        context.stopService(Intent(context, MonitorService::class.java))
    }

    private fun refresh(context: Context) {
        try {
            context.startForegroundService(Intent(context, MonitorService::class.java))
        } catch (e: ForegroundServiceStartNotAllowedException) {
            // Expected on periodic updates and on first placement, where StartActivity starts the service.
            // Show one reading now; a tap on the widget can also start the service.
            Log.i(TAG, "Service start not allowed from the background: ${e.message}")
            val pending = goAsync()
            thread {
                try {
                    draw(context)
                } finally {
                    pending.finish()
                }
            }
        }
    }

    companion object {
        fun widgetIds(context: Context): IntArray = AppWidgetManager.getInstance(context)
            .getAppWidgetIds(ComponentName(context, MonitorWidget::class.java))

        /** Reads the stats and redraws every placed widget. Blocks; call off the main thread. */
        fun draw(context: Context) {
            val views = render(context, Stats.read(context))
            AppWidgetManager.getInstance(context).updateAppWidget(widgetIds(context), views)
        }

        private fun render(context: Context, stats: Stats) =
            RemoteViews(context.packageName, R.layout.widget).apply {
                val none = context.getString(R.string.no_value)

                setTextViewText(R.id.ram_free, formatGb(stats.ramFree))
                setTextViewText(R.id.ram_total, context.getString(R.string.of_total, formatGb(stats.ramTotal)))
                setProgressBar(R.id.ram_bar, 100, percent(stats.ramFree, stats.ramTotal), false)

                setTextViewText(R.id.storage_free, formatGb(stats.storageFree))
                setTextViewText(R.id.storage_total, context.getString(R.string.of_total, formatGb(stats.storageTotal)))
                setProgressBar(R.id.storage_bar, 100, percent(stats.storageFree, stats.storageTotal), false)

                val watts = stats.watts?.let(::formatWatts)
                setTextViewText(R.id.watts, watts ?: none)
                setTextViewText(
                    R.id.battery_state,
                    when {
                        watts == null -> ""
                        watts.startsWith("+") -> context.getString(R.string.charging)
                        watts.startsWith("−") -> context.getString(R.string.draining)
                        else -> context.getString(R.string.idle)
                    },
                )

                setTextViewText(R.id.load_1m, stats.load?.get(0)?.let(::formatLoad) ?: none)
                setTextViewText(R.id.load_5m, stats.load?.get(1)?.let(::formatLoad) ?: none)
                setTextViewText(R.id.load_15m, stats.load?.get(2)?.let(::formatLoad) ?: none)
                setTextViewText(R.id.uptime, context.getString(R.string.uptime, formatUptime(stats.uptimeMs)))

                setOnClickPendingIntent(
                    android.R.id.background,
                    PendingIntent.getForegroundService(
                        context, 0, Intent(context, MonitorService::class.java), PendingIntent.FLAG_IMMUTABLE,
                    ),
                )
            }
    }
}
