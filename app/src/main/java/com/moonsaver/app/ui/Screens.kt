package com.moonsaver.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.moonsaver.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private fun f1(v: Float) = String.format(Locale.FRANCE, "%.1f", v)
private fun f2(v: Float) = String.format(Locale.FRANCE, "%.2f", v)

fun openSettings(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: SecurityException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

/* ================================================================== */
/*  Accueil : état en direct                                           */
/* ================================================================== */

@Composable
fun DashboardScreen(snap: BatterySnapshot) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val design = remember { BatteryInfo.designCapacity(ctx, prefs) }
    val estimate = BatteryInfo.timeEstimateMinutes(snap, prefs, design)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            BatteryGauge(snap.level, snap.isCharging, BatteryInfo.statusLabel(snap))
        }
        val estText = when {
            estimate == null -> "Estimation en cours…"
            snap.isCharging -> "Pleine dans ~${BatteryInfo.formatMinutes(estimate)}"
            else -> "Autonomie restante ~${BatteryInfo.formatMinutes(estimate)}"
        }
        Text(
            estText,
            Modifier.fillMaxWidth(),
            color = Moon,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleSmall,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                Icons.Rounded.Thermostat, "Température", "${f1(snap.temperatureC)} °C",
                tempColor(snap.temperatureC), Modifier.weight(1f)
            )
            StatTile(
                Icons.Rounded.ElectricBolt, "Tension", "${f2(snap.voltageMv / 1000f)} V",
                Lavender, Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                Icons.Rounded.Speed, if (snap.isCharging) "Courant entrant" else "Courant consommé",
                if (snap.currentMa == 0) "—" else "${abs(snap.currentMa)} mA",
                if (snap.isCharging) Mint else Amber, Modifier.weight(1f)
            )
            StatTile(
                Icons.Rounded.Power, "Puissance",
                if (snap.currentMa == 0) "—" else "${f2(snap.powerW)} W",
                Sky, Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                Icons.Rounded.Favorite, "État Android", BatteryInfo.healthLabel(snap.health),
                Coral, Modifier.weight(1f)
            )
            StatTile(
                Icons.Rounded.Science, "Technologie", snap.technology,
                Moon, Modifier.weight(1f)
            )
        }

        HealthCard(prefs, design)
        ProtectionSummary(prefs, snap)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HealthCard(prefs: Prefs, design: Int) {
    val health = BatteryInfo.healthPercent(prefs, design)
    val est = prefs.estimatedCapacityMah
    val cycles = prefs.cumulativeDischarge / 100f
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.HealthAndSafety, null, tint = Mint)
            Spacer(Modifier.width(8.dp))
            SectionTitle("Santé de la batterie", Modifier.weight(1f))
            Text(
                health?.let { "$it %" } ?: "—",
                color = health?.let { if (it >= 80) Mint else if (it >= 60) Amber else Coral } ?: TextDim,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        GradientBar((health ?: 0) / 100f, if ((health ?: 100) >= 80) Mint else Amber)
        Text(
            buildString {
                append("Capacité mesurée : ")
                append(if (est > 0f) "${est.roundToInt()} mAh" else "en cours de mesure")
                append("\nCapacité d'origine : ")
                append(if (design > 0) "$design mAh" else "inconnue (à saisir dans Optimiser)")
                append("\nCycles estimés depuis l'installation : ${f1(cycles)}")
            },
            color = TextDim,
            style = MaterialTheme.typography.bodySmall,
        )
        if (health == null) {
            Text(
                "La mesure s'affine automatiquement au fil des charges et décharges.",
                color = TextDim, style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ProtectionSummary(prefs: Prefs, snap: BatterySnapshot) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.NotificationsActive, null, tint = Lavender)
            Spacer(Modifier.width(8.dp))
            SectionTitle("Protection active")
        }
        val lines = buildList {
            add(
                if (prefs.chargeAlertEnabled) "• Alerte de fin de charge à ${prefs.chargeThreshold} %"
                else "• Alerte de fin de charge désactivée"
            )
            add(
                if (prefs.tempAlertEnabled) "• Alerte de surchauffe au-delà de ${prefs.tempThreshold} °C"
                else "• Alerte de surchauffe désactivée"
            )
            add("• Relevé discret toutes les 15 min, sans service permanent")
            if (snap.isPlugged && snap.level >= prefs.chargeThreshold) {
                add("→ Vous pouvez débrancher le chargeur maintenant.")
            }
        }
        lines.forEach { Text(it, color = TextDim, style = MaterialTheme.typography.bodySmall) }
    }
}

/* ================================================================== */
/*  Historique                                                         */
/* ================================================================== */

