package com.moonsaver.app

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.moonsaver.app.data.BatteryReader
import com.moonsaver.app.data.BatteryWorker
import com.moonsaver.app.data.Monitor
import com.moonsaver.app.data.Notifier
import com.moonsaver.app.data.Prefs
import com.moonsaver.app.data.batteryFlow
import com.moonsaver.app.i18n.I18n
import com.moonsaver.app.i18n.LocalStrings
import com.moonsaver.app.i18n.S
import com.moonsaver.app.live.LiveDisplay
import com.moonsaver.app.live.LiveService
import com.moonsaver.app.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MoonSaverApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifier.createChannels(this)
        BatteryWorker.schedule(this)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        // Un relevé à l'ouverture (et lancement de la surveillance de charge si branché)
        lifecycleScope.launch(Dispatchers.IO) {
            Monitor.run(applicationContext, screenOn = true)
        }
        // Mode actif : relance le service s'il a été arrêté par le système
        if (Prefs(this).liveMode) LiveService.start(this)
        setContent { MoonSaverTheme { MoonSaverRoot() } }
    }
}

enum class MoonTab(val icon: ImageVector) {
    Home(Icons.Rounded.BatteryChargingFull),
    History(Icons.Rounded.Timeline),
    Apps(Icons.Rounded.Apps),
    Optimize(Icons.Rounded.Bolt);

    fun label(s: S): String = when (this) {
        Home -> s.tabBattery
        History -> s.tabHistory
        Apps -> s.tabApps
        Optimize -> s.tabOptimize
    }
}

@Composable
fun MoonSaverRoot() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var language by remember { mutableStateOf(prefs.language) }
    val strings = I18n.forCode(language)

    var tab by rememberSaveable { mutableStateOf(MoonTab.Home) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val flow = remember { batteryFlow(ctx.applicationContext) }
    val initial = remember { BatteryReader.read(ctx, prefs, screenOn = true) }
    val snap by flow.collectAsStateWithLifecycle(initialValue = initial)

    BackHandler(enabled = showSettings) { showSettings = false }
    NotificationPermission()

    CompositionLocalProvider(LocalStrings provides strings) {
        Scaffold(
            containerColor = Night,
            topBar = {
                Header(
                    title = if (showSettings) strings.settings else "MoonSaver",
                    subtitle = if (showSettings) strings.headerSettings else when (tab) {
                        MoonTab.Home -> strings.headerHome
                        MoonTab.History -> strings.headerHistory
                        MoonTab.Apps -> strings.headerApps
                        MoonTab.Optimize -> strings.headerOptimize
                    },
                    inSettings = showSettings,
                    onToggleSettings = { showSettings = !showSettings },
                )
            },
            bottomBar = {
                NavigationBar(containerColor = CardBottom, tonalElevation = 0.dp) {
                    MoonTab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = !showSettings && tab == t,
                            onClick = { tab = t; showSettings = false },
                            icon = { Icon(t.icon, contentDescription = t.label(strings)) },
                            label = { Text(t.label(strings), maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Night,
                                selectedTextColor = Moon,
                                indicatorColor = Moon,
                                unselectedIconColor = TextDim,
                                unselectedTextColor = TextDim,
                            ),
                        )
                    }
                }
            },
        ) { pad ->
            Box(
                Modifier
                    .padding(pad)
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Night, NightDeep)))
            ) {
                if (showSettings) {
                    SettingsScreen(language) { code ->
                        language = code
                        prefs.language = code
                        Notifier.createChannels(ctx)   // renomme les canaux de notification
                        LiveDisplay.createChannel(ctx)
                        LiveService.reload(ctx)        // widget et notification dans la nouvelle langue
                    }
                } else when (tab) {
                    MoonTab.Home -> DashboardScreen(snap)
                    MoonTab.History -> HistoryScreen()
                    MoonTab.Apps -> AppsScreen()
                    MoonTab.Optimize -> OptimizeScreen(snap)
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String, inSettings: Boolean, onToggleSettings: () -> Unit) {
    val s = LocalStrings.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(Night)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MoonLogo(30.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextMain, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text(subtitle, color = TextDim, style = MaterialTheme.typography.bodySmall)
        }
        IconButton(onClick = onToggleSettings) {
            Icon(
                if (inSettings) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Settings,
                contentDescription = s.settings,
                tint = if (inSettings) Moon else TextDim,
            )
        }
    }
}

@Composable
private fun NotificationPermission() {
    if (Build.VERSION.SDK_INT < 33) return
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
