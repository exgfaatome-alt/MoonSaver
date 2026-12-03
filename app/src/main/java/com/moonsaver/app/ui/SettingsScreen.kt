package com.moonsaver.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.moonsaver.app.data.*
import com.moonsaver.app.i18n.I18n
import com.moonsaver.app.i18n.LocalStrings
import com.moonsaver.app.live.BatteryWidget
import com.moonsaver.app.live.LiveService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun SettingsScreen(language: String, onLanguage: (String) -> Unit) {
    val ctx = LocalContext.current
    val s = LocalStrings.current
    val prefs = remember { Prefs(ctx) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // --- Langue
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Language, null, tint = Moon)
                Spacer(Modifier.width(8.dp))
                SectionTitle(s.languageTitle)
            }
            I18n.languages.forEach { code ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onLanguage(code) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = language == code,
                        onClick = { onLanguage(code) },
                        colors = RadioButtonDefaults.colors(selectedColor = Moon, unselectedColor = TextDim),
                    )
                    Text(I18n.nativeName(code, s), color = TextMain, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // --- Mode actif et widget
        LiveCard(prefs)

        // --- Notifications téléphone et montre
        WatchCard(prefs)

        // --- Informations affichées
        var hidden by remember { mutableStateOf(prefs.hiddenInfo) }
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Tune, null, tint = Lavender)
                Spacer(Modifier.width(8.dp))
                SectionTitle(s.infoSection)
            }
            Text(s.infoSectionDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
            listOf(false, true).forEach { historyGroup ->
                Text(
                    if (historyGroup) s.infoHistoryGroup else s.infoBatteryGroup,
                    color = Moon, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 6.dp),
                )
                InfoKey.entries.filter { it.history == historyGroup }.forEach { k ->
                    val checked = k.name !in hidden
                    CompactSwitch(s.infoLabel(k), checked) { on ->
                        val next = if (on) hidden - k.name else hidden + k.name
                        hidden = next
                        prefs.hiddenInfo = next
                    }
                }
            }
        }

        // --- Fréquence des relevés
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, null, tint = Sky)
                Spacer(Modifier.width(8.dp))
                SectionTitle(s.samplingTitle)
            }
            Text(s.samplingDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
            val options = listOf(15, 30, 60)
            var sel by remember { mutableIntStateOf(options.indexOf(prefs.sampleInterval).coerceAtLeast(0)) }
            SegmentedSelector(options.map { "$it min" }, sel, {
                sel = it
                prefs.sampleInterval = options[it]
                BatteryWorker.schedule(ctx, replace = true)
            }, Modifier.fillMaxWidth())
        }

        // --- Capacité d'origine
        GlassCard {
            SectionTitle(s.designTitle)
            Text(s.designDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
            var designText by remember {
                mutableStateOf(BatteryInfo.designCapacity(ctx, prefs).takeIf { it > 0 }?.toString() ?: "")
            }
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

        UpdateCard(prefs)

        Text(
            "MoonSaver ${Updater.currentVersion()}",
            Modifier.fillMaxWidth().padding(8.dp),
            color = TextDim,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun LiveCard(prefs: Prefs) {
    val ctx = LocalContext.current
    val s = LocalStrings.current
    var live by remember { mutableStateOf(prefs.liveMode) }
    var refresh by remember { mutableIntStateOf(prefs.liveRefresh) }
    var statusIcon by remember { mutableStateOf(prefs.liveStatusIcon) }
    var items by remember { mutableStateOf(prefs.liveItems) }
    var message by remember { mutableStateOf<String?>(null) }

    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Widgets, null, tint = Mint, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                SectionTitle(s.liveTitle)
                Text(s.liveDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
            }
        }
        SwitchRow(s.liveEnable, s.liveEnableDesc, live) {
            live = it
            prefs.liveMode = it
            if (it) LiveService.start(ctx) else LiveService.stop(ctx)
        }

        Text(s.liveRefreshTitle, color = Moon, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
        SegmentedSelector(
            listOf(s.refreshEco, s.refreshBalanced, s.refreshRealtime), refresh,
            {
                refresh = it
                prefs.liveRefresh = it
                LiveService.reload(ctx)
            },
            Modifier.fillMaxWidth(),
        )
        Text(s.refreshDesc(refresh), color = TextDim, style = MaterialTheme.typography.bodySmall)

        SwitchRow(s.liveStatusIcon, s.liveStatusIconDesc, statusIcon) {
            statusIcon = it
            prefs.liveStatusIcon = it
            LiveService.reload(ctx)
        }

        Text(s.liveItemsTitle, color = Moon, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
        LiveItem.entries.forEach { k ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        val next = if (k.name in items) items - k.name else items + k.name
                        items = next; prefs.liveItems = next; LiveService.reload(ctx)
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(s.liveItemLabel(k), color = TextMain, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        if (k.needsCurrent) "⚡ " + s.tagCurrent else "🍃 " + s.tagLight,
                        color = if (k.needsCurrent) Amber else Mint,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                Switch(
                    checked = k.name in items,
                    onCheckedChange = { on ->
                        val next = if (on) items + k.name else items - k.name
                        items = next; prefs.liveItems = next; LiveService.reload(ctx)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Night, checkedTrackColor = Mint,
                        uncheckedThumbColor = TextDim, uncheckedTrackColor = CardBottom,
                    ),
                )
            }
        }
        Text(s.liveCostNote, color = TextDim, style = MaterialTheme.typography.bodySmall)

        OutlinedButton(
            onClick = {
                val eco = setOf(LiveItem.STATUS.name, LiveItem.TIME.name, LiveItem.TEMP.name)
                refresh = 0; prefs.liveRefresh = 0
                items = eco; prefs.liveItems = eco
                LiveService.reload(ctx)
                message = s.livePresetDone
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(s.livePresetEco, color = Mint) }

        Button(
            onClick = {
                if (!BatteryWidget.requestPin(ctx)) message = s.widgetUnsupported
            },
            colors = ButtonDefaults.buttonColors(containerColor = Moon, contentColor = Night),
            modifier = Modifier.fillMaxWidth(),
        ) { Text(s.addWidget) }
        Text(s.widgetHelp, color = TextDim, style = MaterialTheme.typography.labelSmall)

        message?.let { Text(it, color = Mint, style = MaterialTheme.typography.bodySmall) }

        if (live) {
            ActionRow(Icons.Rounded.BatteryAlert, s.liveBatteryOpt, s.liveBatteryOptDesc, Amber) {
                openSettings(ctx, android.content.Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }
    }
}

@Composable
private fun WatchCard(prefs: Prefs) {
    val ctx = LocalContext.current
    val s = LocalStrings.current
    var low by remember { mutableStateOf(prefs.lowAlertEnabled) }
    var plug by remember { mutableStateOf(prefs.plugAlertEnabled) }
    var step by remember { mutableStateOf(prefs.stepAlertEnabled) }
    var charge by remember { mutableStateOf(prefs.chargeAlertEnabled) }
    var temp by remember { mutableStateOf(prefs.tempAlertEnabled) }
    var message by remember { mutableStateOf<String?>(null) }

    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Watch, null, tint = Sky, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                SectionTitle(s.watchTitle)
                Text(s.watchDesc, color = TextDim, style = MaterialTheme.typography.bodySmall)
            }
        }
        SwitchRow(s.chargeAlertTitle, s.chargeAlertDesc(prefs.chargeThreshold), charge) {
            charge = it; prefs.chargeAlertEnabled = it
        }
        SwitchRow(s.tempAlertTitle, s.tempAlertDesc(prefs.tempThreshold), temp) {
            temp = it; prefs.tempAlertEnabled = it
        }
        SwitchRow(s.lowAlertTitle, s.lowAlertDesc(prefs.lowThreshold), low) {
            low = it; prefs.lowAlertEnabled = it
        }
        SwitchRow(s.plugAlertTitle, s.plugAlertDesc, plug) {
            plug = it; prefs.plugAlertEnabled = it
        }
        SwitchRow(s.stepAlertTitle, s.stepAlertDesc, step) {
            step = it; prefs.stepAlertEnabled = it
        }

        Text(s.watchHowToTitle, color = Moon, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
        Text(s.watchHowTo, color = TextDim, style = MaterialTheme.typography.bodySmall)
        Text(s.watchLiveNote, color = TextDim, style = MaterialTheme.typography.labelSmall)
        if (prefs.standbyEnabled && prefs.standbyDnd) {
            Text(s.watchDndWarning, color = Amber, style = MaterialTheme.typography.labelSmall)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { message = if (Notifier.sendTest(ctx)) s.watchTestSent else s.watchBlocked },
                colors = ButtonDefaults.buttonColors(containerColor = Sky, contentColor = Night),
                modifier = Modifier.weight(1f),
            ) { Text(s.watchTest, maxLines = 1) }
            OutlinedButton(
                onClick = {
                    val launch = ctx.packageManager.getLaunchIntentForPackage("com.garmin.android.apps.connectmobile")
                    if (launch != null) openSettings(ctx, launch) else message = s.garminMissing
                },
                modifier = Modifier.weight(1f),
            ) { Text(s.openGarmin, color = Moon, maxLines = 1) }
        }
        message?.let { Text(it, color = Mint, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun CompactSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), color = TextMain, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Night,
                checkedTrackColor = Mint,
                uncheckedThumbColor = TextDim,
                uncheckedTrackColor = CardBottom,
            ),
        )
    }
}

private sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val release: ReleaseInfo) : UpdateState
    data class Downloading(val release: ReleaseInfo, val progress: Float) : UpdateState
    data class Ready(val release: ReleaseInfo, val file: File) : UpdateState
    data class Error(val message: String) : UpdateState
}

