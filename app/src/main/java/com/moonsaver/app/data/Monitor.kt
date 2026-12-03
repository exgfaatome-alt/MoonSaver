package com.moonsaver.app.data

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.moonsaver.app.MainActivity
import com.moonsaver.app.R
import com.moonsaver.app.i18n.I18n
import com.moonsaver.app.live.BatteryWidget
import java.io.File
import java.util.Calendar
import java.util.concurrent.TimeUnit

/* ------------------------------------------------------------------ */
/*  Historique : petit fichier CSV dans le stockage privé de l'appli  */
/* ------------------------------------------------------------------ */

data class Sample(
    val t: Long,
    val level: Int,
    val tempC: Float,
    val currentMa: Int,
    val plugged: Boolean,
    val voltageMv: Int,
    val counterMah: Int,
)

/** Une période continue sur chargeur (charge) ou sur batterie (décharge). */
data class Session(
    val charging: Boolean,
    val start: Long,
    val end: Long,
    val startLevel: Int,
    val endLevel: Int,
    val startMah: Int,
    val endMah: Int,
    val maxTemp: Float,
) {
    val durationMin: Int get() = ((end - start) / 60_000L).toInt()
    val deltaLevel: Int get() = endLevel - startLevel
    val deltaMah: Int? get() = if (startMah > 0 && endMah > 0) endMah - startMah else null
    val ratePerHour: Float? get() = if (end - start >= 10 * 60_000L) deltaLevel / ((end - start) / 3_600_000f) else null
}

object BatteryHistory {
    private const val FILE = "history.csv"
    private const val MAX_LINES = 3200
    private const val KEEP_LINES = 2900

    @Synchronized
    fun append(context: Context, s: BatterySnapshot) {
        val f = File(context.filesDir, FILE)
        f.appendText(
            "${s.timestamp},${s.level},${s.temperatureC},${s.currentMa}," +
                "${if (s.isPlugged) 1 else 0},${s.voltageMv},${s.chargeCounterMah}\n"
        )
        if (f.length() > MAX_LINES * 40L) {
            val lines = f.readLines()
            if (lines.size > MAX_LINES) {
                f.writeText(lines.takeLast(KEEP_LINES).joinToString("\n", postfix = "\n"))
            }
        }
    }

    @Synchronized
    fun load(context: Context, since: Long): List<Sample> {
        val f = File(context.filesDir, FILE)
        if (!f.exists()) return emptyList()
        return f.readLines().mapNotNull { line ->
            val p = line.split(',')
            if (p.size < 6) return@mapNotNull null
            try {
                Sample(
                    t = p[0].toLong(),
                    level = p[1].toInt(),
                    tempC = p[2].toFloat(),
                    currentMa = p[3].toInt(),
                    plugged = p[4] == "1",
                    voltageMv = p[5].toInt(),
                    counterMah = if (p.size >= 7) p[6].toInt() else -1,
                )
            } catch (e: NumberFormatException) {
                null
            }
        }.filter { it.t >= since }
    }

    /** Découpe l'historique en sessions de charge et de décharge (de la plus ancienne à la plus récente). */
    fun sessions(samples: List<Sample>): List<Session> {
        if (samples.isEmpty()) return emptyList()
        val out = mutableListOf<Session>()
        var first = samples[0]
        var last = samples[0]
        var maxT = first.tempC
        fun close(endSample: Sample) {
            out.add(
                Session(
                    first.plugged, first.t, endSample.t, first.level, endSample.level,
                    first.counterMah, endSample.counterMah, maxT
                )
            )
        }
        for (k in 1 until samples.size) {
            val s = samples[k]
            if (s.plugged != first.plugged) {
                // la session se termine au premier relevé de la suivante
                close(s)
                first = s
                maxT = s.tempC
            } else {
                if (s.tempC > maxT) maxT = s.tempC
            }
            last = s
        }
        close(last)
        return out
    }
}

/* ------------------------------------------------------------------ */
/*  Surveillance : relevé, santé, alertes, mode veille                 */
/* ------------------------------------------------------------------ */

object Monitor {

