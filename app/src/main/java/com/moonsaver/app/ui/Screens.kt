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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.moonsaver.app.data.*
import com.moonsaver.app.i18n.LocalStrings
import com.moonsaver.app.i18n.S
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

fun openSettings(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: SecurityException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

private class Tile(val icon: ImageVector, val label: String, val value: String, val color: Color)

private fun signed(v: Float, s: S): String = (if (v > 0f) "+" else "") + s.n1(v)

/** Affiche des tuiles deux par deux. */
@Composable
private fun TileGrid(tiles: List<Tile>) {
    tiles.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { t -> StatTile(t.icon, t.label, t.value, t.color, Modifier.weight(1f)) }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

/* ================================================================== */
/*  Accueil : état en direct                                           */
/* ================================================================== */

@Composable
fun DashboardScreen(snap: BatterySnapshot) {
    val ctx = LocalContext.current
    val s = LocalStrings.current
    val prefs = remember { Prefs(ctx) }
    val design = remember { BatteryInfo.designCapacity(ctx, prefs) }
    val shown = remember { InfoKey.entries.filter { prefs.isShown(it) }.toSet() }
    fun on(k: InfoKey) = k in shown

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            BatteryGauge(snap.level, snap.isCharging, BatteryInfo.statusLabel(snap, s))
        }
        if (on(InfoKey.TIME_LEFT)) {
            val estimate = BatteryInfo.timeEstimateMinutes(snap, prefs, design)
            Text(
                when {
                    estimate == null -> s.estimating
                    snap.isCharging -> s.fullIn(s.duration(estimate))
                    else -> s.timeLeft(s.duration(estimate))
                },
                Modifier.fillMaxWidth(),
                color = Moon,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
            )
        }

        val dash = "—"
        val tiles = buildList {
            if (on(InfoKey.TEMPERATURE)) add(
                Tile(Icons.Rounded.Thermostat, s.temperature, "${s.n1(snap.temperatureC)} °C", tempColor(snap.temperatureC))
            )
            if (on(InfoKey.VOLTAGE)) add(
                Tile(Icons.Rounded.ElectricBolt, s.voltage, "${s.n2(snap.voltageMv / 1000f)} V", Lavender)
            )
            if (on(InfoKey.CURRENT)) add(
                Tile(
                    Icons.Rounded.Speed, if (snap.isCharging) s.currentIn else s.currentOut,
                    if (snap.currentMa == 0) dash else "${abs(snap.currentMa)} mA",
                    if (snap.isCharging) Mint else Amber,
                )
            )
            if (on(InfoKey.CURRENT_AVG)) add(
                Tile(
                    Icons.Rounded.Equalizer, s.currentAvg,
                    if (snap.currentAvgMa == 0) dash else "${abs(snap.currentAvgMa)} mA", Amber,
                )
            )
            if (on(InfoKey.POWER)) add(
                Tile(Icons.Rounded.Power, s.power, if (snap.currentMa == 0) dash else "${s.n2(snap.powerW)} W", Sky)
            )
            if (on(InfoKey.RATE)) add(
                Tile(
                    if (snap.isCharging) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown, s.rate,
                    BatteryInfo.ratePerHour(snap, prefs, design)?.let { "${signed(it, s)} %/h" } ?: dash,
                    if (snap.isCharging) Mint else Amber,
                )
            )
            if (on(InfoKey.REMAINING)) add(
                Tile(
                    Icons.Rounded.BatteryStd, s.remaining,
                    if (snap.chargeCounterMah > 0) "${snap.chargeCounterMah} mAh" else dash, Moon,
                )
            )
            if (on(InfoKey.ENERGY)) add(
                Tile(Icons.Rounded.FlashOn, s.energy, BatteryInfo.energyWh(snap)?.let { "${s.n2(it)} Wh" } ?: dash, Lavender)
            )
            if (on(InfoKey.SOURCE)) add(
                Tile(Icons.Rounded.Cable, s.source, BatteryInfo.sourceLabel(snap.plugged, s), Sky)
            )
            if (on(InfoKey.CHARGER)) {
                val w = if (snap.chargerMaxW > 0f) snap.chargerMaxW else if (snap.isCharging) snap.powerW else 0f
                add(
                    Tile(
                        Icons.Rounded.ChargingStation, s.charger,
                        if (!snap.isPlugged || w <= 0f) dash
                        else "${s.n1(w)} W · ${BatteryInfo.chargeTypeLabel(w, s)}",
                        Mint,
                    )
                )
            }
            if (on(InfoKey.ANDROID_ESTIMATE)) add(
                Tile(
                    Icons.Rounded.Android, s.androidEstimate,
                    if (snap.androidChargeMin > 0) s.duration(snap.androidChargeMin) else dash, Mint,
                )
            )
            if (on(InfoKey.HEALTH_ANDROID)) add(
                Tile(Icons.Rounded.Favorite, s.androidHealth, BatteryInfo.healthLabel(snap.health, s), Coral)
            )
            if (on(InfoKey.TECHNOLOGY)) add(Tile(Icons.Rounded.Science, s.technology, snap.technology, Moon))
        }
        TileGrid(tiles)

        if (on(InfoKey.SESSION)) CurrentSessionCard(snap, s)
        if (on(InfoKey.HEALTH_CARD)) HealthCard(prefs, design, s)
        if (on(InfoKey.PROTECTION)) ProtectionSummary(prefs, snap, s)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CurrentSessionCard(snap: BatterySnapshot, s: S) {
    val ctx = LocalContext.current
    val minuteKey = snap.timestamp / 60_000L
    val start by produceState<Sample?>(null, snap.isPlugged, minuteKey) {
        value = withContext(Dispatchers.IO) {
            val samples = BatteryHistory.load(ctx, System.currentTimeMillis() - 7 * 86_400_000L)
            var first: Sample? = null
            for (k in samples.indices.reversed()) {
                if (samples[k].plugged == snap.isPlugged) first = samples[k] else break
            }
            first
        }
    }
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (snap.isPlugged) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd, null,
                tint = if (snap.isPlugged) Mint else Amber,
            )
            Spacer(Modifier.width(8.dp))
            SectionTitle(if (snap.isPlugged) s.sessionNowCharging else s.sessionNowDischarging)
        }
        val st = start
        if (st == null) {
            Text(s.sessionWaiting, color = TextDim, style = MaterialTheme.typography.bodySmall)
        } else {
            val minutes = ((snap.timestamp - st.t) / 60_000L).toInt().coerceAtLeast(0)
            val delta = snap.level - st.level
            val mah = if (snap.chargeCounterMah > 0 && st.counterMah > 0) snap.chargeCounterMah - st.counterMah else null
            val speed = if (minutes >= 10) delta / (minutes / 60f) else null
            val tiles = listOf(
                Tile(Icons.Rounded.Timer, s.sessionDuration, s.duration(minutes), Sky),
                Tile(Icons.Rounded.SwapVert, s.sessionChange, "${st.level} → ${snap.level} %", Moon),
                Tile(
                    Icons.Rounded.BatteryStd, s.sessionAmount,
                    mah?.let { (if (it > 0) "+" else "") + "$it mAh" } ?: "${if (delta > 0) "+" else ""}$delta %", Lavender,
                ),
                Tile(Icons.Rounded.Speed, s.sessionSpeed, speed?.let { "${signed(it, s)} %/h" } ?: "—", Mint),
            )
            TileGrid(tiles)
        }
    }
}

