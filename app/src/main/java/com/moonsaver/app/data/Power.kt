package com.moonsaver.app.data

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/* ------------------------------------------------------------------ */
/*  Consommation des applications                                      */
/* ------------------------------------------------------------------ */

data class AppUsageInfo(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val foregroundMs: Long,
    val dataBytes: Long,
    val lastUsed: Long,
    val share: Float,       // part estimée de l'impact (0..1)
)

object AppUsage {

    fun hasAccess(context: Context): Boolean {
        val ops = context.getSystemService(AppOpsManager::class.java)
        val mode = if (Build.VERSION.SDK_INT >= 29) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return if (mode == AppOpsManager.MODE_DEFAULT) {
            context.checkCallingOrSelfPermission(android.Manifest.permission.PACKAGE_USAGE_STATS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            mode == AppOpsManager.MODE_ALLOWED
        }
    }

    /**
     * Android ne donne pas aux applis ordinaires la consommation exacte en mAh par appli.
     * On estime l'impact à partir du temps d'écran au premier plan et des données réseau
     * (les deux principaux postes de dépense d'énergie).
     */
    fun load(context: Context, days: Int): List<AppUsageInfo> {
        val pm = context.packageManager
        val end = System.currentTimeMillis()
        val start = end - days * 24L * 3600_000L

        val fg = HashMap<String, Long>()
        val last = HashMap<String, Long>()
        try {
            val usm = context.getSystemService(UsageStatsManager::class.java)
            usm.queryAndAggregateUsageStats(start, end).forEach { (pkg, st) ->
                if (st.totalTimeInForeground > 0) {
                    fg[pkg] = st.totalTimeInForeground
                    last[pkg] = st.lastTimeUsed
                }
            }
        } catch (e: Exception) { /* accès refusé */ }

        val bytes = HashMap<String, Long>()
        try {
            val nsm = context.getSystemService(NetworkStatsManager::class.java)
            @Suppress("DEPRECATION")
            val types = listOf(ConnectivityManager.TYPE_WIFI, ConnectivityManager.TYPE_MOBILE)
            for (type in types) {
                try {
                    val stats = nsm.querySummary(type, null, start, end)
                    val b = NetworkStats.Bucket()
                    while (stats.hasNextBucket()) {
                        stats.getNextBucket(b)
                        val pkg = pm.getPackagesForUid(b.uid)?.firstOrNull() ?: continue
                        bytes[pkg] = (bytes[pkg] ?: 0L) + b.rxBytes + b.txBytes
                    }
                    stats.close()
                } catch (e: Exception) { /* type de réseau indisponible */ }
            }
        } catch (e: Exception) { }

        val pkgs = (fg.keys + bytes.keys).toSet()
        val raw = pkgs.mapNotNull { pkg ->
            val fgMs = fg[pkg] ?: 0L
            val data = bytes[pkg] ?: 0L
            if (fgMs < 60_000 && data < 2L * 1024 * 1024) return@mapNotNull null
            val ai: ApplicationInfo = try {
                pm.getApplicationInfo(pkg, 0)
            } catch (e: PackageManager.NameNotFoundException) {
                return@mapNotNull null
            }
            val score = fgMs / 60_000f + data / (1024f * 1024f) * 0.4f
            Triple(ai, Pair(fgMs, data), score)
        }.sortedByDescending { it.third }.take(40)

        val total = raw.sumOf { it.third.toDouble() }.toFloat().coerceAtLeast(0.001f)
        return raw.map { (ai, usage, score) ->
            val icon = try {
                pm.getApplicationIcon(ai).toBitmap(96, 96).asImageBitmap()
            } catch (e: Exception) { null }
            AppUsageInfo(
                packageName = ai.packageName,
                label = pm.getApplicationLabel(ai).toString(),
                icon = icon,
                foregroundMs = usage.first,
                dataBytes = usage.second,
                lastUsed = last[ai.packageName] ?: 0L,
                share = score / total,
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Mode Éco : luminosité + délai de mise en veille                    */
/* ------------------------------------------------------------------ */

object EcoMode {
    fun canWrite(context: Context) = Settings.System.canWrite(context)

    fun enable(context: Context): Boolean {
        if (!canWrite(context)) return false
        val cr = context.contentResolver
        val p = Prefs(context)
        return try {
            if (!p.ecoActive) {
                p.ecoSavedMode = Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS_MODE, 0)
                p.ecoSavedBrightness = Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS, 128)
                p.ecoSavedTimeout = Settings.System.getInt(cr, Settings.System.SCREEN_OFF_TIMEOUT, 60_000)
            }
            Settings.System.putInt(
                cr, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(cr, Settings.System.SCREEN_BRIGHTNESS, 64)
            Settings.System.putInt(cr, Settings.System.SCREEN_OFF_TIMEOUT, 30_000)
            p.ecoActive = true
            true
        } catch (e: Exception) {
            false
        }
    }

    fun disable(context: Context): Boolean {
        if (!canWrite(context)) return false
        val cr = context.contentResolver
        val p = Prefs(context)
        return try {
            Settings.System.putInt(cr, Settings.System.SCREEN_BRIGHTNESS_MODE, p.ecoSavedMode)
            Settings.System.putInt(cr, Settings.System.SCREEN_BRIGHTNESS, p.ecoSavedBrightness)
            Settings.System.putInt(cr, Settings.System.SCREEN_OFF_TIMEOUT, p.ecoSavedTimeout)
            p.ecoActive = false
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Luminosité manuelle élevée ? (pour les conseils) */
    fun brightnessHigh(context: Context): Boolean = try {
        val cr = context.contentResolver
        Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS_MODE, 1) ==
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL &&
            Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS, 0) > 180
    } catch (e: Exception) {
        false
    }
}

/* ------------------------------------------------------------------ */
/*  Nettoyage des processus en arrière-plan                            */
/* ------------------------------------------------------------------ */

object Cleaner {
    /** Ferme les processus en arrière-plan des applis utilisateur ; renvoie le nombre d'applis traitées. */
    fun killBackground(context: Context): Int {
        val am = context.getSystemService(ActivityManager::class.java)
        var n = 0
        context.packageManager.getInstalledApplications(0).forEach { ai ->
            if (ai.packageName != context.packageName && (ai.flags and ApplicationInfo.FLAG_SYSTEM) == 0) {
                am.killBackgroundProcesses(ai.packageName)
                n++
            }
        }
        return n
    }

    /** Nettoyage manuel : renvoie (applis traitées, Mo récupérés). */
    fun clean(context: Context): Pair<Int, Long> {
        val am = context.getSystemService(ActivityManager::class.java)
        fun avail(): Long = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }.availMem
        val before = avail()
        val n = killBackground(context)
        Thread.sleep(800)
        val freedMb = ((avail() - before).coerceAtLeast(0L)) / (1024 * 1024)
        return n to freedMb
    }
}
