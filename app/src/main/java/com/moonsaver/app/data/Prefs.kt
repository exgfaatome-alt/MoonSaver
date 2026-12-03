package com.moonsaver.app.data

import android.content.Context
import android.content.SharedPreferences
import com.moonsaver.app.BuildConfig

/** Informations affichables, chacune activable/désactivable dans les Réglages. */
enum class InfoKey(val history: Boolean = false) {
    TIME_LEFT, ANDROID_ESTIMATE, TEMPERATURE, VOLTAGE, CURRENT, CURRENT_AVG, POWER, RATE,
    REMAINING, ENERGY, SOURCE, CHARGER, HEALTH_ANDROID, TECHNOLOGY, SESSION, HEALTH_CARD, PROTECTION,
    CHART_LEVEL(true), CHART_TEMP(true), CHART_CURRENT(true), CHART_VOLTAGE(true), STATS(true), SESSIONS(true),
}

/** Éléments du widget et de la notification du Mode actif. needsCurrent = lecture du courant. */
enum class LiveItem(val needsCurrent: Boolean) {
    STATUS(false), TIME(true), TEMP(false), CURRENT(true), POWER(true), RATE(true), VOLTAGE(false),
}

/** Réglages et état persistant de MoonSaver (SharedPreferences, très léger). */
class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("moonsaver", Context.MODE_PRIVATE)

    private fun bool(key: String, def: Boolean) = sp.getBoolean(key, def)
    private fun setBool(key: String, v: Boolean) = sp.edit().putBoolean(key, v).apply()
    private fun int(key: String, def: Int) = sp.getInt(key, def)
    private fun setInt(key: String, v: Int) = sp.edit().putInt(key, v).apply()
    private fun float(key: String, def: Float) = sp.getFloat(key, def)
    private fun setFloat(key: String, v: Float) = sp.edit().putFloat(key, v).apply()
    private fun str(key: String, def: String) = sp.getString(key, def) ?: def
    private fun setStr(key: String, v: String) = sp.edit().putString(key, v).apply()

    // --- Langue : "system", "fr", "en", "zh"
    var language: String
        get() = str("language", "system"); set(v) = setStr("language", v)

    // --- Informations affichées
    var hiddenInfo: Set<String>
        get() = HashSet(sp.getStringSet("hidden_info", emptySet()) ?: emptySet())
        set(v) = sp.edit().putStringSet("hidden_info", HashSet(v)).apply()

    fun isShown(k: InfoKey): Boolean = k.name !in hiddenInfo

    // --- Fréquence des relevés (minutes)
    var sampleInterval: Int
        get() = int("sample_interval", 15); set(v) = setInt("sample_interval", v)

    // --- Protection de la batterie
    var chargeAlertEnabled: Boolean
        get() = bool("charge_alert", true); set(v) = setBool("charge_alert", v)
    var chargeThreshold: Int
        get() = int("charge_threshold", 80); set(v) = setInt("charge_threshold", v)
    var chargeAlertSent: Boolean
        get() = bool("charge_alert_sent", false); set(v) = setBool("charge_alert_sent", v)
    var tempAlertEnabled: Boolean
        get() = bool("temp_alert", true); set(v) = setBool("temp_alert", v)
    var tempThreshold: Int
        get() = int("temp_threshold", 42); set(v) = setInt("temp_threshold", v)
    var tempAlertSent: Boolean
        get() = bool("temp_alert_sent", false); set(v) = setBool("temp_alert_sent", v)

    // --- Notifications supplémentaires (téléphone et montre)
    var lowAlertEnabled: Boolean
        get() = bool("low_alert", true); set(v) = setBool("low_alert", v)
    var lowThreshold: Int
        get() = int("low_threshold", 20); set(v) = setInt("low_threshold", v)
    var lowAlertSent: Boolean
        get() = bool("low_alert_sent", false); set(v) = setBool("low_alert_sent", v)
    var plugAlertEnabled: Boolean
        get() = bool("plug_alert", false); set(v) = setBool("plug_alert", v)
    var stepAlertEnabled: Boolean
        get() = bool("step_alert", false); set(v) = setBool("step_alert", v)
    var lastPlugged: Int
        get() = int("last_plugged", -1); set(v) = setInt("last_plugged", v)
    var lastStep: Int
        get() = int("last_step", -1); set(v) = setInt("last_step", v)

    // --- Statistiques de santé
    var lastLevel: Int
        get() = int("last_level", -1); set(v) = setInt("last_level", v)
    var cumulativeDischarge: Float
        get() = float("cumulative_discharge", 0f); set(v) = setFloat("cumulative_discharge", v)
    var estimatedCapacityMah: Float
        get() = float("estimated_capacity", 0f); set(v) = setFloat("estimated_capacity", v)
    /** Capacité d'origine saisie par l'utilisateur (0 = détection automatique). */
    var designCapacityMah: Int
        get() = int("design_capacity", 0); set(v) = setInt("design_capacity", v)
    /** Certains appareils renvoient le courant en mA au lieu de µA. */
    var currentInMa: Boolean
        get() = bool("current_in_ma", false); set(v) = setBool("current_in_ma", v)

    // --- Mode Éco
    var ecoActive: Boolean
        get() = bool("eco_active", false); set(v) = setBool("eco_active", v)
    var ecoSavedMode: Int
        get() = int("eco_saved_mode", 0); set(v) = setInt("eco_saved_mode", v)
    var ecoSavedBrightness: Int
        get() = int("eco_saved_brightness", 128); set(v) = setInt("eco_saved_brightness", v)
    var ecoSavedTimeout: Int
        get() = int("eco_saved_timeout", 60_000); set(v) = setInt("eco_saved_timeout", v)

    // --- Mode veille
    var standbyEnabled: Boolean
        get() = bool("standby_enabled", false); set(v) = setBool("standby_enabled", v)
    var standbyScheduled: Boolean
        get() = bool("standby_scheduled", true); set(v) = setBool("standby_scheduled", v)
    var standbyStart: Int
        get() = int("standby_start", 23); set(v) = setInt("standby_start", v)
    var standbyEnd: Int
        get() = int("standby_end", 7); set(v) = setInt("standby_end", v)
    var standbyClean: Boolean
        get() = bool("standby_clean", true); set(v) = setBool("standby_clean", v)
    var standbyDnd: Boolean
        get() = bool("standby_dnd", false); set(v) = setBool("standby_dnd", v)
    var standbyDndApplied: Boolean
        get() = bool("standby_dnd_applied", false); set(v) = setBool("standby_dnd_applied", v)
    var standbyDndPrevious: Int
        get() = int("standby_dnd_prev", 1); set(v) = setInt("standby_dnd_prev", v)

    // --- Mode actif (service + widget)
    var liveMode: Boolean
        get() = bool("live_mode", false); set(v) = setBool("live_mode", v)
    /** 0 = économe (événements batterie), 1 = équilibré (30 s), 2 = temps réel (5 s). Écran allumé seulement. */
    var liveRefresh: Int
        get() = int("live_refresh", 0); set(v) = setInt("live_refresh", v)
    var liveStatusIcon: Boolean
        get() = bool("live_status_icon", true); set(v) = setBool("live_status_icon", v)
    var liveItems: Set<String>
        get() = HashSet(
            sp.getStringSet("live_items", setOf(LiveItem.STATUS.name, LiveItem.TIME.name, LiveItem.TEMP.name))
                ?: emptySet()
        )
        set(v) = sp.edit().putStringSet("live_items", HashSet(v)).apply()

    // --- Mise à jour
    var updateRepo: String
        get() = str("update_repo", BuildConfig.GITHUB_REPO); set(v) = setStr("update_repo", v)
}
