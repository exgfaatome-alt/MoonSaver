package com.moonsaver.app.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.moonsaver.app.data.InfoKey
import com.moonsaver.app.data.LiveItem
import com.moonsaver.app.data.Prefs
import java.util.Locale

/**
 * Tous les textes de l'application. Chaque langue implémente cette interface :
 * une traduction oubliée provoque une erreur de compilation.
 */
interface S {
    val locale: Locale
    val byteUnits: List<String>
    fun duration(min: Int): String

    // Navigation
    val tabBattery: String
    val tabHistory: String
    val tabApps: String
    val tabOptimize: String
    val settings: String
    val headerHome: String
    val headerHistory: String
    val headerApps: String
    val headerOptimize: String
    val headerSettings: String

    // État
    fun statusFull(src: String): String
    fun statusCharging(src: String): String
    val statusPluggedIdle: String
    val statusOnBattery: String
    val srcAc: String
    val srcUsb: String
    val srcWireless: String
    val srcBattery: String
    val healthGood: String
    val healthOverheat: String
    val healthDead: String
    val healthOverVoltage: String
    val healthCold: String
    val healthFailure: String
    val healthUnknown: String
    val estimating: String
    fun fullIn(t: String): String
    fun timeLeft(t: String): String
    val chargeSlow: String
    val chargeNormal: String
    val chargeFast: String

    // Tuiles
    val temperature: String
    val voltage: String
    val currentIn: String
    val currentOut: String
    val currentAvg: String
    val power: String
    val rate: String
    val remaining: String
    val energy: String
    val source: String
    val charger: String
    val androidHealth: String
    val technology: String
    val androidEstimate: String

    // Session en cours
    val sessionNowCharging: String
    val sessionNowDischarging: String
    val sessionDuration: String
    val sessionChange: String
    val sessionAmount: String
    val sessionSpeed: String
    val sessionWaiting: String

    // Santé
    val healthTitle: String
    val capacityMeasured: String
    val capacityDesign: String
    val measuring: String
    val designUnknown: String
    val cyclesSinceInstall: String
    val healthHint: String

    // Protection
    val protectionTitle: String
    fun chargeAlertAt(th: Int): String
    val chargeAlertOff: String
    fun tempAlertAbove(t: Int): String
    val tempAlertOff: String
    fun discreetSampling(min: Int): String
    val unplugNow: String
    val standbyOnLine: String

    // Historique
    val p24h: String
    val p7d: String
    val p30d: String
    val collectingTitle: String
    fun collectingText(min: Int): String
    val chartLevel: String
    val chartTemp: String
    val chartCurrent: String
    val chartVoltage: String
    val chargerPeriods: String
    val statsTitle: String
    val avgDischarge: String
    val avgChargeSpeed: String
    val recharges: String
    val maxTemp: String
    val avgTemp: String
    val timeOnCharger: String
    val sessionsTitle: String
    val sessionCharge: String
    val sessionDischarge: String
    val noSessions: String

    // Applis
    val permTitle: String
    val permText: String
    val permButton: String
    val appsHint: String
    val noData: String
    fun appLine(screen: String, data: String): String

    // Optimiser
    val ecoTitle: String
    val ecoDesc: String
    val allowSettings: String
    val ecoOn: String
    val ecoOff: String
    val protectionSection: String
    val chargeAlertTitle: String
    fun chargeAlertDesc(th: Int): String
    val tempAlertTitle: String
    fun tempAlertDesc(t: Int): String
    val quickSettings: String
    val qsSaver: String
    val qsSaverDesc: String
    val qsDark: String
    val qsDarkDesc: String
    val qsWifi: String
    val qsWifiDesc: String
    val qsBt: String
    val qsBtDesc: String
    val qsLocation: String
    val qsLocationDesc: String
    val qsAppOpt: String
    val qsAppOptDesc: String
    val cleanTitle: String
    val cleanDesc: String
    val cleanNow: String
    val cleaning: String
    fun cleanResult(n: Int, mb: Long): String
    val tipsTitle: String
    fun tipHot(t: String): String
    fun tipUnplug(level: Int): String
    val tipLow: String
    val tipBright: String
    val tipRange: String
    val tipSlowCharger: String
    val tipDark: String

    // Mode veille
    val standbyTitle: String
    val standbyDesc: String
    val standbyEnable: String
    val standbySchedule: String
    val standbyScheduleDesc: String
    fun standbyHours(start: Int, end: Int): String
    val standbyStartLabel: String
    val standbyEndLabel: String
    val standbyClean: String
    val standbyCleanDesc: String
    val standbyDnd: String
    val standbyDndDesc: String
    val standbyDndGrant: String
    val standbyActiveNow: String
    val standbyInactiveNow: String

    // Réglages
    val languageTitle: String
    val langSystem: String
    val infoSection: String
    val infoSectionDesc: String
    val infoBatteryGroup: String
    val infoHistoryGroup: String
    fun infoLabel(k: InfoKey): String
    val samplingTitle: String
    val samplingDesc: String
    val designTitle: String
    val designDesc: String

    // Mise à jour
    val updateTitle: String
    fun currentVersion(v: String): String
    val repoLabel: String
    val repoHint: String
    val checkUpdate: String
    val checking: String
    val upToDate: String
    fun newVersion(v: String): String
    val downloadInstall: String
    fun downloading(pct: Int): String
    val allowInstall: String
    fun updateError(msg: String): String
    val noRelease: String
    val repoMissing: String
    val releaseNotes: String

    // Mode actif et widget
    val liveTitle: String
    val liveDesc: String
    val liveEnable: String
    val liveEnableDesc: String
    val liveRefreshTitle: String
    val refreshEco: String
    val refreshBalanced: String
    val refreshRealtime: String
    fun refreshDesc(mode: Int): String
    val liveStatusIcon: String
    val liveStatusIconDesc: String
    val liveItemsTitle: String
    fun liveItemLabel(k: LiveItem): String
    val tagLight: String
    val tagCurrent: String
    val liveCostNote: String
    val livePresetEco: String
    val livePresetDone: String
    val addWidget: String
    val widgetUnsupported: String
    val liveBatteryOpt: String
    val liveBatteryOptDesc: String
    val liveChannel: String
    val liveChannelDesc: String
    val liveOnLine: String

    // Notifications téléphone et montre
    val watchTitle: String
    val watchDesc: String
    val lowAlertTitle: String
    fun lowAlertDesc(th: Int): String
    val plugAlertTitle: String
    val plugAlertDesc: String
    val stepAlertTitle: String
    val stepAlertDesc: String
    val watchHowToTitle: String
    val watchHowTo: String
    val watchLiveNote: String
    val watchDndWarning: String
    val watchTest: String
    val watchTestSent: String
    val watchBlocked: String
    val openGarmin: String
    val garminMissing: String
    val widgetHelp: String
    fun notifLowTitle(level: Int): String
    val notifLowText: String
    fun notifPluggedTitle(level: Int, src: String): String
    fun notifUnpluggedTitle(level: Int): String
    val notifChargeStarted: String
    fun notifStepTitle(level: Int): String
    val watchTestTitle: String
    fun watchTestText(level: Int, status: String): String

    // Notifications
    val notifChannel: String
    val notifChannelDesc: String
    fun notifChargeTitle(level: Int): String
    val notifChargeText: String
    fun notifHotTitle(t: String): String
    val notifHotText: String

