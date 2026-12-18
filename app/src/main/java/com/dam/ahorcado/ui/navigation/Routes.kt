package com.dam.ahorcado.ui.navigation

import android.net.Uri
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

object Routes {
    const val PLAY_GRAPH = "jugar"
    const val HOME = "inicio"
    const val GAME_BASE = "juego"
    const val GAME = "juego/{jugador}/{categoria}/{dificultad}"
    const val RESULT_BASE = "resultado"
    const val RESULT = "resultado/{jugador}/{puntuacion}"
    const val SETTINGS = "ajustes"

    fun game(player: String, category: Category, difficulty: Difficulty): String {
        return "$GAME_BASE/${Uri.encode(player)}/${category.name}/${difficulty.name}"
    }

    fun result(player: String, score: Int): String {
        return "$RESULT_BASE/${Uri.encode(player)}/$score"
    }
}