@Composable
fun HistoryScreen() {
    val ctx = LocalContext.current
    var period by rememberSaveable { mutableIntStateOf(0) }
    val days = when (period) { 0 -> 1; 1 -> 7; else -> 30 }
    val now = remember(period) { System.currentTimeMillis() }
    val start = now - days * 86_400_000L
    val samples by produceState(emptyList<Sample>(), period) {
        value = withContext(Dispatchers.IO) { BatteryHistory.load(ctx, start) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SegmentedSelector(listOf("24 h", "7 jours", "30 jours"), period, { period = it }, Modifier.fillMaxWidth())

        if (samples.size < 2) {
            GlassCard {
                SectionTitle("Collecte en cours")
                Text(
                    "MoonSaver enregistre un relevé toutes les 15 minutes environ. " +
                        "Les courbes apparaîtront après quelques relevés.",
                    color = TextDim, style = MaterialTheme.typography.bodyMedium,
                )
            }
            return@Column
        }

        val spans = remember(samples) { chargingSpans(samples) }

        GlassCard {
            SectionTitle("Niveau de charge")
            LineChart(
                points = samples.map { it.t to it.level.toFloat() },
                startT = start, endT = now, minY = 0f, maxY = 100f,
                color = Moon, unit = "%",
                chargingSpans = spans,
                modifier = Modifier.fillMaxWidth().height(190.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(Mint.copy(alpha = 0.4f)))
                Spacer(Modifier.width(6.dp))
                Text("Périodes sur chargeur", color = TextDim, style = MaterialTheme.typography.labelSmall)
            }
        }

        val temps = samples.map { it.tempC }
        GlassCard {
            SectionTitle("Température")
            LineChart(
                points = samples.map { it.t to it.tempC },
                startT = start, endT = now,
                minY = floor(((temps.minOrNull() ?: 20f) - 2f) / 5f) * 5f,
                maxY = ceil(((temps.maxOrNull() ?: 40f) + 2f) / 5f) * 5f,
                color = Amber, unit = "°",
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
        }

        val stats = remember(samples) { historyStats(samples) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                Icons.Rounded.TrendingDown, "Décharge moy.",
                stats.dischargePerHour?.let { "${f1(it)} %/h" } ?: "—",
                Amber, Modifier.weight(1f)
            )
            StatTile(
                Icons.Rounded.BatteryChargingFull, "Recharges",
                "${spans.size}", Mint, Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                Icons.Rounded.Thermostat, "Temp. max",
                "${f1(temps.maxOrNull() ?: 0f)} °C",
                tempColor(temps.maxOrNull() ?: 0f), Modifier.weight(1f)
            )
            StatTile(
                Icons.Rounded.Timer, "Temps sur chargeur",
                BatteryInfo.formatMinutes((spans.sumOf { it.second - it.first } / 60_000L).toInt()),
                Sky, Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

private fun chargingSpans(samples: List<Sample>): List<Pair<Long, Long>> {
    val spans = mutableListOf<Pair<Long, Long>>()
    var spanStart = -1L
    var lastT = -1L
    samples.forEach { s ->
        if (s.plugged) {
            if (spanStart < 0 || s.t - lastT > 3_600_000L) {
                if (spanStart >= 0) spans.add(spanStart to lastT)
                spanStart = s.t
            }
        } else if (spanStart >= 0) {
            spans.add(spanStart to s.t)
            spanStart = -1
        }
        lastT = s.t
    }
    if (spanStart >= 0) spans.add(spanStart to lastT)
    return spans
}

private data class HistoryStats(val dischargePerHour: Float?)

private fun historyStats(samples: List<Sample>): HistoryStats {
    var dropped = 0f
    var hours = 0f
    for (k in 1 until samples.size) {
        val a = samples[k - 1]
        val b = samples[k]
        val dt = (b.t - a.t) / 3_600_000f
        if (!a.plugged && !b.plugged && dt in 0.01f..2f && b.level <= a.level) {
            dropped += (a.level - b.level)
            hours += dt
        }
    }
    return HistoryStats(if (hours >= 0.5f) dropped / hours else null)
}

/* ================================================================== */
/*  Applications                                                       */
/* ================================================================== */

@Composable
fun AppsScreen() {
    val ctx = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val granted = remember(refresh) { AppUsage.hasAccess(ctx) }
    var period by rememberSaveable { mutableIntStateOf(0) }
    val days = if (period == 0) 1 else 7

    val apps by produceState<List<AppUsageInfo>?>(null, granted, period) {
        value = null
        value = if (granted) withContext(Dispatchers.IO) { AppUsage.load(ctx, days) } else emptyList()
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!granted) {
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, null, tint = Amber)
                        Spacer(Modifier.width(8.dp))
                        SectionTitle("Autorisation nécessaire")
                    }
                    Text(
                        "Pour mesurer la consommation des applications, autorisez MoonSaver " +
                            "dans « Accès aux données d'utilisation ». Les données restent sur votre téléphone.",
                        color = TextDim, style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = { openSettings(ctx, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Moon, contentColor = Night),
                    ) { Text("Autoriser l'accès") }
                }
            }
            return@LazyColumn
        }

        item {
            SegmentedSelector(listOf("24 h", "7 jours"), period, { period = it }, Modifier.fillMaxWidth())
        }
        item {
            Text(
                "Impact estimé d'après le temps d'écran et les données réseau. " +
                    "Touchez une application pour la forcer à s'arrêter ou limiter son activité.",
                color = TextDim, style = MaterialTheme.typography.bodySmall,
            )
        }

        val list = apps
        when {
            list == null -> item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Moon)
                }
            }
            list.isEmpty() -> item {
                GlassCard { Text("Aucune donnée pour cette période.", color = TextDim) }
            }
            else -> items(list, key = { it.packageName }) { app ->
                AppRow(app) {
                    openSettings(
                        ctx,
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))
                    )
                }
            }
        }
    }
}

