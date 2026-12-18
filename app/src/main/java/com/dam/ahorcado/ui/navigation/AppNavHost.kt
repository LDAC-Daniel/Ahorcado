package com.dam.ahorcado.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    gameViewModel: GameViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settings by settingsViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.PLAY_GRAPH,
        modifier = modifier
    ) {
        navigation(startDestination = Routes.HOME, route = Routes.PLAY_GRAPH) {
            composable(Routes.HOME) {
                HomeScreen(
                    onStartGame = { player, category, difficulty ->
                        navController.navigate(Routes.game(player, category, difficulty))
                    }
                )
            }
            composable(
                route = Routes.GAME,
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("categoria") { type = NavType.StringType },
                    navArgument("dificultad") { type = NavType.StringType }
                )
            ) { entry ->
                val player = entry.arguments?.getString("jugador").orEmpty()
                val category = Category.valueOf(
                    entry.arguments?.getString("categoria") ?: Category.ANIMALES.name
                )
                val difficulty = Difficulty.valueOf(
                    entry.arguments?.getString("dificultad") ?: Difficulty.NORMAL.name
                )
                GameScreen(
                    player = player,
                    category = category,
                    difficulty = difficulty,
                    gameViewModel = gameViewModel,
                    settings = settings,
                    onGameFinished = { name, score ->
                        navController.navigate(Routes.result(name, score)) {
                            popUpTo(Routes.GAME) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = Routes.RESULT,
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("puntuacion") { type = NavType.IntType }
                )
            ) { entry ->
                val player = entry.arguments?.getString("jugador").orEmpty()
                val score = entry.arguments?.getInt("puntuacion") ?: 0
                ResultScreen(
                    player = player,
                    score = score,
                    gameViewModel = gameViewModel,
                    onPlayAgain = {
                        gameViewModel.resetGame()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(settingsViewModel = settingsViewModel)
        }
    }
}