    fun run(
        context: Context,
        fromWatcher: Boolean = false,
        record: Boolean = true,
        screenOn: Boolean = false,
    ) {
        val p = Prefs(context)
        val s = BatteryReader.read(context, p, screenOn)
        val str = I18n.strings(context)
        if (record) BatteryHistory.append(context, s)

        // Décharge cumulée -> nombre de cycles estimés
        val last = p.lastLevel
        if (last >= 0 && !s.isPlugged && s.level < last) {
            p.cumulativeDischarge = p.cumulativeDischarge + (last - s.level)
        }
        p.lastLevel = s.level

        // Capacité réelle estimée (moyenne glissante)
        if (s.chargeCounterMah > 0 && s.level in 15..98) {
            val est = s.chargeCounterMah * 100f / s.level
            val design = BatteryInfo.designCapacity(context, p)
            val plausible = design <= 0 || est in (design * 0.3f)..(design * 1.5f)
            if (plausible) {
                val old = p.estimatedCapacityMah
                p.estimatedCapacityMah = if (old <= 0f) est else old * 0.9f + est * 0.1f
            }
        }

        // Alerte de fin de charge
        if (s.isPlugged) {
            if (p.chargeAlertEnabled && s.level >= p.chargeThreshold && !p.chargeAlertSent) {
                Notifier.notify(context, 1, str.notifChargeTitle(s.level), str.notifChargeText)
                p.chargeAlertSent = true
            }
        } else {
            p.chargeAlertSent = false
        }

        // Alerte de température
        if (p.tempAlertEnabled) {
            if (s.temperatureC >= p.tempThreshold && !p.tempAlertSent) {
                Notifier.notify(context, 2, str.notifHotTitle(str.n1(s.temperatureC)), str.notifHotText)
                p.tempAlertSent = true
            } else if (s.temperatureC < p.tempThreshold - 4) {
                p.tempAlertSent = false
            }
        }

        // Batterie faible
        if (!s.isPlugged && p.lowAlertEnabled && s.level <= p.lowThreshold && !p.lowAlertSent) {
            Notifier.notify(context, 3, str.notifLowTitle(s.level), str.notifLowText)
            p.lowAlertSent = true
        }
        if (s.isPlugged || s.level > p.lowThreshold + 5) p.lowAlertSent = false

        // Branchement / débranchement
        val design = BatteryInfo.designCapacity(context, p)
        val eta = BatteryInfo.timeEstimateMinutes(s, p, design)
        val plugNow = if (s.isPlugged) 1 else 0
        if (p.plugAlertEnabled && p.lastPlugged >= 0 && plugNow != p.lastPlugged) {
            if (s.isPlugged) {
                Notifier.notify(
                    context, 4, str.notifPluggedTitle(s.level, BatteryInfo.sourceLabel(s.plugged, str)),
                    eta?.let { str.fullIn(str.duration(it)) } ?: str.notifChargeStarted,
                )
            } else {
                Notifier.notify(
                    context, 4, str.notifUnpluggedTitle(s.level),
                    eta?.let { str.timeLeft(str.duration(it)) } ?: str.statusOnBattery,
                )
            }
        }
        p.lastPlugged = plugNow

        // Paliers de 10 %
        val step = s.level / 10
        if (p.stepAlertEnabled && p.lastStep >= 0 && step != p.lastStep) {
            val txt = when {
                eta == null -> BatteryInfo.statusLabel(s, str)
                s.isCharging -> str.fullIn(str.duration(eta))
                else -> str.timeLeft(str.duration(eta))
            }
            Notifier.notify(context, 5, str.notifStepTitle(s.level), "$txt · ${str.n1(s.temperatureC)} °C")
        }
        p.lastStep = step

        // Mode veille
        Standby.apply(context, p)

        // Widget d'écran d'accueil (mis à jour à chaque relevé, même sans Mode actif)
        try { BatteryWidget.updateAll(context, s) } catch (e: Exception) { }

        // Pendant la charge (le téléphone n'est jamais en veille profonde),
        // on vérifie plus souvent pour déclencher l'alerte au bon pourcentage.
        if (s.isPlugged && p.chargeAlertEnabled && s.level < p.chargeThreshold) {
            val gap = p.chargeThreshold - s.level
            val delayMin = when {
                gap <= 3 -> 1L
                gap <= 10 -> 3L
                else -> 8L
            }
            val req = OneTimeWorkRequestBuilder<ChargeWatchWorker>()
                .setInitialDelay(delayMin, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "moonsaver_charge_watch",
                if (fromWatcher) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.KEEP,
                req
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Mode veille                                                        */
/* ------------------------------------------------------------------ */

object Standby {

    fun isActiveNow(p: Prefs): Boolean {
        if (!p.standbyEnabled) return false
        if (!p.standbyScheduled) return true
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val start = p.standbyStart
        val end = p.standbyEnd
        return when {
            start == end -> true
            start < end -> h in start until end
            else -> h >= start || h < end
        }
    }

    fun dndGranted(context: Context): Boolean =
        context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted

    /** Appliqué à chaque relevé et à chaque changement de réglage. */
    fun apply(context: Context, p: Prefs = Prefs(context)) {
        val active = isActiveNow(p)

        // 1) Fermer les applis en arrière-plan si l'écran est éteint
        if (active && p.standbyClean) {
            val pm = context.getSystemService(PowerManager::class.java)
            if (!pm.isInteractive) {
                try { Cleaner.killBackground(context) } catch (e: Exception) { }
            }
        }

        // 2) Ne pas déranger (alarmes uniquement)
        val nm = context.getSystemService(NotificationManager::class.java)
        if (!nm.isNotificationPolicyAccessGranted) return
        try {
            if (active && p.standbyDnd) {
                if (!p.standbyDndApplied) {
                    p.standbyDndPrevious = nm.currentInterruptionFilter
                    nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS)
                    p.standbyDndApplied = true
                }
            } else if (p.standbyDndApplied) {
                val prev = p.standbyDndPrevious
                nm.setInterruptionFilter(
                    if (prev == NotificationManager.INTERRUPTION_FILTER_UNKNOWN) NotificationManager.INTERRUPTION_FILTER_ALL
                    else prev
                )
                p.standbyDndApplied = false
            }
        } catch (e: SecurityException) { }
    }
}

/* ------------------------------------------------------------------ */
/*  Tâches en arrière-plan                                             */
/* ------------------------------------------------------------------ */

/** Relevé périodique : regroupé par Android avec les autres tâches, quasi gratuit. */
class BatteryWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        Monitor.run(applicationContext)
        return Result.success()
    }

    companion object {
        fun schedule(context: Context, replace: Boolean = false) {
            val minutes = Prefs(context).sampleInterval.toLong().coerceIn(15L, 120L)
            val req = PeriodicWorkRequestBuilder<BatteryWorker>(minutes, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "moonsaver_sampler",
                if (replace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        }
    }
}

/** Vérification rapprochée, uniquement quand le chargeur est branché. */
class ChargeWatchWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        Monitor.run(applicationContext, fromWatcher = true, record = false)
        return Result.success()
    }
}

/* ------------------------------------------------------------------ */
/*  Notifications                                                      */
/* ------------------------------------------------------------------ */

object Notifier {
    const val CHANNEL_ALERTS = "alerts"

    fun createChannels(context: Context) {
        val s = I18n.strings(context)
        val ch = NotificationChannel(CHANNEL_ALERTS, s.notifChannel, NotificationManager.IMPORTANCE_HIGH)
            .apply { description = s.notifChannelDesc }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    /** Notification de test (pour vérifier l'arrivée sur la montre). Renvoie false si les notifications sont bloquées. */
    fun sendTest(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        val s = I18n.strings(context)
        val b = BatteryReader.read(context, Prefs(context))
        notify(context, 9, s.watchTestTitle, s.watchTestText(b.level, BatteryInfo.statusLabel(b, s)))
        return true
    }

    @SuppressLint("MissingPermission")
    fun notify(context: Context, id: Int, title: String, text: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_moon)
            .setColor(0xFF9DB8FF.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setShowWhen(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, n)
    }
}