    // Utilitaires
    fun n1(v: Float): String = String.format(locale, "%.1f", v)
    fun n2(v: Float): String = String.format(locale, "%.2f", v)
    fun bytes(b: Long): String = when {
        b >= 1L shl 30 -> String.format(locale, "%.1f %s", b / (1024f * 1024f * 1024f), byteUnits[3])
        b >= 1L shl 20 -> String.format(locale, "%.0f %s", b / (1024f * 1024f), byteUnits[2])
        b >= 1L shl 10 -> String.format(locale, "%.0f %s", b / 1024f, byteUnits[1])
        else -> "$b ${byteUnits[0]}"
    }
}

object I18n {
    val languages = listOf("system", "fr", "en", "zh")

    fun forCode(code: String): S = when (code) {
        "fr" -> Fr
        "en" -> En
        "zh" -> ZhTw
        else -> when (Locale.getDefault().language) {
            "fr" -> Fr
            "zh" -> ZhTw
            else -> En
        }
    }

    fun strings(context: Context): S = forCode(Prefs(context).language)

    /** Nom de chaque langue, écrit dans cette langue. */
    fun nativeName(code: String, s: S): String = when (code) {
        "fr" -> "Français"
        "en" -> "English"
        "zh" -> "繁體中文"
        else -> s.langSystem
    }
}

val LocalStrings = staticCompositionLocalOf<S> { En }

/* ==================================================================== */
/*  FRANÇAIS                                                             */
/* ==================================================================== */

object Fr : S {
    override val locale: Locale = Locale.FRANCE
    override val byteUnits = listOf("o", "Ko", "Mo", "Go")
    override fun duration(min: Int): String {
        val h = min / 60; val m = min % 60
        return when { h == 0 -> "$m min"; m == 0 -> "$h h"; else -> String.format(locale, "%d h %02d", h, m) }
    }

    override val tabBattery = "Batterie"
    override val tabHistory = "Historique"
    override val tabApps = "Applis"
    override val tabOptimize = "Optimiser"
    override val settings = "Réglages"
    override val headerHome = "État de la batterie en direct"
    override val headerHistory = "Charge, décharge et température"
    override val headerApps = "Consommation des applications"
    override val headerOptimize = "Économiser l'énergie"
    override val headerSettings = "Affichage, langue et mises à jour"

    override fun statusFull(src: String) = "Pleine · $src"
    override fun statusCharging(src: String) = "En charge · $src"
    override val statusPluggedIdle = "Branchée · pas en charge"
    override val statusOnBattery = "Sur batterie"
    override val srcAc = "secteur"
    override val srcUsb = "USB"
    override val srcWireless = "sans fil"
    override val srcBattery = "batterie"
    override val healthGood = "Bonne"
    override val healthOverheat = "Surchauffe"
    override val healthDead = "Usée"
    override val healthOverVoltage = "Surtension"
    override val healthCold = "Trop froide"
    override val healthFailure = "Défaillance"
    override val healthUnknown = "Inconnue"
    override val estimating = "Estimation en cours…"
    override fun fullIn(t: String) = "Pleine dans ~$t"
    override fun timeLeft(t: String) = "Autonomie restante ~$t"
    override val chargeSlow = "lente"
    override val chargeNormal = "normale"
    override val chargeFast = "rapide"

    override val temperature = "Température"
    override val voltage = "Tension"
    override val currentIn = "Courant entrant"
    override val currentOut = "Courant consommé"
    override val currentAvg = "Courant moyen"
    override val power = "Puissance"
    override val rate = "Vitesse"
    override val remaining = "Charge restante"
    override val energy = "Énergie restante"
    override val source = "Alimentation"
    override val charger = "Chargeur (max)"
    override val androidHealth = "État Android"
    override val technology = "Technologie"
    override val androidEstimate = "Estimation Android"

    override val sessionNowCharging = "Charge en cours"
    override val sessionNowDischarging = "Décharge en cours"
    override val sessionDuration = "Durée"
    override val sessionChange = "Variation"
    override val sessionAmount = "Quantité"
    override val sessionSpeed = "Vitesse moyenne"
    override val sessionWaiting = "Le suivi commence au prochain relevé."

    override val healthTitle = "Santé de la batterie"
    override val capacityMeasured = "Capacité mesurée"
    override val capacityDesign = "Capacité d'origine"
    override val measuring = "en cours de mesure"
    override val designUnknown = "inconnue (à saisir dans Réglages)"
    override val cyclesSinceInstall = "Cycles estimés depuis l'installation"
    override val healthHint = "La mesure s'affine automatiquement au fil des charges et décharges."

    override val protectionTitle = "Protection active"
    override fun chargeAlertAt(th: Int) = "Alerte de fin de charge à $th %"
    override val chargeAlertOff = "Alerte de fin de charge désactivée"
    override fun tempAlertAbove(t: Int) = "Alerte de surchauffe au-delà de $t °C"
    override val tempAlertOff = "Alerte de surchauffe désactivée"
    override fun discreetSampling(min: Int) = "Relevé discret toutes les $min min, sans service permanent"
    override val unplugNow = "→ Vous pouvez débrancher le chargeur maintenant."
    override val standbyOnLine = "Mode veille activé"

    override val p24h = "24 h"
    override val p7d = "7 jours"
    override val p30d = "30 jours"
    override val collectingTitle = "Collecte en cours"
    override fun collectingText(min: Int) =
        "MoonSaver enregistre un relevé toutes les $min minutes environ. Les courbes apparaîtront après quelques relevés."
    override val chartLevel = "Niveau de charge (%)"
    override val chartTemp = "Température (°C)"
    override val chartCurrent = "Courant (mA)"
    override val chartVoltage = "Tension (V)"
    override val chargerPeriods = "Périodes sur chargeur"
    override val statsTitle = "Statistiques"
    override val avgDischarge = "Décharge moy."
    override val avgChargeSpeed = "Charge moy."
    override val recharges = "Recharges"
    override val maxTemp = "Temp. max"
    override val avgTemp = "Temp. moy."
    override val timeOnCharger = "Sur chargeur"
    override val sessionsTitle = "Journal des sessions"
    override val sessionCharge = "Charge"
    override val sessionDischarge = "Décharge"
    override val noSessions = "Aucune session complète sur cette période."

    override val permTitle = "Autorisation nécessaire"
    override val permText =
        "Pour mesurer la consommation des applications, autorisez MoonSaver dans « Accès aux données d'utilisation ». Les données restent sur votre téléphone."
    override val permButton = "Autoriser l'accès"
    override val appsHint =
        "Impact estimé d'après le temps d'écran et les données réseau. Touchez une application pour l'arrêter ou limiter son activité."
    override val noData = "Aucune donnée pour cette période."
    override fun appLine(screen: String, data: String) = "Écran $screen · Données $data"

