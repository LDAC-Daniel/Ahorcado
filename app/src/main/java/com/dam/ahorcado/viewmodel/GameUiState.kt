package com.dam.ahorcado.viewmodel

import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME
import com.dam.ahorcado.data.MAX_HANGMAN_STAGE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.model.PlayedWord
import com.dam.ahorcado.data.model.RoundOutcome

data class GameUiState(
    val player: String = "",
    val category: Category = Category.ANIMALES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val currentWord: String = "",
    val maskedWord: String = "",
    val usedLetters: List<Char> = emptyList(),
    val misses: Int = 0,
    val maxAttempts: Int = Difficulty.NORMAL.attempts,
    val score: Int = 0,
    val wordNumber: Int = 1,
    val totalWords: Int = DEFAULT_WORDS_PER_GAME,
    val playedWords: List<PlayedWord> = emptyList(),
    val outcome: RoundOutcome? = null,
    val isLetterRepeated: Boolean = false,
    val isGameOver: Boolean = false
) {
    val attemptsLeft: Int
        get() = maxAttempts - misses

    val hangmanStage: Int
        get() = (misses * MAX_HANGMAN_STAGE) / maxAttempts
}
