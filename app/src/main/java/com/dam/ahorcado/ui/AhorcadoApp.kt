package com.dam.ahorcado.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.navigation.AppNavHost
import com.dam.ahorcado.ui.navigation.Routes
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel

private data class BottomItem(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhorcadoApp(
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route.orEmpty()
    var showAbandonDialog by rememberSaveable { mutableStateOf(false) }

    val isGameScreen = currentRoute.startsWith(Routes.GAME_BASE)
    val titleRes = when {
        isGameScreen -> R.string.game_title
        currentRoute.startsWith(Routes.RESULT_BASE) -> R.string.result_title
        currentRoute == Routes.SETTINGS -> R.string.settings_title
        else -> R.string.app_name
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(titleRes)) },
                actions = {
                    if (isGameScreen) {
                        TextButton(onClick = { showAbandonDialog = true }) {
                            Text(stringResource(R.string.abandon))
                        }
                    }
                }
            )
        },
        bottomBar = {
            AhorcadoBottomBar(
                navController = navController,
                currentDestination = currentDestination
            )
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            gameViewModel = gameViewModel,
            settingsViewModel = settingsViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text(stringResource(R.string.abandon_title)) },
            text = { Text(stringResource(R.string.abandon_message)) },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text(stringResource(R.string.abandon_cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbandonDialog = false
                        gameViewModel.resetGame()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                ) {
                    Text(stringResource(R.string.abandon_confirm))
                }
            }
        )
    }
}

@Composable
private fun AhorcadoBottomBar(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    val items = listOf(
        BottomItem(Routes.PLAY_GRAPH, R.string.nav_play, Icons.Default.PlayArrow),
        BottomItem(Routes.SETTINGS, R.string.nav_settings, Icons.Default.Settings)
    )
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(imageVector = item.icon, contentDescription = null) },
                label = { Text(stringResource(item.label)) }
            )
        }
    }
}
