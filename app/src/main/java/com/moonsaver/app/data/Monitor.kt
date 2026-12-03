package com.moonsaver.app.data

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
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
import java.io.File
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
)

object BatteryHistory {
    private const val FILE = "history.csv"
    private const val MAX_LINES = 3200   // ~33 jours à 15 min
    private const val KEEP_LINES = 2900

    @Synchronized
    fun append(context: Context, s: BatterySnapshot) {
        val f = File(context.filesDir, FILE)
        f.appendText(
            "${s.timestamp},${s.level},${s.temperatureC},${s.currentMa}," +
                "${if (s.isPlugged) 1 else 0},${s.voltageMv}\n"
        )
        if (f.length() > MAX_LINES * 36L) {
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
                Sample(p[0].toLong(), p[1].toInt(), p[2].toFloat(), p[3].toInt(), p[4] == "1", p[5].toInt())
            } catch (e: NumberFormatException) {
                null
            }
        }.filter { it.t >= since }
    }
}

/* ------------------------------------------------------------------ */
/*  Surveillance : relevé, santé, alertes                              */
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
                Notifier.notify(
                    context, 1, "Batterie à ${s.level} %",
                    "Débranchez le chargeur pour préserver la santé de votre batterie."
                )
                p.chargeAlertSent = true
            }
        } else {
            p.chargeAlertSent = false
        }

        // Alerte de température
        if (p.tempAlertEnabled) {
            if (s.temperatureC >= p.tempThreshold && !p.tempAlertSent) {
                Notifier.notify(
                    context, 2, "Batterie chaude : ${s.temperatureC} °C",
                    "Retirez la coque, évitez le soleil et les jeux lourds pendant la charge."
                )
                p.tempAlertSent = true
            } else if (s.temperatureC < p.tempThreshold - 4) {
                p.tempAlertSent = false
            }
        }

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

/** Relevé toutes les 15 min : regroupé par Android avec les autres tâches, quasi gratuit. */
class BatteryWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        Monitor.run(applicationContext)
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            val req = PeriodicWorkRequestBuilder<BatteryWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "moonsaver_sampler", ExistingPeriodicWorkPolicy.KEEP, req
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
        val ch = NotificationChannel(
            CHANNEL_ALERTS, "Alertes batterie", NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Fin de charge et surchauffe" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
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
            .build()
        NotificationManagerCompat.from(context).notify(id, n)
    }
}