@Composable
private fun UpdateCard(prefs: Prefs) {
    val ctx = LocalContext.current
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    var repo by remember { mutableStateOf(prefs.updateRepo) }
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    var needPermission by remember { mutableStateOf(false) }

    fun install(r: ReleaseInfo, f: File) {
        if (!Updater.canInstall(ctx)) {
            needPermission = true
            Updater.openInstallPermission(ctx)
        } else {
            needPermission = false
            Updater.install(ctx, f)
        }
        state = UpdateState.Ready(r, f)
    }

    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.SystemUpdate, null, tint = Mint)
            Spacer(Modifier.width(8.dp))
            SectionTitle(s.updateTitle)
        }
        Text(s.currentVersion(Updater.currentVersion()), color = TextDim, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = repo,
            onValueChange = { repo = it.trim(); prefs.updateRepo = repo },
            label = { Text(s.repoLabel) },
            placeholder = { Text("user/MoonSaver") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(s.repoHint, color = TextDim, style = MaterialTheme.typography.labelSmall)

        val st = state
        Button(
            onClick = {
                if (repo.isBlank()) {
                    state = UpdateState.Error(s.repoMissing); return@Button
                }
                state = UpdateState.Checking
                scope.launch {
                    state = try {
                        val r = withContext(Dispatchers.IO) { Updater.latestRelease(repo) }
                        if (Updater.isNewer(r) && r.apkUrl != null) UpdateState.Available(r) else UpdateState.UpToDate
                    } catch (e: NoReleaseException) {
                        UpdateState.Error(s.noRelease)
                    } catch (e: Exception) {
                        UpdateState.Error(s.updateError(e.message ?: e.javaClass.simpleName))
                    }
                }
            },
            enabled = st !is UpdateState.Checking && st !is UpdateState.Downloading,
            colors = ButtonDefaults.buttonColors(containerColor = Moon, contentColor = Night),
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (st is UpdateState.Checking) s.checking else s.checkUpdate) }

        when (st) {
            is UpdateState.UpToDate -> Text(s.upToDate, color = Mint, style = MaterialTheme.typography.bodyMedium)
            is UpdateState.Error -> Text(st.message, color = Coral, style = MaterialTheme.typography.bodyMedium)
            is UpdateState.Available -> {
                Text(s.newVersion(st.release.version), color = Mint, fontWeight = FontWeight.SemiBold)
                if (st.release.notes.isNotBlank()) {
                    Text(s.releaseNotes, color = TextMain, style = MaterialTheme.typography.labelLarge)
                    Text(st.release.notes, color = TextDim, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        val r = st.release
                        val url = r.apkUrl ?: return@Button
                        state = UpdateState.Downloading(r, 0f)
                        scope.launch {
                            try {
                                val f = withContext(Dispatchers.IO) {
                                    Updater.download(ctx, url) { p -> state = UpdateState.Downloading(r, p) }
                                }
                                install(r, f)
                            } catch (e: Exception) {
                                state = UpdateState.Error(s.updateError(e.message ?: e.javaClass.simpleName))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Night),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(s.downloadInstall) }
            }
            is UpdateState.Downloading -> {
                Text(s.downloading((st.progress * 100).toInt()), color = TextDim)
                GradientBar(st.progress, Mint)
            }
            is UpdateState.Ready -> {
                if (needPermission) Text(s.allowInstall, color = Amber, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = { install(st.release, st.file) },
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Night),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(s.downloadInstall) }
            }
            else -> {}
        }
    }
}
