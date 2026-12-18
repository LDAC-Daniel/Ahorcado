package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.model.PlayedWord
import com.dam.ahorcado.data.model.RoundOutcome
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameUiState
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsUiState

private val hangmanImages = listOf(
    R.drawable.hangman_0,
    R.drawable.hangman_1,
    R.drawable.hangman_2,
    R.drawable.hangman_3,
    R.drawable.hangman_4,
    R.drawable.hangman_5,
    R.drawable.hangman_6,
    R.drawable.hangman_7,
    R.drawable.hangman_8
)

@Composable
fun GameScreen(
    player: String,
    category: Category,
    difficulty: Difficulty,
    gameViewModel: GameViewModel,
    settings: SettingsUiState,
    onGameFinished: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val gameUiState by gameViewModel.uiState.collectAsState()

    LaunchedEffect(player, category, difficulty) {
        gameViewModel.startGame(player, category, difficulty, settings.wordsPerGame)
    }

    GameContent(
        state = gameUiState,
        settings = settings,
        userLetter = gameViewModel.userLetter,
        onLetterChange = gameViewModel::updateUserLetter,
        onTryLetter = gameViewModel::checkLetter,
        onHint = gameViewModel::useHint,
        onNext = {
            if (gameUiState.isGameOver) {
                onGameFinished(gameUiState.player, gameUiState.score)
            } else {
                gameViewModel.nextWord()
            }
        },
        modifier = modifier
    )
}

@Composable
fun GameContent(
    state: GameUiState,
    settings: SettingsUiState,
    userLetter: String,
    onLetterChange: (String) -> Unit,
    onTryLetter: () -> Unit,
    onHint: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val categoryText = if (settings.showCategory) {
            stringResource(R.string.category_label, stringResource(state.category.labelRes))
        } else {
            null
        }
        GameInfoCard(
            wordNumber = state.wordNumber,
            totalWords = state.totalWords,
            score = state.score,
            categoryText = categoryText
        )
        HangmanImage(stage = state.hangmanStage, misses = state.misses)
        AttemptsIndicator(attemptsLeft = state.attemptsLeft, maxAttempts = state.maxAttempts)
        HiddenWord(word = state.maskedWord)
        UsedLetters(letters = state.usedLetters)
        if (state.outcome == null) {
            LetterInput(
                letter = userLetter,
                isError = state.isLetterRepeated,
                onLetterChange = onLetterChange,
                onTryLetter = onTryLetter
            )
            if (settings.hintsEnabled) {
                OutlinedButton(
                    onClick = onHint,
                    enabled = state.attemptsLeft > 1
                ) {
                    Text(stringResource(R.string.hint))
                }
            }
        } else {
            OutcomeCard(state = state, onNext = onNext)
        }
    }
}

@Composable
fun GameInfoCard(
    wordNumber: Int,
    totalWords: Int,
    score: Int,
    categoryText: String?,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.word_counter, wordNumber, totalWords))
                Text(stringResource(R.string.score, score))
            }
            if (categoryText != null) {
                Text(categoryText)
            }
        }
    }
}

@Composable
fun HangmanImage(
    stage: Int,
    misses: Int,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(hangmanImages[stage.coerceIn(0, hangmanImages.lastIndex)]),
        contentDescription = stringResource(R.string.hangman_description, misses),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
        modifier = modifier.size(width = 150.dp, height = 180.dp)
    )
}

@Composable
fun AttemptsIndicator(
    attemptsLeft: Int,
    maxAttempts: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(stringResource(R.string.attempts_left, attemptsLeft))
        LinearProgressIndicator(
            progress = { attemptsLeft.toFloat() / maxAttempts },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun HiddenWord(
    word: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = word,
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun UsedLetters(
    letters: List<Char>,
    modifier: Modifier = Modifier
) {
    val text = if (letters.isEmpty()) "-" else letters.sorted().joinToString(" ")
    Text(
        text = stringResource(R.string.used_letters, text),
        modifier = modifier
    )
}

@Composable
fun LetterInput(
    letter: String,
    isError: Boolean,
    onLetterChange: (String) -> Unit,
    onTryLetter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = letter,
            onValueChange = onLetterChange,
            singleLine = true,
            isError = isError,
            label = { Text(stringResource(R.string.letter_label)) },
            supportingText = {
                if (isError) {
                    Text(stringResource(R.string.letter_repeated))
                }
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onTryLetter() }),
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onTryLetter,
            enabled = letter.isNotEmpty(),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(stringResource(R.string.try_letter))
        }
    }
}

@Composable
fun OutcomeCard(
    state: GameUiState,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.outcome == RoundOutcome.GUESSED) {
                val points = state.playedWords.lastOrNull()?.points ?: 0
                Text(stringResource(R.string.word_guessed, points))
            } else {
                Text(stringResource(R.string.word_failed, state.currentWord))
            }
            Button(onClick = onNext) {
                Text(
                    stringResource(
                        if (state.isGameOver) R.string.see_result else R.string.next_word
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameContentPreview() {
    AhorcadoTheme {
        GameContent(
            state = GameUiState(
                player = "Dani",
                currentWord = "GATO",
                maskedWord = "G _ T _",
                usedLetters = listOf('G', 'T', 'X'),
                misses = 1,
                score = 25
            ),
            settings = SettingsUiState(),
            userLetter = "",
            onLetterChange = {},
            onTryLetter = {},
            onHint = {},
            onNext = {}
        )
    }
}

@Preview(showBackground = true, locale = "en")
@Composable
fun GameContentFinishedPreview() {
    AhorcadoTheme(darkTheme = true) {
        GameContent(
            state = GameUiState(
                player = "Dani",
                currentWord = "GATO",
                maskedWord = "G A T O",
                usedLetters = listOf('G', 'A', 'T', 'O'),
                misses = 2,
                score = 45,
                playedWords = listOf(PlayedWord("GATO", true, 20)),
                outcome = RoundOutcome.GUESSED
            ),
            settings = SettingsUiState(),
            userLetter = "",
            onLetterChange = {},
            onTryLetter = {},
            onHint = {},
            onNext = {}
        )
    }
}
