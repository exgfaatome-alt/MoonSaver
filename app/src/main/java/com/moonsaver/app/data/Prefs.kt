package com.moonsaver.app.data

import android.content.Context
import android.content.SharedPreferences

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
}
