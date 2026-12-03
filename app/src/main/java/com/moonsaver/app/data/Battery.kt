package com.moonsaver.app.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import com.moonsaver.app.i18n.S
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.math.abs
import kotlin.math.roundToInt

data class BatterySnapshot(
    val timestamp: Long,
    val level: Int,
    val status: Int,
    val plugged: Int,
    val health: Int,
    val temperatureC: Float,
    val voltageMv: Int,
    /** Positif en charge, négatif en décharge, 0 si inconnu. */
    val currentMa: Int,
    /** Courant moyen (même convention), 0 si non fourni. */
    val currentAvgMa: Int,
    /** Charge restante en mAh, -1 si non fournie par l'appareil. */
    val chargeCounterMah: Int,
    /** Énergie restante en mWh, -1 si non fournie. */
    val energyMwh: Long,
    /** Puissance maximale annoncée par le chargeur en W, 0 si inconnue. */
    val chargerMaxW: Float,
    /** Estimation d'Android du temps avant charge complète (minutes), -1 si indisponible. */
    val androidChargeMin: Int,
    val technology: String,
) {
    val isPlugged: Boolean get() = plugged != 0
    val isCharging: Boolean
        get() = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            (isPlugged && status == BatteryManager.BATTERY_STATUS_FULL)
    val powerW: Float get() = voltageMv / 1000f * abs(currentMa) / 1000f
}

object BatteryReader {

    /** Lecture instantanée : aucune écoute permanente, donc aucun coût en veille. */
    fun read(context: Context, prefs: Prefs, screenOn: Boolean = false): BatterySnapshot {
        val i: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

        val rawLevel = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val level = if (rawLevel >= 0 && scale > 0) rawLevel * 100 / scale
        else bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)

        val status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        val plugged = i?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val health = i?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val temp = (i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val rawVoltage = i?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val voltage = if (rawVoltage in 1..20) rawVoltage * 1000 else rawVoltage
        val tech = i?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() } ?: "—"

        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING
        val sign = if (charging) 1 else -1
        val currentAbs = normalizeCurrent(
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW), prefs, screenOn && !charging
        )
        val avgAbs = normalizeCurrent(
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE), prefs, false
        )

        val rawCounter = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        val counter = when {
            rawCounter == Int.MIN_VALUE || rawCounter <= 0 -> -1
            rawCounter > 100_000 -> rawCounter / 1000      // µAh -> mAh
            else -> rawCounter                              // déjà en mAh
        }

        val rawEnergy = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER)
        val energy = if (rawEnergy == Long.MIN_VALUE || rawEnergy <= 0L) -1L else rawEnergy / 1_000_000L

        // Extras non documentés mais fournis par la plupart des appareils (µA et µV)
        val maxCur = i?.getIntExtra("max_charging_current", 0) ?: 0
        val maxVolt = i?.getIntExtra("max_charging_voltage", 0) ?: 0
        val chargerW = if (plugged != 0 && maxCur > 0) {
            val v = if (maxVolt > 0) maxVolt / 1_000_000f else 5f
            (maxCur / 1_000_000f) * v
        } else 0f

        val androidMin = if (Build.VERSION.SDK_INT >= 28 && charging) {
            val ms = bm.computeChargeTimeRemaining()
            if (ms > 0) (ms / 60_000L).toInt() else -1
        } else -1

        return BatterySnapshot(
            timestamp = System.currentTimeMillis(),
            level = level,
            status = status,
            plugged = plugged,
            health = health,
            temperatureC = temp,
            voltageMv = voltage,
            currentMa = sign * currentAbs,
            currentAvgMa = sign * avgAbs,
            chargeCounterMah = counter,
            energyMwh = energy,
            chargerMaxW = chargerW,
            androidChargeMin = androidMin,
            technology = tech,
        )
    }

    private fun normalizeCurrent(raw: Int, prefs: Prefs, canLearnUnit: Boolean): Int {
        if (raw == Int.MIN_VALUE || raw == Int.MAX_VALUE || raw == 0) return 0
        val a = abs(raw)
        // Écran allumé sur batterie : la consommation dépasse toujours ~50 mA.
        // Une valeur < 4000 signifie donc que l'appareil parle en mA, pas en µA.
        if (canLearnUnit) {
            if (!prefs.currentInMa && a < 4000) prefs.currentInMa = true
            else if (prefs.currentInMa && a > 30_000) prefs.currentInMa = false
        }
        return if (prefs.currentInMa) a else a / 1000
    }
}