    override val ecoTitle = "Mode Éco"
    override val ecoDesc =
        "Luminosité réduite et écran qui s'éteint après 30 s. Vos réglages sont restaurés à la désactivation."
    override val allowSettings = "Autoriser la modification des paramètres"
    override val ecoOn = "Activer le Mode Éco"
    override val ecoOff = "Désactiver et restaurer"
    override val protectionSection = "Protection de la batterie"
    override val chargeAlertTitle = "Alerte de fin de charge"
    override fun chargeAlertDesc(th: Int) = "Notification à $th % : charger moins haut ralentit l'usure"
    override val tempAlertTitle = "Alerte de surchauffe"
    override fun tempAlertDesc(t: Int) = "Au-delà de $t °C"
    override val quickSettings = "Réglages rapides"
    override val qsSaver = "Économiseur de batterie"
    override val qsSaverDesc = "Limite l'activité en arrière-plan"
    override val qsDark = "Thème sombre du système"
    override val qsDarkDesc = "Économise l'énergie sur écran OLED"
    override val qsWifi = "Wi-Fi"
    override val qsWifiDesc = "Coupez-le si vous êtes hors de portée"
    override val qsBt = "Bluetooth"
    override val qsBtDesc = "Désactivez-le quand il ne sert pas"
    override val qsLocation = "Localisation"
    override val qsLocationDesc = "Le GPS est l'un des plus gros consommateurs"
    override val qsAppOpt = "Optimisation des applis"
    override val qsAppOptDesc = "Vérifiez les applis exemptées de mise en veille"
    override val cleanTitle = "Arrêter les processus en arrière-plan"
    override val cleanDesc =
        "Ferme les processus inactifs des applications installées. Android peut les relancer s'ils sont nécessaires."
    override val cleanNow = "Nettoyer maintenant"
    override val cleaning = "Nettoyage…"
    override fun cleanResult(n: Int, mb: Long) = "$n applications vérifiées · $mb Mo de mémoire récupérés"
    override val tipsTitle = "Conseils"
    override fun tipHot(t: String) = "La batterie est chaude ($t °C) : la chaleur est sa pire ennemie."
    override fun tipUnplug(level: Int) = "Débranchez maintenant : rester à $level % sur le chargeur use la batterie."
    override val tipLow = "Rechargez bientôt : évitez de descendre sous 20 %."
    override val tipBright = "Votre luminosité est élevée : c'est le premier poste de consommation."
    override val tipRange = "Idéal pour la longévité : rester entre 20 % et 80 %."
    override val tipSlowCharger = "Préférez un chargeur lent la nuit ; la charge rapide chauffe davantage."
    override val tipDark = "Un fond d'écran sombre réduit la consommation sur écran OLED."

    override val standbyTitle = "Mode veille"
    override val standbyDesc =
        "Réduit la consommation quand le téléphone dort : fermeture des applis en arrière-plan écran éteint et mode Ne pas déranger pour éviter les réveils de l'écran."
    override val standbyEnable = "Activer le mode veille"
    override val standbySchedule = "Plage horaire"
    override val standbyScheduleDesc = "Désactivé : le mode veille agit à toute heure"
    override fun standbyHours(start: Int, end: Int) = "De $start h à $end h"
    override val standbyStartLabel = "Début"
    override val standbyEndLabel = "Fin"
    override val standbyClean = "Fermer les applis en arrière-plan"
    override val standbyCleanDesc = "À chaque relevé, quand l'écran est éteint"
    override val standbyDnd = "Ne pas déranger"
    override val standbyDndDesc = "Seules les alarmes passent ; l'écran ne s'allume plus pour les notifications"
    override val standbyDndGrant = "Autoriser l'accès « Ne pas déranger »"
    override val standbyActiveNow = "Actif en ce moment"
    override val standbyInactiveNow = "En attente de la plage horaire"

    override val languageTitle = "Langue"
    override val langSystem = "Langue du système"
    override val infoSection = "Informations affichées"
    override val infoSectionDesc = "Choisissez ce qui apparaît sur les écrans Batterie et Historique."
    override val infoBatteryGroup = "Écran Batterie"
    override val infoHistoryGroup = "Écran Historique"
    override fun infoLabel(k: InfoKey) = when (k) {
        InfoKey.TIME_LEFT -> "Autonomie / temps de charge"
        InfoKey.ANDROID_ESTIMATE -> "Estimation de charge d'Android"
        InfoKey.TEMPERATURE -> "Température"
        InfoKey.VOLTAGE -> "Tension"
        InfoKey.CURRENT -> "Courant instantané"
        InfoKey.CURRENT_AVG -> "Courant moyen"
        InfoKey.POWER -> "Puissance"
        InfoKey.RATE -> "Vitesse de charge/décharge (%/h)"
        InfoKey.REMAINING -> "Charge restante (mAh)"
        InfoKey.ENERGY -> "Énergie restante (Wh)"
        InfoKey.SOURCE -> "Source d'alimentation"
        InfoKey.CHARGER -> "Puissance du chargeur et type de charge"
        InfoKey.HEALTH_ANDROID -> "État selon Android"
        InfoKey.TECHNOLOGY -> "Technologie"
        InfoKey.SESSION -> "Session de charge/décharge en cours"
        InfoKey.HEALTH_CARD -> "Santé, capacité et cycles"
        InfoKey.PROTECTION -> "Résumé des protections"
        InfoKey.CHART_LEVEL -> "Courbe du niveau"
        InfoKey.CHART_TEMP -> "Courbe de température"
        InfoKey.CHART_CURRENT -> "Courbe du courant"
        InfoKey.CHART_VOLTAGE -> "Courbe de la tension"
        InfoKey.STATS -> "Statistiques"
        InfoKey.SESSIONS -> "Journal des sessions"
    }
    override val samplingTitle = "Fréquence des relevés"
    override val samplingDesc = "Plus espacé = encore moins de consommation, mais un historique moins précis."
    override val designTitle = "Capacité d'origine (mAh)"
    override val designDesc = "Sert au calcul de la santé. Corrigez-la si elle diffère de la fiche technique."

    override val updateTitle = "Mise à jour"
    override fun currentVersion(v: String) = "Version installée : $v"
    override val repoLabel = "Dépôt GitHub (utilisateur/projet)"
    override val repoHint = "Le dépôt doit être public et contenir une Release avec MoonSaver.apk."
    override val checkUpdate = "Rechercher une mise à jour"
    override val checking = "Recherche…"
    override val upToDate = "MoonSaver est à jour."
    override fun newVersion(v: String) = "Nouvelle version disponible : $v"
    override val downloadInstall = "Télécharger et installer"
    override fun downloading(pct: Int) = "Téléchargement… $pct %"
    override val allowInstall = "Autorisez MoonSaver à installer des applications, puis réessayez."
    override fun updateError(msg: String) = "Erreur : $msg"
    override val noRelease = "Aucune Release publiée sur ce dépôt."
    override val repoMissing = "Indiquez le dépôt GitHub."
    override val releaseNotes = "Nouveautés"

