package com.moonsaver.app.live

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.moonsaver.app.MainActivity
import com.moonsaver.app.R
import com.moonsaver.app.data.BatteryInfo
import com.moonsaver.app.data.BatteryReader
import com.moonsaver.app.data.BatterySnapshot
import com.moonsaver.app.data.BatteryWorker
import com.moonsaver.app.data.LiveItem
import com.moonsaver.app.data.Monitor
import com.moonsaver.app.data.Prefs
import com.moonsaver.app.i18n.I18n
import com.moonsaver.app.i18n.S
import java.util.concurrent.Executors
import kotlin.math.abs

/* ------------------------------------------------------------------ */
/*  Rendu commun : textes, jauge, icône de la barre d'état             */
/* ------------------------------------------------------------------ */

object LiveDisplay {
    const val CHANNEL_LIVE = "live"
    const val NOTIF_ID = 42

    fun createChannel(context: Context) {
        val s = I18n.strings(context)
        val ch = NotificationChannel(CHANNEL_LIVE, s.liveChannel, NotificationManager.IMPORTANCE_LOW).apply {
            description = s.liveChannelDesc
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    /** (titre, détail) selon les éléments choisis par l'utilisateur. */
    fun lines(context: Context, b: BatterySnapshot, prefs: Prefs, s: S): Pair<String, String> {
        val items = prefs.liveItems
        fun on(k: LiveItem) = k.name in items
        val title = buildString {
            append("${b.level} %")
            if (on(LiveItem.STATUS)) append(" · ").append(BatteryInfo.statusLabel(b, s))
        }
        val design = BatteryInfo.designCapacity(context, prefs)
        val parts = buildList {
            if (on(LiveItem.TIME)) {
                BatteryInfo.timeEstimateMinutes(b, prefs, design)?.let {
                    add(if (b.isCharging) s.fullIn(s.duration(it)) else s.timeLeft(s.duration(it)))
                }
            }
            if (on(LiveItem.TEMP)) add("${s.n1(b.temperatureC)} °C")
            if (on(LiveItem.CURRENT) && b.currentMa != 0) add("${if (b.currentMa > 0) "+" else "−"}${abs(b.currentMa)} mA")
            if (on(LiveItem.POWER) && b.currentMa != 0) add("${s.n1(b.powerW)} W")
            if (on(LiveItem.RATE)) BatteryInfo.ratePerHour(b, prefs, design)?.let {
                add("${if (it > 0) "+" else ""}${s.n1(it)} %/h")
            }
            if (on(LiveItem.VOLTAGE) && b.voltageMv > 0) add("${s.n2(b.voltageMv / 1000f)} V")
        }
        return title to parts.joinToString(" · ")
    }

    private fun levelColor(level: Int): Int = when {
        level <= 15 -> 0xFFFF6B7A.toInt()
        level <= 40 -> 0xFFFFC65C.toInt()
        else -> 0xFF4FE3B0.toInt()
    }

    /** Petite jauge circulaire dessinée en bitmap pour le widget. */
    fun gauge(level: Int, charging: Boolean, size: Int = 144): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val stroke = size * 0.10f
        val rect = RectF(stroke, stroke, size - stroke, size - stroke)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
        }
        p.color = 0x22FFFFFF
        c.drawArc(rect, 135f, 270f, false, p)
        p.color = levelColor(level)
        c.drawArc(rect, 135f, 270f * level.coerceIn(1, 100) / 100f, false, p)
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE7EBFA.toInt()
            textSize = size * 0.30f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        c.drawText("$level", size / 2f, size / 2f - (t.descent() + t.ascent()) / 2f, t)
        if (charging) {
            t.color = levelColor(level)
            t.textSize = size * 0.20f
            c.drawText("⚡", size / 2f, size * 0.94f, t)
        }
        return bmp
    }