@Composable
private fun HealthCard(prefs: Prefs, design: Int, s: S) {
    val health = BatteryInfo.healthPercent(prefs, design)
    val est = prefs.estimatedCapacityMah
    val cycles = prefs.cumulativeDischarge / 100f
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.HealthAndSafety, null, tint = Mint)
            Spacer(Modifier.width(8.dp))
            SectionTitle(s.healthTitle, Modifier.weight(1f))
            Text(
                health?.let { "$it %" } ?: "—",
                color = health?.let { if (it >= 80) Mint else if (it >= 60) Amber else Coral } ?: TextDim,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        GradientBar((health ?: 0) / 100f, if ((health ?: 100) >= 80) Mint else Amber)
        Text(
            "${s.capacityMeasured} : ${if (est > 0f) "${est.roundToInt()} mAh" else s.measuring}\n" +
                "${s.capacityDesign} : ${if (design > 0) "$design mAh" else s.designUnknown}\n" +
                "${s.cyclesSinceInstall} : ${s.n1(cycles)}",
            color = TextDim,
            style = MaterialTheme.typography.bodySmall,
        )
        if (health == null) Text(s.healthHint, color = TextDim, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ProtectionSummary(prefs: Prefs, snap: BatterySnapshot, s: S) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.NotificationsActive, null, tint = Lavender)
            Spacer(Modifier.width(8.dp))
            SectionTitle(s.protectionTitle)
        }
        val lines = buildList {
            add("• " + if (prefs.chargeAlertEnabled) s.chargeAlertAt(prefs.chargeThreshold) else s.chargeAlertOff)
            add("• " + if (prefs.tempAlertEnabled) s.tempAlertAbove(prefs.tempThreshold) else s.tempAlertOff)
            add("• " + s.discreetSampling(prefs.sampleInterval))
            if (prefs.standbyEnabled) add("• " + s.standbyOnLine)
            if (prefs.liveMode) add("• " + s.liveOnLine)
            if (snap.isPlugged && snap.level >= prefs.chargeThreshold) add(s.unplugNow)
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
    val s = LocalStrings.current
    val prefs = remember { Prefs(ctx) }
    val shown = remember { InfoKey.entries.filter { prefs.isShown(it) }.toSet() }
    fun on(k: InfoKey) = k in shown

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
        SegmentedSelector(listOf(s.p24h, s.p7d, s.p30d), period, { period = it }, Modifier.fillMaxWidth())

        if (samples.size < 2) {
            GlassCard {
                SectionTitle(s.collectingTitle)
                Text(s.collectingText(prefs.sampleInterval), color = TextDim, style = MaterialTheme.typography.bodyMedium)
            }
            return@Column
        }

        val spans = remember(samples) { chargingSpans(samples) }
        val sessions = remember(samples) { BatteryHistory.sessions(samples) }

        if (on(InfoKey.CHART_LEVEL)) GlassCard {
            SectionTitle(s.chartLevel)
            LineChart(
                points = samples.map { it.t to it.level.toFloat() },
                startT = start, endT = now, minY = 0f, maxY = 100f,
                color = Moon, unit = "", chargingSpans = spans,
                modifier = Modifier.fillMaxWidth().height(190.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(Mint.copy(alpha = 0.4f)))
                Spacer(Modifier.width(6.dp))
                Text(s.chargerPeriods, color = TextDim, style = MaterialTheme.typography.labelSmall)
            }
        }

        val temps = samples.map { it.tempC }
        if (on(InfoKey.CHART_TEMP)) GlassCard {
            SectionTitle(s.chartTemp)
            LineChart(
                points = samples.map { it.t to it.tempC },
                startT = start, endT = now,
                minY = floor(((temps.minOrNull() ?: 20f) - 2f) / 5f) * 5f,
                maxY = ceil(((temps.maxOrNull() ?: 40f) + 2f) / 5f) * 5f,
                color = Amber, unit = "",
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
        }

        val currents = samples.filter { it.currentMa != 0 }
        if (on(InfoKey.CHART_CURRENT) && currents.size >= 2) GlassCard {
            SectionTitle(s.chartCurrent)
            val lo = minOf(0, currents.minOf { it.currentMa })
            val hi = maxOf(0, currents.maxOf { it.currentMa })
            LineChart(
                points = currents.map { it.t to it.currentMa.toFloat() },
                startT = start, endT = now,
                minY = floor(lo / 500f) * 500f,
                maxY = ceil(hi / 500f) * 500f + if (hi == lo) 500f else 0f,
                color = Mint, unit = "", chargingSpans = spans,
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
        }

        val volts = samples.filter { it.voltageMv > 0 }
        if (on(InfoKey.CHART_VOLTAGE) && volts.size >= 2) GlassCard {
            SectionTitle(s.chartVoltage)
            val lo = volts.minOf { it.voltageMv } / 1000f
            val hi = volts.maxOf { it.voltageMv } / 1000f
            LineChart(
                points = volts.map { it.t to it.voltageMv / 1000f },
                startT = start, endT = now,
                minY = floor(lo * 10f - 1f) / 10f,
                maxY = ceil(hi * 10f + 1f) / 10f,
                color = Lavender, unit = "", decimals = 2,
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
        }

        if (on(InfoKey.STATS)) {
            val st = remember(samples) { historyStats(samples) }
            val chargeSessions = sessions.filter { it.charging }
            SectionTitle(s.statsTitle)
            TileGrid(
                listOf(
                    Tile(Icons.AutoMirrored.Rounded.TrendingDown, s.avgDischarge, st.dischargePerHour?.let { "${s.n1(it)} %/h" } ?: "—", Amber),
                    Tile(Icons.AutoMirrored.Rounded.TrendingUp, s.avgChargeSpeed, st.chargePerHour?.let { "${s.n1(it)} %/h" } ?: "—", Mint),
                    Tile(Icons.Rounded.BatteryChargingFull, s.recharges, "${chargeSessions.size}", Mint),
                    Tile(Icons.Rounded.Timer, s.timeOnCharger, s.duration(chargeSessions.sumOf { it.durationMin }), Sky),
                    Tile(
                        Icons.Rounded.Thermostat, s.maxTemp, "${s.n1(temps.maxOrNull() ?: 0f)} °C",
                        tempColor(temps.maxOrNull() ?: 0f),
                    ),
                    Tile(Icons.Rounded.DeviceThermostat, s.avgTemp, "${s.n1(temps.average().toFloat())} °C", Sky),
                )
            )
        }

        if (on(InfoKey.SESSIONS)) GlassCard {
            SectionTitle(s.sessionsTitle)
            val list = sessions.filter { it.durationMin >= 5 }.reversed().take(30)
            if (list.isEmpty()) Text(s.noSessions, color = TextDim, style = MaterialTheme.typography.bodySmall)
            val fmt = remember(s) { SimpleDateFormat("dd/MM HH:mm", s.locale) }
            list.forEach { SessionRow(it, s, fmt) }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SessionRow(x: Session, s: S, fmt: SimpleDateFormat) {
    val color = if (x.charging) Mint else Amber
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (x.charging) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown, null,
                tint = color, modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row {
                Text(
                    if (x.charging) s.sessionCharge else s.sessionDischarge,
                    color = TextMain, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f),
                )
                Text(fmt.format(Date(x.start)), color = TextDim, style = MaterialTheme.typography.labelSmall)
            }
            val parts = buildList {
                add("${x.startLevel} → ${x.endLevel} % (${if (x.deltaLevel > 0) "+" else ""}${x.deltaLevel} %)")
                add(s.duration(x.durationMin))
                x.deltaMah?.let { add((if (it > 0) "+" else "") + "$it mAh") }
                x.ratePerHour?.let { add("${signed(it, s)} %/h") }
                add("max ${s.n1(x.maxTemp)} °C")
            }
            Text(parts.joinToString(" · "), color = TextDim, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun chargingSpans(samples: List<Sample>): List<Pair<Long, Long>> {
    val spans = mutableListOf<Pair<Long, Long>>()
    var spanStart = -1L
    var lastT = -1L
    samples.forEach { x ->
        if (x.plugged) {
            if (spanStart < 0 || x.t - lastT > 3_600_000L) {
                if (spanStart >= 0) spans.add(spanStart to lastT)
                spanStart = x.t
            }
        } else if (spanStart >= 0) {
            spans.add(spanStart to x.t)
            spanStart = -1L
        }
        lastT = x.t
    }
    if (spanStart >= 0) spans.add(spanStart to lastT)
    return spans
}

private class HistoryStats(val dischargePerHour: Float?, val chargePerHour: Float?)

private fun historyStats(samples: List<Sample>): HistoryStats {
    var dropped = 0f
    var dHours = 0f
    var gained = 0f
    var cHours = 0f
    for (k in 1 until samples.size) {
        val a = samples[k - 1]
        val b = samples[k]
        val dt = (b.t - a.t) / 3_600_000f
        if (dt !in 0.01f..2f) continue
        if (!a.plugged && !b.plugged && b.level <= a.level) {
            dropped += (a.level - b.level); dHours += dt
        } else if (a.plugged && b.plugged && b.level > a.level) {
            gained += (b.level - a.level); cHours += dt
        }
    }
    return HistoryStats(
        if (dHours >= 0.5f) dropped / dHours else null,
        if (cHours >= 0.2f) gained / cHours else null,
    )
}

/* ================================================================== */
/*  Applications                                                       */
/* ================================================================== */

@Composable
fun AppsScreen() {
    val ctx = LocalContext.current
    val s = LocalStrings.current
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
                        SectionTitle(s.permTitle)
                    }
                    Text(s.permText, color = TextDim, style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = { openSettings(ctx, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Moon, contentColor = Night),
                    ) { Text(s.permButton) }
                }
            }
            return@LazyColumn
        }

        item { SegmentedSelector(listOf(s.p24h, s.p7d), period, { period = it }, Modifier.fillMaxWidth()) }
        item { Text(s.appsHint, color = TextDim, style = MaterialTheme.typography.bodySmall) }

        val list = apps
        when {
            list == null -> item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Moon)
                }
            }
            list.isEmpty() -> item { GlassCard { Text(s.noData, color = TextDim) } }
            else -> items(list, key = { it.packageName }) { app ->
                AppRow(app, s) {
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
private fun AppRow(app: AppUsageInfo, s: S, onClick: () -> Unit) {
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
        val icon = app.icon
        if (icon != null) {
            Image(icon, null, Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)))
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
                s.appLine(s.duration((app.foregroundMs / 60_000L).toInt()), s.bytes(app.dataBytes)),
                color = TextDim, style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

/* ================================================================== */
/*  Optimiser                                                          */
/* ================================================================== */

@Composable
fun OptimizeScreen(snap: BatterySnapshot) {
    val ctx = LocalContext.current
    val s = LocalStrings.current
    val prefs = remember { Prefs(ctx) }
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val canWrite = remember(refresh) { EcoMode.canWrite(ctx) }
    var ecoActive by remember(refresh) { mutableStateOf(prefs.ecoActive) }
    var chargeAlert by remember { mutableStateOf(prefs.chargeAlertEnabled) }
    var threshold by remember { mutableFloatStateOf(prefs.chargeThreshold.toFloat()) }
    var tempAlert by remember { mutableStateOf(prefs.tempAlertEnabled) }
    var cleanMsg by remember { mutableStateOf<String?>(null) }
    var cleaning by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StandbyCard(refresh)

        // --- Mode Éco
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Eco, null, tint = Mint, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    SectionTitle(s.ecoTitle)
                    Text(s.ecoDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (!canWrite) {
                OutlinedButton(onClick = {
                    openSettings(
                        ctx,
                        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                    )
                }) { Text(s.allowSettings, color = Moon) }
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
                ) { Text(if (ecoActive) s.ecoOff else s.ecoOn) }
            }
        }

        // --- Protection
        GlassCard {
            SectionTitle(s.protectionSection)
            SwitchRow(s.chargeAlertTitle, s.chargeAlertDesc(threshold.roundToInt()), chargeAlert) {
                chargeAlert = it; prefs.chargeAlertEnabled = it
            }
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
            SwitchRow(s.tempAlertTitle, s.tempAlertDesc(prefs.tempThreshold), tempAlert) {
                tempAlert = it; prefs.tempAlertEnabled = it
            }
        }

        // --- Réglages rapides
        GlassCard {
            SectionTitle(s.quickSettings)
            ActionRow(Icons.Rounded.BatterySaver, s.qsSaver, s.qsSaverDesc, Mint) {
                openSettings(ctx, Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
            }
            ActionRow(Icons.Rounded.DarkMode, s.qsDark, s.qsDarkDesc, Lavender) {
                openSettings(ctx, Intent(Settings.ACTION_DISPLAY_SETTINGS))
            }
            ActionRow(Icons.Rounded.Wifi, s.qsWifi, s.qsWifiDesc, Sky) {
                openSettings(
                    ctx,
                    if (Build.VERSION.SDK_INT >= 29) Intent(Settings.Panel.ACTION_WIFI)
                    else Intent(Settings.ACTION_WIFI_SETTINGS)
                )
            }
            ActionRow(Icons.Rounded.Bluetooth, s.qsBt, s.qsBtDesc, Moon) {
                openSettings(ctx, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            }
            ActionRow(Icons.Rounded.LocationOn, s.qsLocation, s.qsLocationDesc, Amber) {
                openSettings(ctx, Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            ActionRow(Icons.Rounded.Bedtime, s.qsAppOpt, s.qsAppOptDesc, Coral) {
                openSettings(ctx, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }

        // --- Nettoyage
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CleaningServices, null, tint = Sky)
                Spacer(Modifier.width(8.dp))
                SectionTitle(s.cleanTitle)
            }
            Text(s.cleanDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = {
                    cleaning = true
                    scope.launch {
                        val (n, mb) = withContext(Dispatchers.IO) { Cleaner.clean(ctx) }
                        cleanMsg = s.cleanResult(n, mb)
                        cleaning = false
                    }
                },
                enabled = !cleaning,
                colors = ButtonDefaults.buttonColors(containerColor = Sky, contentColor = Night),
            ) { Text(if (cleaning) s.cleaning else s.cleanNow) }
            cleanMsg?.let { Text(it, color = Mint, style = MaterialTheme.typography.bodySmall) }
        }

        // --- Conseils personnalisés
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lightbulb, null, tint = Amber)
                Spacer(Modifier.width(8.dp))
                SectionTitle(s.tipsTitle)
            }
            tips(ctx, snap, prefs, s).forEach {
                Text("• $it", color = TextDim, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StandbyCard(refresh: Int) {
    val ctx = LocalContext.current
    val s = LocalStrings.current
    val prefs = remember { Prefs(ctx) }
    var enabled by remember { mutableStateOf(prefs.standbyEnabled) }
    var scheduled by remember { mutableStateOf(prefs.standbyScheduled) }
    var startH by remember { mutableFloatStateOf(prefs.standbyStart.toFloat()) }
    var endH by remember { mutableFloatStateOf(prefs.standbyEnd.toFloat()) }
    var clean by remember { mutableStateOf(prefs.standbyClean) }
    var dnd by remember { mutableStateOf(prefs.standbyDnd) }
    val dndGranted = remember(refresh) { Standby.dndGranted(ctx) }
    // Toute modification est appliquée immédiatement
    fun applyNow() = Standby.apply(ctx, prefs)

    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.NightsStay, null, tint = Lavender, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                SectionTitle(s.standbyTitle)
                Text(s.standbyDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
            }
        }
        SwitchRow(s.standbyEnable, "", enabled) {
            enabled = it; prefs.standbyEnabled = it; applyNow()
        }
        if (enabled) {
            val active = Standby.isActiveNow(prefs)
            Text(
                if (active) s.standbyActiveNow else s.standbyInactiveNow,
                color = if (active) Mint else Amber,
                style = MaterialTheme.typography.labelMedium,
            )
            SwitchRow(
                s.standbySchedule,
                if (scheduled) s.standbyHours(startH.roundToInt(), endH.roundToInt()) else s.standbyScheduleDesc,
                scheduled,
            ) { scheduled = it; prefs.standbyScheduled = it; applyNow() }
            if (scheduled) {
                Text("${s.standbyStartLabel} : ${startH.roundToInt()} h", color = TextDim, style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = startH, onValueChange = { startH = it },
                    onValueChangeFinished = { prefs.standbyStart = startH.roundToInt(); applyNow() },
                    valueRange = 0f..23f, steps = 22,
                    colors = SliderDefaults.colors(thumbColor = Lavender, activeTrackColor = Lavender),
                )
                Text("${s.standbyEndLabel} : ${endH.roundToInt()} h", color = TextDim, style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = endH, onValueChange = { endH = it },
                    onValueChangeFinished = { prefs.standbyEnd = endH.roundToInt(); applyNow() },
                    valueRange = 0f..23f, steps = 22,
                    colors = SliderDefaults.colors(thumbColor = Lavender, activeTrackColor = Lavender),
                )
            }
            SwitchRow(s.standbyClean, s.standbyCleanDesc, clean) {
                clean = it; prefs.standbyClean = it
            }
            SwitchRow(s.standbyDnd, s.standbyDndDesc, dnd) {
                dnd = it; prefs.standbyDnd = it; applyNow()
            }
            if (dnd && !dndGranted) {
                OutlinedButton(onClick = {
                    openSettings(ctx, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                }) { Text(s.standbyDndGrant, color = Moon) }
            }
        }
    }
}

private fun tips(ctx: Context, b: BatterySnapshot, p: Prefs, s: S): List<String> = buildList {
    if (b.temperatureC >= 38f) add(s.tipHot(s.n1(b.temperatureC)))
    if (b.isPlugged && b.level >= p.chargeThreshold) add(s.tipUnplug(b.level))
    if (!b.isPlugged && b.level <= 20) add(s.tipLow)
    if (EcoMode.brightnessHigh(ctx)) add(s.tipBright)
    add(s.tipRange)
    add(s.tipSlowCharger)
    add(s.tipDark)
}