    override val liveTitle = "Mode actif et widget"
    override val liveDesc =
        "MoonSaver reste actif après fermeture et affiche la charge/décharge dans un widget d'écran d'accueil, une notification discrète et la barre d'état."
    override val liveEnable = "Activer le Mode actif"
    override val liveEnableDesc = "Service très léger : il ne se réveille qu'aux changements de batterie et se met en pause écran éteint"
    override val liveRefreshTitle = "Mise à jour (écran allumé)"
    override val refreshEco = "Économe"
    override val refreshBalanced = "Équilibré"
    override val refreshRealtime = "Temps réel"
    override fun refreshDesc(mode: Int) = when (mode) {
        2 -> "Toutes les 5 s : courant et puissance très précis, consommation la plus élevée."
        1 -> "Toutes les 30 s environ, plus à chaque changement de batterie."
        else -> "Uniquement quand la batterie change (pourcentage, branchement) : consommation quasi nulle. Recommandé."
    }
    override val liveStatusIcon = "Pourcentage dans la barre d'état"
    override val liveStatusIconDesc = "Remplace l'icône de lune par le niveau de charge"
    override val liveItemsTitle = "Éléments affichés (widget et notification)"
    override fun liveItemLabel(k: LiveItem) = when (k) {
        LiveItem.STATUS -> "État (en charge, sur batterie, source)"
        LiveItem.TIME -> "Temps restant / avant charge complète"
        LiveItem.TEMP -> "Température"
        LiveItem.CURRENT -> "Courant (mA)"
        LiveItem.POWER -> "Puissance (W)"
        LiveItem.RATE -> "Vitesse (%/h)"
        LiveItem.VOLTAGE -> "Tension (V)"
    }
    override val tagLight = "léger"
    override val tagCurrent = "mesure du courant"
    override val liveCostNote =
        "Les éléments « mesure du courant » ne sont précis qu'en mode Équilibré ou Temps réel. En mode Économe, ils ne sont recalculés qu'aux changements de batterie et ne coûtent presque rien."
    override val livePresetEco = "Appliquer le réglage le plus économe"
    override val livePresetDone = "Réglage économe appliqué : mise à jour Économe, état + temps restant + température."
    override val addWidget = "Ajouter le widget à l'écran d'accueil"
    override val widgetUnsupported = "Votre lanceur ne permet pas l'ajout direct : appui long sur l'écran d'accueil → Widgets → MoonSaver."
    override val liveBatteryOpt = "Empêcher le système d'arrêter MoonSaver"
    override val liveBatteryOptDesc = "Utile sur Xiaomi, Huawei, Samsung… : choisissez « Ne pas optimiser » pour MoonSaver"
    override val liveChannel = "Mode actif"
    override val liveChannelDesc = "Niveau de charge permanent, sans son ni vibration"
    override val liveOnLine = "Mode actif : widget et notification en direct"

    override val watchTitle = "Notifications téléphone et montre"
    override val watchDesc =
        "Votre montre (Garmin vívoactive 5 ou autre) reçoit les notifications de MoonSaver via son application compagnon. Choisissez les événements à envoyer :"
    override val lowAlertTitle = "Batterie faible"
    override fun lowAlertDesc(th: Int) = "Quand le niveau descend à $th %"
    override val plugAlertTitle = "Branchement et débranchement"
    override val plugAlertDesc = "Avec le temps de charge ou l'autonomie estimés"
    override val stepAlertTitle = "Paliers de 10 %"
    override val stepAlertDesc = "Un point rapide à chaque dizaine (80 %, 70 %…)"
    override val watchHowToTitle = "Activer sur la montre Garmin"
    override val watchHowTo =
        "1. Ouvrez Garmin Connect → Menu → Paramètres → Notifications → Notifications des applications.\n2. Activez MoonSaver.\n3. Sur la montre : Paramètres → Connectivité → Téléphone → Notifications → activé.\n4. Touchez « Envoyer un test » ci-dessous."
    override val watchLiveNote =
        "La notification permanente du Mode actif n'est pas transmise aux montres (Android et Garmin ignorent les notifications permanentes) : ce sont ces alertes qui vont sur la montre."
    override val watchDndWarning =
        "Attention : Garmin Connect respecte le mode Ne pas déranger du téléphone. Si le Mode veille active Ne pas déranger, la montre ne vibrera pas pendant la plage horaire."
    override val watchTest = "Envoyer un test"
    override val watchTestSent = "Test envoyé : il doit apparaître sur la montre dans quelques secondes."
    override val watchBlocked = "Les notifications de MoonSaver sont bloquées dans les réglages Android."
    override val openGarmin = "Ouvrir Garmin Connect"
    override val garminMissing = "Garmin Connect n'est pas installé sur ce téléphone."
    override val widgetHelp =
        "Widget absent de la liste ? Cherchez « MoonSaver – Batterie » ou « MoonSaver mini » dans les widgets, puis redémarrez le téléphone si besoin (certains lanceurs ne rafraîchissent leur liste qu'au redémarrage)."
    override fun notifLowTitle(level: Int) = "Batterie faible : $level %"
    override val notifLowText = "Branchez le chargeur ou activez l'économiseur de batterie."
    override fun notifPluggedTitle(level: Int, src: String) = "Branché à $level % ($src)"
    override fun notifUnpluggedTitle(level: Int) = "Débranché à $level %"
    override val notifChargeStarted = "Charge en cours"
    override fun notifStepTitle(level: Int) = "Batterie à $level %"
    override val watchTestTitle = "MoonSaver · test"
    override fun watchTestText(level: Int, status: String) = "Batterie $level % · $status"

    override val notifChannel = "Alertes batterie"
    override val notifChannelDesc = "Fin de charge et surchauffe"
    override fun notifChargeTitle(level: Int) = "Batterie à $level %"
    override val notifChargeText = "Débranchez le chargeur pour préserver la santé de votre batterie."
    override fun notifHotTitle(t: String) = "Batterie chaude : $t °C"
    override val notifHotText = "Retirez la coque, évitez le soleil et les jeux lourds pendant la charge."
}

/* ==================================================================== */
/*  ENGLISH                                                              */
/* ==================================================================== */

object En : S {
    override val locale: Locale = Locale.US
    override val byteUnits = listOf("B", "KB", "MB", "GB")
    override fun duration(min: Int): String {
        val h = min / 60; val m = min % 60
        return when { h == 0 -> "$m min"; m == 0 -> "$h h"; else -> String.format(locale, "%d h %02d min", h, m) }
    }

    override val tabBattery = "Battery"
    override val tabHistory = "History"
    override val tabApps = "Apps"
    override val tabOptimize = "Optimize"
    override val settings = "Settings"
    override val headerHome = "Live battery status"
    override val headerHistory = "Charge, discharge and temperature"
    override val headerApps = "App power usage"
    override val headerOptimize = "Save energy"
    override val headerSettings = "Display, language and updates"

    override fun statusFull(src: String) = "Full · $src"
    override fun statusCharging(src: String) = "Charging · $src"
    override val statusPluggedIdle = "Plugged in · not charging"
    override val statusOnBattery = "On battery"
    override val srcAc = "AC"
    override val srcUsb = "USB"
    override val srcWireless = "wireless"
    override val srcBattery = "battery"
    override val healthGood = "Good"
    override val healthOverheat = "Overheating"
    override val healthDead = "Dead"
    override val healthOverVoltage = "Over voltage"
    override val healthCold = "Too cold"
    override val healthFailure = "Failure"
    override val healthUnknown = "Unknown"
    override val estimating = "Estimating…"
    override fun fullIn(t: String) = "Full in ~$t"
    override fun timeLeft(t: String) = "~$t remaining"
    override val chargeSlow = "slow"
    override val chargeNormal = "normal"
    override val chargeFast = "fast"

    override val temperature = "Temperature"
    override val voltage = "Voltage"
    override val currentIn = "Current in"
    override val currentOut = "Current draw"
    override val currentAvg = "Average current"
    override val power = "Power"
    override val rate = "Rate"
    override val remaining = "Remaining charge"
    override val energy = "Remaining energy"
    override val source = "Power source"
    override val charger = "Charger (max)"
    override val androidHealth = "Android status"
    override val technology = "Technology"
    override val androidEstimate = "Android estimate"

    override val sessionNowCharging = "Charging session"
    override val sessionNowDischarging = "Discharge session"
    override val sessionDuration = "Duration"
    override val sessionChange = "Change"
    override val sessionAmount = "Amount"
    override val sessionSpeed = "Average rate"
    override val sessionWaiting = "Tracking starts at the next reading."

    override val healthTitle = "Battery health"
    override val capacityMeasured = "Measured capacity"
    override val capacityDesign = "Design capacity"
    override val measuring = "measuring"
    override val designUnknown = "unknown (enter it in Settings)"
    override val cyclesSinceInstall = "Estimated cycles since install"
    override val healthHint = "The measurement gets more accurate with each charge and discharge."