/** Flux de mesures en direct, actif seulement quand l'écran de l'appli est visible. */
fun batteryFlow(context: Context): Flow<BatterySnapshot> = flow {
    val prefs = Prefs(context)
    while (true) {
        emit(BatteryReader.read(context, prefs, screenOn = true))
        delay(2000)
    }
}.flowOn(Dispatchers.Default)

object BatteryInfo {
    @Volatile private var detected: Int? = null

    /** Capacité d'origine lue dans le profil d'énergie du système (si disponible). */
    fun detectedDesignCapacity(context: Context): Int {
        detected?.let { return it }
        val value = try {
            val cls = Class.forName("com.android.internal.os.PowerProfile")
            val profile = cls.getConstructor(Context::class.java).newInstance(context)
            (cls.getMethod("getBatteryCapacity").invoke(profile) as Double)
        } catch (t: Throwable) {
            0.0
        }
        val result = if (value in 500.0..30_000.0) value.roundToInt() else 0
        detected = result
        return result
    }

    fun designCapacity(context: Context, prefs: Prefs): Int =
        prefs.designCapacityMah.takeIf { it > 0 } ?: detectedDesignCapacity(context)

    /** Capacité utile pour les calculs : mesurée, sinon d'origine, sinon 0. */
    fun fullCapacity(prefs: Prefs, design: Int): Float =
        prefs.estimatedCapacityMah.takeIf { it > 0f } ?: design.toFloat().coerceAtLeast(0f)

    fun healthLabel(h: Int, s: S): String = when (h) {
        BatteryManager.BATTERY_HEALTH_GOOD -> s.healthGood
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> s.healthOverheat
        BatteryManager.BATTERY_HEALTH_DEAD -> s.healthDead
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> s.healthOverVoltage
        BatteryManager.BATTERY_HEALTH_COLD -> s.healthCold
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> s.healthFailure
        else -> s.healthUnknown
    }

    fun sourceLabel(p: Int, s: S): String = when (p) {
        BatteryManager.BATTERY_PLUGGED_AC -> s.srcAc
        BatteryManager.BATTERY_PLUGGED_USB -> s.srcUsb
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> s.srcWireless
        else -> s.srcBattery
    }

    fun statusLabel(b: BatterySnapshot, s: S): String = when {
        b.status == BatteryManager.BATTERY_STATUS_FULL && b.isPlugged -> s.statusFull(sourceLabel(b.plugged, s))
        b.isCharging -> s.statusCharging(sourceLabel(b.plugged, s))
        b.isPlugged -> s.statusPluggedIdle
        else -> s.statusOnBattery
    }

    fun chargeTypeLabel(watts: Float, s: S): String = when {
        watts < 7.5f -> s.chargeSlow
        watts < 15f -> s.chargeNormal
        else -> s.chargeFast
    }

    /** Minutes avant batterie pleine (en charge) ou vide (en décharge). */
    fun timeEstimateMinutes(b: BatterySnapshot, prefs: Prefs, design: Int): Int? {
        val cur = abs(b.currentMa)
        if (cur < 5) return null
        val full = fullCapacity(prefs, design)
        if (full <= 0f) return null
        val now = if (b.chargeCounterMah > 0) b.chargeCounterMah.toFloat() else full * b.level / 100f
        val mah = if (b.isCharging) (full - now).coerceAtLeast(0f) else now
        val minutes = (mah / cur * 60f).roundToInt()
        return minutes.takeIf { it in 1..(72 * 60) }
    }

    /** Vitesse instantanée en %/h (positive en charge, négative en décharge). */
    fun ratePerHour(b: BatterySnapshot, prefs: Prefs, design: Int): Float? {
        val full = fullCapacity(prefs, design)
        if (full <= 0f || b.currentMa == 0) return null
        return b.currentMa / full * 100f
    }

    /** Énergie restante en Wh (compteur Android, sinon mAh × tension). */
    fun energyWh(b: BatterySnapshot): Float? = when {
        b.energyMwh > 0L -> b.energyMwh / 1000f
        b.chargeCounterMah > 0 && b.voltageMv > 0 -> b.chargeCounterMah * (b.voltageMv / 1000f) / 1000f
        else -> null
    }

    /** Santé estimée en % (capacité mesurée / capacité d'origine), null si inconnue. */
    fun healthPercent(prefs: Prefs, design: Int): Int? {
        val est = prefs.estimatedCapacityMah
        if (est <= 0f || design <= 0) return null
        return (est / design * 100f).roundToInt().coerceIn(1, 100)
    }
}