    /** Icône de barre d'état affichant le pourcentage (masque blanc). */
    private fun statusIcon(level: Int): Icon {
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
            textSize = if (level >= 100) size * 0.50f else size * 0.72f
        }
        c.drawText("$level", size / 2f, size / 2f - (t.descent() + t.ascent()) / 2f, t)
        return Icon.createWithBitmap(bmp)
    }

    private fun openApp(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context, 10,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    fun notification(context: Context, b: BatterySnapshot, prefs: Prefs): Notification {
        val s = I18n.strings(context)
        val (title, detail) = lines(context, b, prefs, s)
        val builder = Notification.Builder(context, CHANNEL_LIVE)
            .setContentTitle(title)
            .setContentIntent(openApp(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(Notification.CATEGORY_STATUS)
            .setColor(0xFF9DB8FF.toInt())
        if (detail.isNotEmpty()) builder.setContentText(detail)
        if (prefs.liveStatusIcon) builder.setSmallIcon(statusIcon(b.level))
        else builder.setSmallIcon(R.drawable.ic_stat_moon)
        return builder.build()
    }

    /** Met à jour la notification (si le Mode actif tourne) et les widgets. */
    fun push(context: Context, b: BatterySnapshot, prefs: Prefs) {
        if (prefs.liveMode) {
            try {
                context.getSystemService(NotificationManager::class.java)
                    .notify(NOTIF_ID, notification(context, b, prefs))
            } catch (e: SecurityException) { }
        }
        BatteryWidget.updateAll(context, b)
    }
}

/* ------------------------------------------------------------------ */
/*  Service du Mode actif                                              */
/* ------------------------------------------------------------------ */

/**
 * Service au premier plan très léger :
 * - aucun calcul en boucle : il ne réagit qu'aux événements batterie envoyés par Android ;
 * - écran éteint : il ne fait plus rien (mise à jour dès que l'écran se rallume) ;
 * - en mode « équilibré » ou « temps réel », il relit le courant toutes les 30 s ou 5 s, écran allumé seulement.
 */
class LiveService : Service() {
    private lateinit var prefs: Prefs
    private val handler = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private var screenOn = true
    private var lastKey = ""
    private var lastPush = 0L
    private var lastLevel = -1

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            when (i.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    screenOn = false
                    handler.removeCallbacks(tick)
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    screenOn = true
                    refresh(force = true)
                    scheduleTick()
                }
                Intent.ACTION_POWER_CONNECTED, Intent.ACTION_POWER_DISCONNECTED -> {
                    runMonitor()
                    refresh(force = true)
                }
                else -> if (screenOn) refresh(force = false) else checkLevelOnly(i)
            }
        }
    }

    private val tick = object : Runnable {
        override fun run() {
            refresh(force = false, fromTimer = true)
            scheduleTick()
        }
    }

    private fun minInterval(): Long = when (prefs.liveRefresh) {
        2 -> 4_000L
        1 -> 25_000L
        else -> 60_000L
    }

    private fun scheduleTick() {
        handler.removeCallbacks(tick)
        val ms = when (prefs.liveRefresh) {
            2 -> 5_000L
            1 -> 30_000L
            else -> 0L
        }
        if (ms > 0 && screenOn) handler.postDelayed(tick, ms)
    }

    /** Écran éteint : seul un changement de pourcentage déclenche les alertes (pas d'affichage). */
    private fun checkLevelOnly(i: Intent) {
        val l = i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
        if (l >= 0 && l != lastLevel) {
            lastLevel = l
            runMonitor()
        }
    }

    private fun runMonitor() {
        worker.execute {
            try { Monitor.run(applicationContext, record = false) } catch (e: Exception) { }
        }
    }

    private fun refresh(force: Boolean, fromTimer: Boolean = false) {
        val b = BatteryReader.read(this, prefs, screenOn)
        val now = SystemClock.elapsedRealtime()
        val key = "${b.level}|${b.plugged}|${b.status}"
        val changed = key != lastKey
        if (!force && !changed && !fromTimer && now - lastPush < minInterval()) return
        if (b.level != lastLevel) {
            if (lastLevel >= 0) runMonitor()      // alertes immédiates à chaque pourcentage
            lastLevel = b.level
        }
        lastKey = key
        lastPush = now
        LiveDisplay.push(this, b, prefs)
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        LiveDisplay.createChannel(this)
        val b = BatteryReader.read(this, prefs, true)
        lastLevel = b.level
        ServiceCompat.startForeground(
            this, LiveDisplay.NOTIF_ID, LiveDisplay.notification(this, b, prefs),
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0,
        )
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        screenOn = getSystemService(PowerManager::class.java).isInteractive
        refresh(force = true)
        scheduleTick()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_RELOAD -> {
                refresh(force = true)
                scheduleTick()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        try { unregisterReceiver(receiver) } catch (e: Exception) { }
        worker.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.moonsaver.app.STOP_LIVE"
        const val ACTION_RELOAD = "com.moonsaver.app.RELOAD_LIVE"

        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, LiveService::class.java))
            } catch (e: Exception) { }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, LiveService::class.java))
            BatteryWidget.updateAll(context, BatteryReader.read(context, Prefs(context)))
        }

        /** Applique immédiatement un changement de réglage au service en cours. */
        fun reload(context: Context) {
            val p = Prefs(context)
            if (p.liveMode) {
                try {
                    context.startService(Intent(context, LiveService::class.java).setAction(ACTION_RELOAD))
                } catch (e: Exception) { }
            } else {
                BatteryWidget.updateAll(context, BatteryReader.read(context, p))
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Widget d'écran d'accueil                                           */
/* ------------------------------------------------------------------ */

class BatteryWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        render(context, manager, ids, BatteryReader.read(context, Prefs(context)))
    }

    companion object {
        /** Met à jour tous les widgets MoonSaver (grand et mini). */
        fun updateAll(context: Context, b: BatterySnapshot) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, BatteryWidget::class.java))
            if (ids.isNotEmpty()) render(context, manager, ids, b)
            val small = manager.getAppWidgetIds(ComponentName(context, BatteryWidgetSmall::class.java))
            if (small.isNotEmpty()) BatteryWidgetSmall.render(context, manager, small, b)
        }

        private fun render(context: Context, manager: AppWidgetManager, ids: IntArray, b: BatterySnapshot) {
            val prefs = Prefs(context)
            val s = I18n.strings(context)
            val (title, detail) = LiveDisplay.lines(context, b, prefs, s)
            val rv = RemoteViews(context.packageName, R.layout.widget_battery)
            rv.setImageViewBitmap(R.id.w_gauge, LiveDisplay.gauge(b.level, b.isCharging))
            rv.setTextViewText(R.id.w_title, title)
            rv.setTextViewText(R.id.w_detail, detail)
            rv.setViewVisibility(R.id.w_detail, if (detail.isEmpty()) View.GONE else View.VISIBLE)
            val pi = PendingIntent.getActivity(
                context, 11,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            rv.setOnClickPendingIntent(R.id.w_root, pi)
            manager.updateAppWidget(ids, rv)
        }

        /** Propose d'ajouter le widget à l'écran d'accueil (si le lanceur le permet). */
        fun requestPin(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context) ?: return false
            if (!manager.isRequestPinAppWidgetSupported) return false
            return manager.requestPinAppWidget(ComponentName(context, BatteryWidget::class.java), null, null)
        }
    }
}

/** Widget mini 1×1 : seulement la jauge (le plus économe à dessiner). */
class BatteryWidgetSmall : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        render(context, manager, ids, BatteryReader.read(context, Prefs(context)))
    }

    companion object {
        fun render(context: Context, manager: AppWidgetManager, ids: IntArray, b: BatterySnapshot) {
            val rv = RemoteViews(context.packageName, R.layout.widget_small)
            rv.setImageViewBitmap(R.id.ws_gauge, LiveDisplay.gauge(b.level, b.isCharging))
            val pi = PendingIntent.getActivity(
                context, 12,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            rv.setOnClickPendingIntent(R.id.ws_root, pi)
            manager.updateAppWidget(ids, rv)
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Redémarrage après allumage ou mise à jour de l'appli               */
/* ------------------------------------------------------------------ */

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                BatteryWorker.schedule(context)
                if (Prefs(context).liveMode) LiveService.start(context)
            }
        }
    }
}
