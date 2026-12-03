package com.moonsaver.app

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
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
        setContent { MoonSaverTheme { MoonSaverRoot() } }
    }
}

enum class MoonTab(val label: String, val icon: ImageVector) {
    Home("Batterie", Icons.Rounded.BatteryChargingFull),
    History("Historique", Icons.Rounded.Timeline),
    Apps("Applis", Icons.Rounded.Apps),
    Optimize("Optimiser", Icons.Rounded.Bolt),
}

@Composable
fun MoonSaverRoot() {
    val ctx = LocalContext.current
    var tab by rememberSaveable { mutableStateOf(MoonTab.Home) }
    val flow = remember { batteryFlow(ctx.applicationContext) }
    val initial = remember { BatteryReader.read(ctx, Prefs(ctx), screenOn = true) }
    val snap by flow.collectAsStateWithLifecycle(initialValue = initial)

    NotificationPermission()

    Scaffold(
        containerColor = Night,
        topBar = { Header(tab) },
        bottomBar = {
            NavigationBar(containerColor = CardBottom, tonalElevation = 0.dp) {
                MoonTab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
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
            when (tab) {
                MoonTab.Home -> DashboardScreen(snap)
                MoonTab.History -> HistoryScreen()
                MoonTab.Apps -> AppsScreen()
                MoonTab.Optimize -> OptimizeScreen(snap)
            }
        }
    }
}

@Composable
private fun Header(tab: MoonTab) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Night)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MoonLogo(30.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                "MoonSaver",
                color = TextMain,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                when (tab) {
                    MoonTab.Home -> "État de la batterie en direct"
                    MoonTab.History -> "Charge, décharge et température"
                    MoonTab.Apps -> "Consommation des applications"
                    MoonTab.Optimize -> "Économiser l'énergie"
                },
                color = TextDim,
                style = MaterialTheme.typography.bodySmall,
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