    override val protectionTitle = "Active protection"
    override fun chargeAlertAt(th: Int) = "Charge alert at $th%"
    override val chargeAlertOff = "Charge alert off"
    override fun tempAlertAbove(t: Int) = "Overheat alert above $t °C"
    override val tempAlertOff = "Overheat alert off"
    override fun discreetSampling(min: Int) = "Lightweight reading every $min min, no background service"
    override val unplugNow = "→ You can unplug the charger now."
    override val standbyOnLine = "Standby mode on"

    override val p24h = "24 h"
    override val p7d = "7 days"
    override val p30d = "30 days"
    override val collectingTitle = "Collecting data"
    override fun collectingText(min: Int) =
        "MoonSaver records a reading about every $min minutes. Charts will appear after a few readings."
    override val chartLevel = "Charge level (%)"
    override val chartTemp = "Temperature (°C)"
    override val chartCurrent = "Current (mA)"
    override val chartVoltage = "Voltage (V)"
    override val chargerPeriods = "Time on charger"
    override val statsTitle = "Statistics"
    override val avgDischarge = "Avg. discharge"
    override val avgChargeSpeed = "Avg. charge"
    override val recharges = "Recharges"
    override val maxTemp = "Max temp."
    override val avgTemp = "Avg. temp."
    override val timeOnCharger = "On charger"
    override val sessionsTitle = "Session log"
    override val sessionCharge = "Charge"
    override val sessionDischarge = "Discharge"
    override val noSessions = "No complete session in this period."

    override val permTitle = "Permission needed"
    override val permText =
        "To measure app power usage, allow MoonSaver in \"Usage access\". Data stays on your phone."
    override val permButton = "Allow access"
    override val appsHint =
        "Impact estimated from screen time and network data. Tap an app to stop it or restrict its activity."
    override val noData = "No data for this period."
    override fun appLine(screen: String, data: String) = "Screen $screen · Data $data"

    override val ecoTitle = "Eco mode"
    override val ecoDesc = "Lower brightness and screen off after 30 s. Your settings are restored when turned off."
    override val allowSettings = "Allow modifying system settings"
    override val ecoOn = "Turn on Eco mode"
    override val ecoOff = "Turn off and restore"
    override val protectionSection = "Battery protection"
    override val chargeAlertTitle = "Charge alert"
    override fun chargeAlertDesc(th: Int) = "Notify at $th%: charging less slows battery wear"
    override val tempAlertTitle = "Overheat alert"
    override fun tempAlertDesc(t: Int) = "Above $t °C"
    override val quickSettings = "Quick settings"
    override val qsSaver = "Battery saver"
    override val qsSaverDesc = "Limits background activity"
    override val qsDark = "System dark theme"
    override val qsDarkDesc = "Saves energy on OLED screens"
    override val qsWifi = "Wi-Fi"
    override val qsWifiDesc = "Turn it off when out of range"
    override val qsBt = "Bluetooth"
    override val qsBtDesc = "Turn it off when not in use"
    override val qsLocation = "Location"
    override val qsLocationDesc = "GPS is one of the biggest power users"
    override val qsAppOpt = "App optimization"
    override val qsAppOptDesc = "Check which apps are exempt from sleep"
    override val cleanTitle = "Stop background processes"
    override val cleanDesc = "Closes idle processes of installed apps. Android may restart them if needed."
    override val cleanNow = "Clean now"
    override val cleaning = "Cleaning…"
    override fun cleanResult(n: Int, mb: Long) = "$n apps checked · $mb MB of memory freed"
    override val tipsTitle = "Tips"
    override fun tipHot(t: String) = "The battery is hot ($t °C): heat is its worst enemy."
    override fun tipUnplug(level: Int) = "Unplug now: staying at $level% on the charger wears the battery."
    override val tipLow = "Recharge soon: avoid going below 20%."
    override val tipBright = "Your brightness is high: it is the biggest power drain."
    override val tipRange = "Best for longevity: stay between 20% and 80%."
    override val tipSlowCharger = "Use a slow charger overnight; fast charging runs hotter."
    override val tipDark = "A dark wallpaper reduces power use on OLED screens."

    override val standbyTitle = "Standby mode"
    override val standbyDesc =
        "Cuts power use while the phone sleeps: closes background apps when the screen is off and uses Do Not Disturb to avoid screen wake-ups."
    override val standbyEnable = "Turn on standby mode"
    override val standbySchedule = "Schedule"
    override val standbyScheduleDesc = "Off: standby mode works at any time"
    override fun standbyHours(start: Int, end: Int) = "From $start:00 to $end:00"
    override val standbyStartLabel = "Start"
    override val standbyEndLabel = "End"
    override val standbyClean = "Close background apps"
    override val standbyCleanDesc = "At each reading, while the screen is off"
    override val standbyDnd = "Do Not Disturb"
    override val standbyDndDesc = "Only alarms get through; notifications no longer wake the screen"
    override val standbyDndGrant = "Allow Do Not Disturb access"
    override val standbyActiveNow = "Active now"
    override val standbyInactiveNow = "Waiting for scheduled hours"

    override val languageTitle = "Language"
    override val langSystem = "System language"
    override val infoSection = "Displayed information"
    override val infoSectionDesc = "Choose what appears on the Battery and History screens."
    override val infoBatteryGroup = "Battery screen"
    override val infoHistoryGroup = "History screen"
    override fun infoLabel(k: InfoKey) = when (k) {
        InfoKey.TIME_LEFT -> "Time remaining / time to full"
        InfoKey.ANDROID_ESTIMATE -> "Android charge estimate"
        InfoKey.TEMPERATURE -> "Temperature"
        InfoKey.VOLTAGE -> "Voltage"
        InfoKey.CURRENT -> "Instant current"
        InfoKey.CURRENT_AVG -> "Average current"
        InfoKey.POWER -> "Power"
        InfoKey.RATE -> "Charge/discharge rate (%/h)"
        InfoKey.REMAINING -> "Remaining charge (mAh)"
        InfoKey.ENERGY -> "Remaining energy (Wh)"
        InfoKey.SOURCE -> "Power source"
        InfoKey.CHARGER -> "Charger power and charge type"
        InfoKey.HEALTH_ANDROID -> "Android health status"
        InfoKey.TECHNOLOGY -> "Technology"
        InfoKey.SESSION -> "Current charge/discharge session"
        InfoKey.HEALTH_CARD -> "Health, capacity and cycles"
        InfoKey.PROTECTION -> "Protection summary"
        InfoKey.CHART_LEVEL -> "Level chart"
        InfoKey.CHART_TEMP -> "Temperature chart"
        InfoKey.CHART_CURRENT -> "Current chart"
        InfoKey.CHART_VOLTAGE -> "Voltage chart"
        InfoKey.STATS -> "Statistics"
        InfoKey.SESSIONS -> "Session log"
    }
    override val samplingTitle = "Reading frequency"
    override val samplingDesc = "Less frequent = even lower power use, but less detailed history."
    override val designTitle = "Design capacity (mAh)"
    override val designDesc = "Used to compute health. Correct it if it differs from your phone's specs."

    override val updateTitle = "Update"
    override fun currentVersion(v: String) = "Installed version: $v"
    override val repoLabel = "GitHub repository (user/project)"
    override val repoHint = "The repository must be public and have a Release with MoonSaver.apk."
    override val checkUpdate = "Check for updates"
    override val checking = "Checking…"
    override val upToDate = "MoonSaver is up to date."
    override fun newVersion(v: String) = "New version available: $v"
    override val downloadInstall = "Download and install"
    override fun downloading(pct: Int) = "Downloading… $pct%"
    override val allowInstall = "Allow MoonSaver to install apps, then try again."
    override fun updateError(msg: String) = "Error: $msg"
    override val noRelease = "No Release published in this repository."
    override val repoMissing = "Enter the GitHub repository."
    override val releaseNotes = "What's new"

