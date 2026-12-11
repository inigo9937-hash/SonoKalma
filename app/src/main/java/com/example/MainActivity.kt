package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.MicroPauseOverlayDialog
import com.example.ui.screens.JantokiFairPlayScreen
import com.example.ui.screens.LopiviNodesScreen
import com.example.ui.screens.SonoKalmaMeterScreen
import com.example.ui.theme.SonoKalmaTheme
import com.example.ui.viewmodel.SonoKalmaViewModel
import kotlinx.serialization.Serializable

@Serializable object MeterRoute
@Serializable object JantokiFairPlayRoute
@Serializable object LopiviRoute

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val route: Any,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SonoKalmaTheme {
                SonoKalmaAppShell()
            }
        }
    }
}

@Composable
fun SonoKalmaAppShell(vm: SonoKalmaViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val acoustic by vm.acousticState.collectAsStateWithLifecycle()
    val spaces by vm.spaces.collectAsStateWithLifecycle()
    val selectedSpaceId by vm.selectedSpaceId.collectAsStateWithLifecycle()
    val jantokiTables by vm.jantokiTables.collectAsStateWithLifecycle()
    val fairPlayTeams by vm.fairPlayTeams.collectAsStateWithLifecycle()
    val satellites by vm.satelliteNodes.collectAsStateWithLifecycle()
    val incidents by vm.lopiviIncidents.collectAsStateWithLifecycle()
    val microPauseSec by vm.microPauseSec.collectAsStateWithLifecycle()
    val snackMsg by vm.snackbarMessage.collectAsStateWithLifecycle()

    LaunchedEffect(snackMsg) {
        if (snackMsg != null) {
            snackbarHostState.showSnackbar(snackMsg!!)
            vm.clearSnackbar()
        }
    }

    val navItems = remember {
        listOf(
            NavItem("Semáforo", Icons.Default.GraphicEq, MeterRoute, "nav_meter"),
            NavItem("Jantoki", Icons.Default.EmojiEvents, JantokiFairPlayRoute, "nav_jantoki"),
            NavItem("LOPIVI", Icons.Default.VerifiedUser, LopiviRoute, "nav_lopivi")
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val navigateTo: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navItems.forEach { item ->
                            val selected = currentDest?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        navItems.forEach { item ->
                            val selected = currentDest?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = MeterRoute,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    composable<MeterRoute> {
                        SonoKalmaMeterScreen(
                            acoustic = acoustic,
                            spaces = spaces,
                            selectedSpaceId = selectedSpaceId,
                            onSelectSpace = vm::selectSpace,
                            onSwitchMode = vm::switchAcousticMode,
                            onThresholdChange = vm::updateAcousticThreshold,
                            onToggleAutoRelax = vm::setAutoRelaxMusicEnabled,
                            onSelectAmbientTrack = vm::selectAmbientTrack,
                            onToggleManualRelax = vm::toggleManualRelaxMusic,
                            onPlayTone = vm::playHarmonicTone,
                            onStartMicroPause = vm::startMicroPause60s
                        )
                    }
                    composable<JantokiFairPlayRoute> {
                        JantokiFairPlayScreen(
                            jantokiTables = jantokiTables,
                            fairPlayTeams = fairPlayTeams,
                            onUpdateTable = vm::updateJantokiTable,
                            onResetTables = vm::resetJantokiTurno,
                            onAwardGreenLight = vm::awardGreenLight
                        )
                    }
                    composable<LopiviRoute> {
                        LopiviNodesScreen(
                            satellites = satellites,
                            incidents = incidents,
                            currentAvgDb = acoustic.currentDb,
                            calmRatioPct = acoustic.calmRatioPct,
                            onTriggerSatellite = { code, db, stim, loc ->
                                vm.triggerSatelliteStimulus(code, db, stim, loc, true)
                            },
                            onRecordManualLopivi = vm::recordManualLopiviNote
                        )
                    }
                }
            }
        }
    }

    MicroPauseOverlayDialog(
        secondsLeft = microPauseSec,
        onDismiss = vm::stopMicroPause
    )
}