@Composable
private fun AppRow(app: AppUsageInfo, onClick: () -> Unit) {
    val pct = (app.share * 100).roundToInt()
    val color = when {
        pct >= 20 -> Coral
        pct >= 8 -> Amber
        else -> Mint
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBottom)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            Image(app.icon, null, Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)))
        } else {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(CardTop))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    app.label, Modifier.weight(1f), color = TextMain,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text("$pct %", color = color, fontWeight = FontWeight.Bold)
            }
            GradientBar(app.share, color, height = 6.dp)
            Text(
                "Écran ${BatteryInfo.formatMinutes((app.foregroundMs / 60_000L).toInt())} · " +
                    "Données ${formatBytes(app.dataBytes)}",
                color = TextDim, style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

private fun formatBytes(b: Long): String = when {
    b >= 1L shl 30 -> String.format(Locale.FRANCE, "%.1f Go", b / (1024f * 1024f * 1024f))
    b >= 1L shl 20 -> String.format(Locale.FRANCE, "%.0f Mo", b / (1024f * 1024f))
    b >= 1L shl 10 -> String.format(Locale.FRANCE, "%.0f Ko", b / 1024f)
    else -> "$b o"
}

/* ================================================================== */
/*  Optimiser                                                          */
/* ================================================================== */

@Composable
fun OptimizeScreen(snap: BatterySnapshot) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val canWrite = remember(refresh) { EcoMode.canWrite(ctx) }
    var ecoActive by remember(refresh) { mutableStateOf(prefs.ecoActive) }
    var chargeAlert by remember { mutableStateOf(prefs.chargeAlertEnabled) }
    var threshold by remember { mutableFloatStateOf(prefs.chargeThreshold.toFloat()) }
    var tempAlert by remember { mutableStateOf(prefs.tempAlertEnabled) }
    var designText by remember {
        mutableStateOf(BatteryInfo.designCapacity(ctx, prefs).takeIf { it > 0 }?.toString() ?: "")
    }
    var cleanMsg by remember { mutableStateOf<String?>(null) }
    var cleaning by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // --- Mode Éco
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Eco, null, tint = Mint, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    SectionTitle("Mode Éco")
                    Text(
                        "Luminosité réduite et écran qui s'éteint après 30 s. Vos réglages sont restaurés à la désactivation.",
                        color = TextDim, style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (!canWrite) {
                OutlinedButton(onClick = {
                    openSettings(
                        ctx,
                        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                    )
                }) { Text("Autoriser la modification des paramètres", color = Moon) }
            } else {
                Button(
                    onClick = {
                        if (ecoActive) EcoMode.disable(ctx) else EcoMode.enable(ctx)
                        ecoActive = prefs.ecoActive
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ecoActive) CardTop else Mint,
                        contentColor = if (ecoActive) TextMain else Night,
                    ),
                ) { Text(if (ecoActive) "Désactiver et restaurer" else "Activer le Mode Éco") }
            }
        }

        // --- Protection
        GlassCard {
            SectionTitle("Protection de la batterie")
            SwitchRow(
                "Alerte de fin de charge",
                "Notification à ${threshold.roundToInt()} % : charger moins haut ralentit l'usure",
                chargeAlert,
            ) { chargeAlert = it; prefs.chargeAlertEnabled = it }
            if (chargeAlert) {
                Slider(
                    value = threshold,
                    onValueChange = { threshold = it },
                    onValueChangeFinished = {
                        prefs.chargeThreshold = threshold.roundToInt()
                        prefs.chargeAlertSent = false
                    },
                    valueRange = 60f..100f,
                    steps = 7,
                    colors = SliderDefaults.colors(thumbColor = Mint, activeTrackColor = Mint),
                )
            }
            SwitchRow(
                "Alerte de surchauffe",
                "Au-delà de ${prefs.tempThreshold} °C",
                tempAlert,
            ) { tempAlert = it; prefs.tempAlertEnabled = it }
        }

        // --- Réglages rapides
        GlassCard {
            SectionTitle("Réglages rapides")
            ActionRow(Icons.Rounded.BatterySaver, "Économiseur de batterie", "Limite l'activité en arrière-plan", Mint) {
                openSettings(ctx, Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
            }
            ActionRow(Icons.Rounded.DarkMode, "Thème sombre du système", "Économise l'énergie sur écran OLED", Lavender) {
                openSettings(ctx, Intent(Settings.ACTION_DISPLAY_SETTINGS))
            }
            ActionRow(Icons.Rounded.Wifi, "Wi-Fi", "Coupez-le si vous êtes hors de portée", Sky) {
                openSettings(
                    ctx,
                    if (Build.VERSION.SDK_INT >= 29) Intent(Settings.Panel.ACTION_WIFI)
                    else Intent(Settings.ACTION_WIFI_SETTINGS)
                )
            }
            ActionRow(Icons.Rounded.Bluetooth, "Bluetooth", "Désactivez-le quand il ne sert pas", Moon) {
                openSettings(ctx, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            }
            ActionRow(Icons.Rounded.LocationOn, "Localisation", "Le GPS est l'un des plus gros consommateurs", Amber) {
                openSettings(ctx, Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            ActionRow(Icons.Rounded.Bedtime, "Optimisation des applis", "Vérifiez les applis exemptées de mise en veille", Coral) {
                openSettings(ctx, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }

        // --- Nettoyage
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CleaningServices, null, tint = Sky)
                Spacer(Modifier.width(8.dp))
                SectionTitle("Arrêter les processus en arrière-plan")
            }
            Text(
                "Ferme les processus inactifs des applications installées. Android peut les relancer s'ils sont nécessaires.",
                color = TextDim, style = MaterialTheme.typography.bodySmall,
            )
            Button(
                onClick = {
                    cleaning = true
                    scope.launch {
                        cleanMsg = withContext(Dispatchers.IO) { Cleaner.clean(ctx) }
                        cleaning = false
                    }
                },
                enabled = !cleaning,
                colors = ButtonDefaults.buttonColors(containerColor = Sky, contentColor = Night),
            ) { Text(if (cleaning) "Nettoyage…" else "Nettoyer maintenant") }
            cleanMsg?.let { Text(it, color = Mint, style = MaterialTheme.typography.bodySmall) }
        }

        // --- Capacité d'origine
        GlassCard {
            SectionTitle("Capacité d'origine")
            Text(
                "Utilisée pour calculer la santé. Corrigez-la si elle diffère de la fiche technique de votre téléphone.",
                color = TextDim, style = MaterialTheme.typography.bodySmall,
            )
            OutlinedTextField(
                value = designText,
                onValueChange = {
                    designText = it.filter(Char::isDigit).take(5)
                    prefs.designCapacityMah = designText.toIntOrNull() ?: 0
                },
                label = { Text("mAh") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // --- Conseils personnalisés
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lightbulb, null, tint = Amber)
                Spacer(Modifier.width(8.dp))
                SectionTitle("Conseils")
            }
            tips(ctx, snap, prefs).forEach {
                Text("• $it", color = TextDim, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private fun tips(ctx: Context, s: BatterySnapshot, p: Prefs): List<String> = buildList {
    if (s.temperatureC >= 38f) add("La batterie est chaude (${f1(s.temperatureC)} °C) : la chaleur est sa pire ennemie.")
    if (s.isPlugged && s.level >= p.chargeThreshold) add("Débranchez maintenant : rester à ${s.level} % sur le chargeur use la batterie.")
    if (!s.isPlugged && s.level <= 20) add("Rechargez bientôt : évitez de descendre sous 20 %.")
    if (EcoMode.brightnessHigh(ctx)) add("Votre luminosité est élevée : c'est le premier poste de consommation.")
    add("Idéal pour la longévité : rester entre 20 % et 80 %.")
    add("Préférez un chargeur lent la nuit ; la charge rapide chauffe davantage.")
    add("Un fond d'écran sombre réduit la consommation sur écran OLED.")
}