    override val liveTitle = "Active mode and widget"
    override val liveDesc =
        "MoonSaver stays active after being closed and shows charge/discharge in a home screen widget, a discreet notification and the status bar."
    override val liveEnable = "Turn on active mode"
    override val liveEnableDesc = "Very light service: it only wakes on battery changes and pauses while the screen is off"
    override val liveRefreshTitle = "Updates (screen on)"
    override val refreshEco = "Saver"
    override val refreshBalanced = "Balanced"
    override val refreshRealtime = "Real time"
    override fun refreshDesc(mode: Int) = when (mode) {
        2 -> "Every 5 s: very accurate current and power, highest power use."
        1 -> "About every 30 s, plus on each battery change."
        else -> "Only when the battery changes (percentage, plugging in): almost zero power use. Recommended."
    }
    override val liveStatusIcon = "Percentage in status bar"
    override val liveStatusIconDesc = "Replaces the moon icon with the charge level"
    override val liveItemsTitle = "Displayed items (widget and notification)"
    override fun liveItemLabel(k: LiveItem) = when (k) {
        LiveItem.STATUS -> "Status (charging, on battery, source)"
        LiveItem.TIME -> "Time remaining / time to full"
        LiveItem.TEMP -> "Temperature"
        LiveItem.CURRENT -> "Current (mA)"
        LiveItem.POWER -> "Power (W)"
        LiveItem.RATE -> "Rate (%/h)"
        LiveItem.VOLTAGE -> "Voltage (V)"
    }
    override val tagLight = "light"
    override val tagCurrent = "current reading"
    override val liveCostNote =
        "\"Current reading\" items are only accurate in Balanced or Real time mode. In Saver mode they are recalculated only on battery changes and cost almost nothing."
    override val livePresetEco = "Apply the most power-saving setup"
    override val livePresetDone = "Saver setup applied: Saver updates, status + time remaining + temperature."
    override val addWidget = "Add the widget to the home screen"
    override val widgetUnsupported = "Your launcher can't add it directly: long-press the home screen → Widgets → MoonSaver."
    override val liveBatteryOpt = "Stop the system from killing MoonSaver"
    override val liveBatteryOptDesc = "Useful on Xiaomi, Huawei, Samsung…: choose \"Don't optimize\" for MoonSaver"
    override val liveChannel = "Active mode"
    override val liveChannelDesc = "Permanent charge level, no sound or vibration"
    override val liveOnLine = "Active mode: live widget and notification"

    override val watchTitle = "Phone and watch notifications"
    override val watchDesc =
        "Your watch (Garmin vívoactive 5 or other) receives MoonSaver notifications through its companion app. Choose which events to send:"
    override val lowAlertTitle = "Low battery"
    override fun lowAlertDesc(th: Int) = "When the level drops to $th%"
    override val plugAlertTitle = "Plugged in and unplugged"
    override val plugAlertDesc = "With estimated charge time or time remaining"
    override val stepAlertTitle = "10% steps"
    override val stepAlertDesc = "A quick update at each step (80%, 70%…)"
    override val watchHowToTitle = "Turn on for a Garmin watch"
    override val watchHowTo =
        "1. Open Garmin Connect → Menu → Settings → Notifications → App Notifications.\n2. Turn on MoonSaver.\n3. On the watch: Settings → Connectivity → Phone → Notifications → On.\n4. Tap \"Send a test\" below."
    override val watchLiveNote =
        "The permanent Active mode notification is not sent to watches (Android and Garmin skip ongoing notifications): these alerts are what reach the watch."
    override val watchDndWarning =
        "Note: Garmin Connect follows the phone's Do Not Disturb. If Standby mode turns on Do Not Disturb, the watch will not vibrate during those hours."
    override val watchTest = "Send a test"
    override val watchTestSent = "Test sent: it should appear on the watch within a few seconds."
    override val watchBlocked = "MoonSaver notifications are blocked in Android settings."
    override val openGarmin = "Open Garmin Connect"
    override val garminMissing = "Garmin Connect is not installed on this phone."
    override val widgetHelp =
        "Widget not in the list? Look for \"MoonSaver – Battery\" or \"MoonSaver mini\" in widgets, then restart the phone if needed (some launchers only refresh their list after a restart)."
    override fun notifLowTitle(level: Int) = "Low battery: $level%"
    override val notifLowText = "Plug in the charger or turn on battery saver."
    override fun notifPluggedTitle(level: Int, src: String) = "Plugged in at $level% ($src)"
    override fun notifUnpluggedTitle(level: Int) = "Unplugged at $level%"
    override val notifChargeStarted = "Charging"
    override fun notifStepTitle(level: Int) = "Battery at $level%"
    override val watchTestTitle = "MoonSaver · test"
    override fun watchTestText(level: Int, status: String) = "Battery $level% · $status"

    override val notifChannel = "Battery alerts"
    override val notifChannelDesc = "Charge limit and overheating"
    override fun notifChargeTitle(level: Int) = "Battery at $level%"
    override val notifChargeText = "Unplug the charger to protect your battery health."
    override fun notifHotTitle(t: String) = "Battery hot: $t °C"
    override val notifHotText = "Remove the case, avoid direct sun and heavy games while charging."
}

/* ==================================================================== */
/*  繁體中文                                                              */
/* ==================================================================== */

object ZhTw : S {
    override val locale: Locale = Locale.TAIWAN
    override val byteUnits = listOf("B", "KB", "MB", "GB")
    override fun duration(min: Int): String {
        val h = min / 60; val m = min % 60
        return when { h == 0 -> "$m 分鐘"; m == 0 -> "$h 小時"; else -> String.format(locale, "%d 小時 %02d 分", h, m) }
    }

    override val tabBattery = "電池"
    override val tabHistory = "歷史"
    override val tabApps = "應用程式"
    override val tabOptimize = "最佳化"
    override val settings = "設定"
    override val headerHome = "即時電池狀態"
    override val headerHistory = "充電、放電與溫度"
    override val headerApps = "應用程式耗電"
    override val headerOptimize = "節省電力"
    override val headerSettings = "顯示、語言與更新"

    override fun statusFull(src: String) = "已充滿 · $src"
    override fun statusCharging(src: String) = "充電中 · $src"
    override val statusPluggedIdle = "已接上電源 · 未充電"
    override val statusOnBattery = "使用電池"
    override val srcAc = "插座"
    override val srcUsb = "USB"
    override val srcWireless = "無線"
    override val srcBattery = "電池"
    override val healthGood = "良好"
    override val healthOverheat = "過熱"
    override val healthDead = "已損壞"
    override val healthOverVoltage = "電壓過高"
    override val healthCold = "溫度過低"
    override val healthFailure = "故障"
    override val healthUnknown = "未知"
    override val estimating = "估算中…"
    override fun fullIn(t: String) = "約 $t 後充滿"
    override fun timeLeft(t: String) = "剩餘約 $t"
    override val chargeSlow = "慢速"
    override val chargeNormal = "一般"
    override val chargeFast = "快速"

