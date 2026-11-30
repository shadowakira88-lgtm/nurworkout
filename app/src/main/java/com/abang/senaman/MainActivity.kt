package com.abang.senaman

import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abang.senaman.ui.DetailScreen
import com.abang.senaman.ui.DoneScreen
import com.abang.senaman.ui.HomeScreen
import com.abang.senaman.ui.Palette
import com.abang.senaman.ui.PlanScreen
import com.abang.senaman.ui.PlayerScreen
import com.abang.senaman.ui.ProgramsScreen
import com.abang.senaman.ui.ProgressScreen
import com.abang.senaman.ui.SenamanTheme
import com.abang.senaman.ui.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Skrin tak tutup masa bersenam
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent { SenamanRoot() }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Utama", Icons.Filled.Home),
    Plan("Pelan", Icons.Filled.DateRange),
    Programs("Latihan", Icons.Filled.FitnessCenter),
    Progress("Laporan", Icons.Filled.BarChart),
    Profile("Saya", Icons.Filled.Person),
}

/** Skrin penuh yang bertindan di atas tab. */
private sealed interface Overlay {
    data class Detail(val programId: String) : Overlay
    data class Player(val programId: String) : Overlay
    data class Done(val programId: String) : Overlay
}

@Composable
private fun SenamanRoot() {
    val config = LocalConfiguration.current
    val isTv = (config.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    val wide = isTv || config.screenWidthDp >= 840

    SenamanTheme(wide = wide, isTv = isTv) {
        SenamanApp(wide)
    }
}

@Composable
private fun SenamanApp(wide: Boolean) {
    var tab by remember { mutableStateOf(Tab.Home) }
    var stack by remember { mutableStateOf(listOf<Overlay>()) }
    var category by remember { mutableStateOf<String?>(null) }
    var restSecs by remember { mutableIntStateOf(10) }

    BackHandler(enabled = stack.isNotEmpty()) { stack = stack.dropLast(1) }
    BackHandler(enabled = stack.isEmpty() && tab != Tab.Home) { tab = Tab.Home }

    val overlay = stack.lastOrNull()
    if (overlay != null) {
        when (overlay) {
            is Overlay.Detail -> DetailScreen(
                program = programById(overlay.programId),
                onBack = { stack = stack.dropLast(1) },
                onStart = { stack = stack + Overlay.Player(overlay.programId) },
            )
            is Overlay.Player -> PlayerScreen(
                program = programById(overlay.programId),
                restSecs = restSecs,
                onExit = { stack = stack.dropLast(1) },
                onFinish = { stack = stack.dropLast(1) + Overlay.Done(overlay.programId) },
            )
            is Overlay.Done -> DoneScreen(
                program = programById(overlay.programId),
                onDone = {
                    stack = emptyList()
                    tab = Tab.Home
                },
                onRepeat = {
                    stack = stack.dropLast(1) + Overlay.Player(overlay.programId)
                },
            )
        }
        return
    }

    val content: @Composable () -> Unit = {
        when (tab) {
            Tab.Home -> HomeScreen(
                programs = Programs,
                onProgram = { stack = listOf(Overlay.Detail(it.id)) },
                onCategory = {
                    category = it
                    tab = Tab.Programs
                },
                onOpenPlan = { tab = Tab.Plan },
            )
            Tab.Plan -> PlanScreen(onProgram = { stack = listOf(Overlay.Detail(it.id)) })
            Tab.Programs -> ProgramsScreen(
                programs = Programs,
                category = category,
                onCategory = { category = it },
                onProgram = { stack = listOf(Overlay.Detail(it.id)) },
            )
            Tab.Progress -> ProgressScreen()
            Tab.Profile -> SettingsScreen(restSecs = restSecs, onRestChange = { restSecs = it })
        }
    }

    val itemColorsBar = NavigationBarItemDefaults.colors(
        selectedIconColor = Color.White,
        selectedTextColor = Palette.accent,
        indicatorColor = Palette.accent,
        unselectedIconColor = Palette.muted,
        unselectedTextColor = Palette.muted,
    )
    val itemColorsRail = NavigationRailItemDefaults.colors(
        selectedIconColor = Color.White,
        selectedTextColor = Palette.accent,
        indicatorColor = Palette.accent,
        unselectedIconColor = Palette.muted,
        unselectedTextColor = Palette.muted,
    )

    if (wide) {
        Row(Modifier.fillMaxSize()) {
            NavigationRail(
                containerColor = Palette.surface,
                header = { Text("💪", fontSize = 28.sp, modifier = Modifier.padding(top = 12.dp)) },
            ) {
                Tab.entries.forEach { t ->
                    NavigationRailItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                        colors = itemColorsRail,
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxSize()) { content() }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { content() }
            NavigationBar(containerColor = Palette.surface) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                        colors = itemColorsBar,
                    )
                }
            }
        }
    }
}
