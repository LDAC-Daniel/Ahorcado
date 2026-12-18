package com.dam.ahorcado.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.BONUS_PER_ATTEMPT
import com.dam.ahorcado.data.SCORE_INCREASE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.model.PlayedWord
import com.dam.ahorcado.data.model.RoundOutcome
import com.dam.ahorcado.data.words.animalWords
import com.dam.ahorcado.data.words.computerWords
import com.dam.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    var userLetter by mutableStateOf("")
        private set

    private val usedWords = mutableSetOf<String>()
    private var gameActive = false

    fun startGame(player: String, category: Category, difficulty: Difficulty, totalWords: Int) {
        if (gameActive) return
        gameActive = true
        usedWords.clear()
        userLetter = ""
        _uiState.value = GameUiState(
            player = player,
            category = category,
            difficulty = difficulty,
            maxAttempts = difficulty.attempts,
            totalWords = totalWords
        )
        pickNewWord()
    }

    fun resetGame() {
        gameActive = false
        usedWords.clear()
        userLetter = ""
        _uiState.value = GameUiState()
    }

    fun updateUserLetter(text: String) {
        userLetter = text.uppercase().filter { it in 'A'..'Z' }.takeLast(1)
        _uiState.update { it.copy(isLetterRepeated = false) }
    }

    fun checkLetter() {
        val state = _uiState.value
        if (state.outcome != null || userLetter.isEmpty()) return
        val letter = userLetter.first()
        if (letter in state.usedLetters) {
            _uiState.update { it.copy(isLetterRepeated = true) }
            return
        }
        val newMisses = if (letter in state.currentWord) state.misses else state.misses + 1
        userLetter = ""
        applyMove(state.usedLetters + letter, newMisses)
    }

    fun useHint() {
        val state = _uiState.value
        if (state.outcome != null || state.attemptsLeft <= 1) return
        val hiddenLetters = state.currentWord.filter { it !in state.usedLetters }.toSet()
        if (hiddenLetters.isEmpty()) return
        applyMove(state.usedLetters + hiddenLetters.random(), state.misses + 1)
    }

    fun nextWord() {
        val state = _uiState.value
        if (state.outcome == null || state.isGameOver) return
        userLetter = ""
        _uiState.update { it.copy(wordNumber = it.wordNumber + 1) }
        pickNewWord()
    }

    private fun applyMove(newUsedLetters: List<Char>, newMisses: Int) {
        _uiState.update { current ->
            val guessed = current.currentWord.all { it in newUsedLetters }
            val failed = !guessed && newMisses >= current.maxAttempts
            val points = SCORE_INCREASE + BONUS_PER_ATTEMPT * (current.maxAttempts - newMisses)
            val outcome = when {
                guessed -> RoundOutcome.GUESSED
                failed -> RoundOutcome.FAILED
                else -> null
            }
            val newScore = if (guessed) current.score + points else current.score
            val newPlayedWords = when (outcome) {
                RoundOutcome.GUESSED -> current.playedWords + PlayedWord(current.currentWord, true, points)
                RoundOutcome.FAILED -> current.playedWords + PlayedWord(current.currentWord, false, 0)
                null -> current.playedWords
            }
            val shownLetters = if (failed) current.currentWord.toList() else newUsedLetters
            current.copy(
                usedLetters = newUsedLetters,
                misses = newMisses,
                maskedWord = maskWord(current.currentWord, shownLetters),
                score = newScore,
                playedWords = newPlayedWords,
                outcome = outcome,
                isLetterRepeated = false,
                isGameOver = outcome != null && current.wordNumber >= current.totalWords
            )
        }
    }

    private fun pickNewWord() {
        val category = _uiState.value.category
        val word = wordsOf(category).filter { it !in usedWords }.random()
        usedWords.add(word)
        _uiState.update {
            it.copy(
                currentWord = word,
                maskedWord = maskWord(word, emptyList()),
                usedLetters = emptyList(),
                misses = 0,
                outcome = null,
                isLetterRepeated = false
            )
        }
    }

    private fun wordsOf(category: Category): Set<String> = when (category) {
        Category.ANIMALES -> animalWords
        Category.INFORMATICA -> computerWords
        Category.DEPORTES -> sportWords
    }

    private fun maskWord(word: String, letters: List<Char>): String {
        return word.map { if (it in letters) it else '_' }.joinToString(" ")
    }
}
