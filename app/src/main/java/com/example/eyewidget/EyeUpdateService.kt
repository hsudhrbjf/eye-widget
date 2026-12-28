package com.example.eyewidget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class EyeUpdateService : Service() {

    private val handler = Handler(Looper.getMainLooper())

    private var blinkValue = 0f
    private var lookX = 0f
    private var lookY = 0f
    private var lastRenderedBlink = -1f
    private var lastRenderedX = 99f
    private var lastRenderedY = 99f
    private var lastTapSeenX = -1
    private var lastTapSeenY = -1

    private var blinkStart = 0L
    private var blinking = false

    private val blinkFrame = object : Runnable {
        override fun run() {
            val elapsed = System.currentTimeMillis() - blinkStart
            val duration = 320L
            if (elapsed >= duration) {
                blinking = false
                blinkValue = 0f
                renderAll()
                return
            }
            val t = elapsed.toFloat() / duration
            blinkValue = sin(t * PI).toFloat().coerceIn(0f, 1f)
            renderAll()
            handler.postDelayed(this, 30)
        }
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (EyeState.lastTapX != lastTapSeenX || EyeState.lastTapY != lastTapSeenY) {
                lastTapSeenX = EyeState.lastTapX
                lastTapSeenY = EyeState.lastTapY
                val (dx, dy) = EyeRender.directionFromScreenCenter(lastTapSeenX, lastTapSeenY)
                lookX = dx
                lookY = dy
                renderAll()
            }
            handler.postDelayed(this, 100)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(1, buildNotification())
        scheduleNextBlink()
        handler.post(tickRunnable)
        renderAll()
    }

    private fun scheduleNextBlink() {
        val delay = 5000L + Random.nextLong(0L, 2000L)
        handler.postDelayed({
            startBlink()
            scheduleNextBlink()
        }, delay)
    }

    private fun startBlink() {
        if (blinking) return
        blinking = true
        blinkStart = System.currentTimeMillis()
        handler.post(blinkFrame)
    }

    private fun renderAll() {
        if (lastRenderedBlink == blinkValue &&
            lastRenderedX == lookX &&
            lastRenderedY == lookY) return

        lastRenderedBlink = blinkValue
        lastRenderedX = lookX
        lastRenderedY = lookY

        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(
            ComponentName(this, EyeWidgetProvider::class.java)
        )
        for (id in ids) {
            renderWidget(manager, id)
        }
    }

    private fun renderWidget(manager: AppWidgetManager, id: Int) {
        val opts = manager.getAppWidgetOptions(id)
        val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 70)
        val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 70)

        val density = resources.displayMetrics.density
        val sizePx = (minOf(wDp, hDp) * density).toInt().coerceIn(64, 400)

        val bmp = EyeRender.render(sizePx, lookX, lookY, blinkValue)
        val rv = RemoteViews(packageName, R.layout.widget_eye)
        rv.setImageViewBitmap(R.id.eyeImage, bmp)
        manager.updateAppWidget(id, rv)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_UPDATE) renderAll()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID, "Глаз-виджет",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Глаз-виджет активен")
            .setContentText("Глаз моргает и следит за тапами")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "eye_widget_channel"
        private const val ACTION_UPDATE = "com.example.eyewidget.UPDATE"

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context, Intent(context, EyeUpdateService::class.java)
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, EyeUpdateService::class.java))
        }

        fun notifyUpdate(context: Context) {
            context.startService(
                Intent(context, EyeUpdateService::class.java).apply { action = ACTION_UPDATE }
            )
        }
    }
}