    override val temperature = "溫度"
    override val voltage = "電壓"
    override val currentIn = "輸入電流"
    override val currentOut = "耗用電流"
    override val currentAvg = "平均電流"
    override val power = "功率"
    override val rate = "速度"
    override val remaining = "剩餘電量"
    override val energy = "剩餘能量"
    override val source = "電源"
    override val charger = "充電器（最大）"
    override val androidHealth = "Android 狀態"
    override val technology = "電池類型"
    override val androidEstimate = "Android 估算"

    override val sessionNowCharging = "目前充電階段"
    override val sessionNowDischarging = "目前放電階段"
    override val sessionDuration = "時間"
    override val sessionChange = "變化"
    override val sessionAmount = "電量"
    override val sessionSpeed = "平均速度"
    override val sessionWaiting = "將於下次記錄時開始追蹤。"

    override val healthTitle = "電池健康度"
    override val capacityMeasured = "實測容量"
    override val capacityDesign = "原廠容量"
    override val measuring = "測量中"
    override val designUnknown = "未知（請在設定中輸入）"
    override val cyclesSinceInstall = "安裝後的估計循環次數"
    override val healthHint = "隨著每次充放電，測量會自動變得更準確。"

    override val protectionTitle = "保護功能"
    override fun chargeAlertAt(th: Int) = "充到 $th% 時提醒"
    override val chargeAlertOff = "充電提醒已關閉"
    override fun tempAlertAbove(t: Int) = "超過 $t °C 時發出過熱提醒"
    override val tempAlertOff = "過熱提醒已關閉"
    override fun discreetSampling(min: Int) = "每 $min 分鐘輕量記錄一次，無常駐服務"
    override val unplugNow = "→ 現在可以拔下充電器了。"
    override val standbyOnLine = "待機模式已啟用"

    override val p24h = "24 小時"
    override val p7d = "7 天"
    override val p30d = "30 天"
    override val collectingTitle = "正在收集資料"
    override fun collectingText(min: Int) = "MoonSaver 約每 $min 分鐘記錄一次。記錄幾次後就會顯示圖表。"
    override val chartLevel = "電量 (%)"
    override val chartTemp = "溫度 (°C)"
    override val chartCurrent = "電流 (mA)"
    override val chartVoltage = "電壓 (V)"
    override val chargerPeriods = "接上充電器的時段"
    override val statsTitle = "統計"
    override val avgDischarge = "平均放電"
    override val avgChargeSpeed = "平均充電"
    override val recharges = "充電次數"
    override val maxTemp = "最高溫度"
    override val avgTemp = "平均溫度"
    override val timeOnCharger = "充電時間"
    override val sessionsTitle = "充放電紀錄"
    override val sessionCharge = "充電"
    override val sessionDischarge = "放電"
    override val noSessions = "此期間沒有完整的紀錄。"

    override val permTitle = "需要權限"
    override val permText = "若要測量應用程式耗電，請在「使用情況存取權」中允許 MoonSaver。資料只會留在您的手機上。"
    override val permButton = "允許存取"
    override val appsHint = "依螢幕使用時間與網路流量估算影響。點選應用程式即可停止它或限制其活動。"
    override val noData = "此期間沒有資料。"
    override fun appLine(screen: String, data: String) = "螢幕 $screen · 流量 $data"

    override val ecoTitle = "節能模式"
    override val ecoDesc = "降低亮度，螢幕 30 秒後關閉。關閉節能模式時會還原您的設定。"
    override val allowSettings = "允許修改系統設定"
    override val ecoOn = "開啟節能模式"
    override val ecoOff = "關閉並還原"
    override val protectionSection = "電池保護"
    override val chargeAlertTitle = "充電上限提醒"
    override fun chargeAlertDesc(th: Int) = "充到 $th% 時通知：不充太滿可減緩電池老化"
    override val tempAlertTitle = "過熱提醒"
    override fun tempAlertDesc(t: Int) = "超過 $t °C"
    override val quickSettings = "快速設定"
    override val qsSaver = "省電模式"
    override val qsSaverDesc = "限制背景活動"
    override val qsDark = "系統深色主題"
    override val qsDarkDesc = "在 OLED 螢幕上節省電力"
    override val qsWifi = "Wi-Fi"
    override val qsWifiDesc = "不在訊號範圍內時請關閉"
    override val qsBt = "藍牙"
    override val qsBtDesc = "不使用時請關閉"
    override val qsLocation = "定位"
    override val qsLocationDesc = "GPS 是最耗電的功能之一"
    override val qsAppOpt = "應用程式最佳化"
    override val qsAppOptDesc = "檢查哪些應用程式不受休眠限制"
    override val cleanTitle = "停止背景程序"
    override val cleanDesc = "關閉已安裝應用程式的閒置程序。必要時 Android 可能會重新啟動它們。"
    override val cleanNow = "立即清理"
    override val cleaning = "清理中…"
    override fun cleanResult(n: Int, mb: Long) = "已檢查 $n 個應用程式 · 釋放 $mb MB 記憶體"
    override val tipsTitle = "建議"
    override fun tipHot(t: String) = "電池溫度偏高（$t °C）：高溫是電池最大的敵人。"
    override fun tipUnplug(level: Int) = "請立即拔下：長時間停在 $level% 充電會加速電池老化。"
    override val tipLow = "請盡快充電：避免電量低於 20%。"
    override val tipBright = "螢幕亮度偏高：這是最主要的耗電來源。"
    override val tipRange = "延長壽命的最佳方式：保持在 20% 到 80% 之間。"
    override val tipSlowCharger = "夜間建議使用慢速充電器；快充會產生較多熱量。"
    override val tipDark = "深色桌布可降低 OLED 螢幕的耗電。"

    override val standbyTitle = "待機模式"
    override val standbyDesc = "在手機休眠時降低耗電：螢幕關閉時關閉背景應用程式，並使用勿擾模式避免螢幕被喚醒。"
    override val standbyEnable = "開啟待機模式"
    override val standbySchedule = "排程"
    override val standbyScheduleDesc = "關閉時：待機模式全天運作"
    override fun standbyHours(start: Int, end: Int) = "$start:00 至 $end:00"
    override val standbyStartLabel = "開始"
    override val standbyEndLabel = "結束"
    override val standbyClean = "關閉背景應用程式"
    override val standbyCleanDesc = "螢幕關閉時，每次記錄時執行"
    override val standbyDnd = "勿擾模式"
    override val standbyDndDesc = "只允許鬧鐘；通知不再喚醒螢幕"
    override val standbyDndGrant = "允許「勿擾」存取權"
    override val standbyActiveNow = "目前運作中"
    override val standbyInactiveNow = "等待排程時段"

