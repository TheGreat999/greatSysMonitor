package dev.thegreat.greatsys

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.PowerManager

/** Redraws the widget every 5 seconds while the screen is on. */
class MonitorService : Service() {

    private val worker = HandlerThread("monitor")
    private lateinit var handler: Handler

    private val tick = object : Runnable {
        override fun run() {
            MonitorWidget.draw(this@MonitorService)
            handler.postDelayed(this, REFRESH_MS)
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_ON) startTicking() else stopTicking()
        }
    }

    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel(CHANNEL, getString(R.string.channel_name), NotificationManager.IMPORTANCE_MIN)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        worker.start()
        handler = Handler(worker.looper)
        registerReceiver(
            screenReceiver,
            IntentFilter(Intent.ACTION_SCREEN_ON).apply { addAction(Intent.ACTION_SCREEN_OFF) },
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Android requires a notification here; it isn't shown because the app has no notification permission.
        startForeground(
            1,
            Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_monitor)
                .setContentTitle(getString(R.string.app_name))
                .build(),
        )
        if (MonitorWidget.widgetIds(this).isEmpty()) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (getSystemService(PowerManager::class.java).isInteractive) startTicking()
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterReceiver(screenReceiver)
        stopTicking()
        worker.quitSafely()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // Both run on the worker thread, so they can't overlap a tick that is about to reschedule itself.
    private fun startTicking() {
        handler.post {
            handler.removeCallbacks(tick)
            tick.run()
        }
    }

    private fun stopTicking() {
        handler.post { handler.removeCallbacks(tick) }
    }

    private companion object {
        const val CHANNEL = "refresh"
        const val REFRESH_MS = 5_000L
    }
}