    override val languageTitle = "語言"
    override val langSystem = "系統語言"
    override val infoSection = "顯示的資訊"
    override val infoSectionDesc = "選擇要在「電池」與「歷史」畫面上顯示的項目。"
    override val infoBatteryGroup = "電池畫面"
    override val infoHistoryGroup = "歷史畫面"
    override fun infoLabel(k: InfoKey) = when (k) {
        InfoKey.TIME_LEFT -> "剩餘使用時間／充滿時間"
        InfoKey.ANDROID_ESTIMATE -> "Android 充電估算"
        InfoKey.TEMPERATURE -> "溫度"
        InfoKey.VOLTAGE -> "電壓"
        InfoKey.CURRENT -> "即時電流"
        InfoKey.CURRENT_AVG -> "平均電流"
        InfoKey.POWER -> "功率"
        InfoKey.RATE -> "充放電速度 (%/h)"
        InfoKey.REMAINING -> "剩餘電量 (mAh)"
        InfoKey.ENERGY -> "剩餘能量 (Wh)"
        InfoKey.SOURCE -> "電源來源"
        InfoKey.CHARGER -> "充電器功率與充電類型"
        InfoKey.HEALTH_ANDROID -> "Android 健康狀態"
        InfoKey.TECHNOLOGY -> "電池類型"
        InfoKey.SESSION -> "目前的充放電階段"
        InfoKey.HEALTH_CARD -> "健康度、容量與循環次數"
        InfoKey.PROTECTION -> "保護功能摘要"
        InfoKey.CHART_LEVEL -> "電量曲線"
        InfoKey.CHART_TEMP -> "溫度曲線"
        InfoKey.CHART_CURRENT -> "電流曲線"
        InfoKey.CHART_VOLTAGE -> "電壓曲線"
        InfoKey.STATS -> "統計"
        InfoKey.SESSIONS -> "充放電紀錄"
    }
    override val samplingTitle = "記錄頻率"
    override val samplingDesc = "間隔越長越省電，但歷史紀錄較不精細。"
    override val designTitle = "原廠容量 (mAh)"
    override val designDesc = "用於計算健康度。若與手機規格不符，請自行修正。"

    override val updateTitle = "更新"
    override fun currentVersion(v: String) = "已安裝版本：$v"
    override val repoLabel = "GitHub 儲存庫（使用者/專案）"
    override val repoHint = "儲存庫必須公開，且含有附帶 MoonSaver.apk 的 Release。"
    override val checkUpdate = "檢查更新"
    override val checking = "檢查中…"
    override val upToDate = "MoonSaver 已是最新版本。"
    override fun newVersion(v: String) = "有新版本：$v"
    override val downloadInstall = "下載並安裝"
    override fun downloading(pct: Int) = "下載中… $pct%"
    override val allowInstall = "請允許 MoonSaver 安裝應用程式，然後再試一次。"
    override fun updateError(msg: String) = "錯誤：$msg"
    override val noRelease = "此儲存庫尚未發布 Release。"
    override val repoMissing = "請輸入 GitHub 儲存庫。"
    override val releaseNotes = "更新內容"

    override val liveTitle = "常駐模式與小工具"
    override val liveDesc = "關閉後 MoonSaver 仍保持運作，並在主畫面小工具、低調通知與狀態列中顯示充放電資訊。"
    override val liveEnable = "開啟常駐模式"
    override val liveEnableDesc = "極輕量服務：只在電池狀態變化時喚醒，螢幕關閉時暫停"
    override val liveRefreshTitle = "更新頻率（螢幕開啟時）"
    override val refreshEco = "省電"
    override val refreshBalanced = "平衡"
    override val refreshRealtime = "即時"
    override fun refreshDesc(mode: Int) = when (mode) {
        2 -> "每 5 秒：電流與功率非常精確，耗電最高。"
        1 -> "約每 30 秒，另加每次電池變化時。"
        else -> "只在電池變化時更新（百分比、接上電源）：幾乎不耗電。建議使用。"
    }
    override val liveStatusIcon = "在狀態列顯示百分比"
    override val liveStatusIconDesc = "以電量數字取代月亮圖示"
    override val liveItemsTitle = "顯示項目（小工具與通知）"
    override fun liveItemLabel(k: LiveItem) = when (k) {
        LiveItem.STATUS -> "狀態（充電中、使用電池、電源）"
        LiveItem.TIME -> "剩餘時間／充滿時間"
        LiveItem.TEMP -> "溫度"
        LiveItem.CURRENT -> "電流 (mA)"
        LiveItem.POWER -> "功率 (W)"
        LiveItem.RATE -> "速度 (%/h)"
        LiveItem.VOLTAGE -> "電壓 (V)"
    }
    override val tagLight = "輕量"
    override val tagCurrent = "需讀取電流"
    override val liveCostNote = "「需讀取電流」的項目只有在平衡或即時模式下才精確。在省電模式下，只會在電池變化時重新計算，幾乎不耗電。"
    override val livePresetEco = "套用最省電的設定"
    override val livePresetDone = "已套用省電設定：省電更新，顯示狀態、剩餘時間與溫度。"
    override val addWidget = "將小工具加到主畫面"
    override val widgetUnsupported = "您的桌面不支援直接加入：請長按主畫面 → 小工具 → MoonSaver。"
    override val liveBatteryOpt = "避免系統關閉 MoonSaver"
    override val liveBatteryOptDesc = "適用於小米、華為、三星等：將 MoonSaver 設為「不要最佳化」"
    override val liveChannel = "常駐模式"
    override val liveChannelDesc = "持續顯示電量，無聲音與震動"
    override val liveOnLine = "常駐模式：即時小工具與通知"

    override val watchTitle = "手機與手錶通知"
    override val watchDesc = "您的手錶（Garmin vívoactive 5 或其他）會透過配套 App 接收 MoonSaver 的通知。請選擇要傳送的事件："
    override val lowAlertTitle = "電量不足"
    override fun lowAlertDesc(th: Int) = "電量降到 $th% 時"
    override val plugAlertTitle = "接上與拔除電源"
    override val plugAlertDesc = "附上預估充電時間或剩餘使用時間"
    override val stepAlertTitle = "每 10% 提醒"
    override val stepAlertDesc = "每到一個整十（80%、70%…）快速通知一次"
    override val watchHowToTitle = "在 Garmin 手錶上啟用"
    override val watchHowTo =
        "1. 開啟 Garmin Connect → 選單 → 設定 → 通知 → 應用程式通知。\n2. 開啟 MoonSaver。\n3. 在手錶上：設定 → 連線 → 手機 → 通知 → 開啟。\n4. 點選下方的「傳送測試」。"
    override val watchLiveNote = "常駐模式的持續通知不會傳到手錶（Android 與 Garmin 會略過持續通知）；傳到手錶的是這些提醒。"
    override val watchDndWarning = "注意：Garmin Connect 會遵循手機的勿擾模式。若待機模式開啟勿擾，手錶在該時段內不會震動。"
    override val watchTest = "傳送測試"
    override val watchTestSent = "已傳送測試：幾秒內應會出現在手錶上。"
    override val watchBlocked = "MoonSaver 的通知已在 Android 設定中被封鎖。"
    override val openGarmin = "開啟 Garmin Connect"
    override val garminMissing = "此手機未安裝 Garmin Connect。"
    override val widgetHelp = "清單中找不到小工具？請在小工具中尋找「MoonSaver – 電池」或「MoonSaver 迷你」，必要時重新啟動手機（部分桌面只在重新啟動後更新清單）。"
    override fun notifLowTitle(level: Int) = "電量不足：$level%"
    override val notifLowText = "請接上充電器或開啟省電模式。"
    override fun notifPluggedTitle(level: Int, src: String) = "於 $level% 接上電源（$src）"
    override fun notifUnpluggedTitle(level: Int) = "於 $level% 拔除電源"
    override val notifChargeStarted = "充電中"
    override fun notifStepTitle(level: Int) = "電量 $level%"
    override val watchTestTitle = "MoonSaver · 測試"
    override fun watchTestText(level: Int, status: String) = "電量 $level% · $status"

    override val notifChannel = "電池提醒"
    override val notifChannelDesc = "充電上限與過熱"
    override fun notifChargeTitle(level: Int) = "電池電量 $level%"
    override val notifChargeText = "請拔下充電器，以維護電池健康。"
    override fun notifHotTitle(t: String) = "電池過熱：$t °C"
    override val notifHotText = "請取下保護殼，充電時避免日曬與大型遊戲。"
}
