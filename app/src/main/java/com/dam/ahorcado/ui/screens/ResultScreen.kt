package com.dam.ahorcado.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.PlayedWord
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel

@Composable
fun ResultScreen(
    player: String,
    score: Int,
    gameViewModel: GameViewModel,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gameUiState by gameViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val subject = stringResource(R.string.share_subject)
    val text = stringResource(R.string.share_text, player, score)
    val chooserTitle = stringResource(R.string.share_chooser)

    ResultContent(
        player = player,
        score = score,
        playedWords = gameUiState.playedWords,
        onShare = { shareResult(context, subject, text, chooserTitle) },
        onPlayAgain = onPlayAgain,
        modifier = modifier
    )
}

@Composable
fun ResultContent(
    player: String,
    score: Int,
    playedWords: List<PlayedWord>,
    onShare: () -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.result_player, player),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.result_score, score),
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }
        Text(
            text = stringResource(R.string.result_summary),
            style = MaterialTheme.typography.titleMedium
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(playedWords) { played ->
                PlayedWordRow(played)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null)
                Text(
                    text = stringResource(R.string.share_result),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Button(onClick = onPlayAgain, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.play_again))
            }
        }
    }
}

@Composable
fun PlayedWordRow(
    played: PlayedWord,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = played.word,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (played.guessed) {
                    stringResource(R.string.summary_guessed, played.points)
                } else {
                    stringResource(R.string.summary_failed)
                }
            )
        }
    }
}

private fun shareResult(context: Context, subject: String, text: String, chooserTitle: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}

@Preview(showBackground = true)
@Composable
fun ResultContentPreview() {
    AhorcadoTheme {
        ResultContent(
            player = "Dani",
            score = 85,
            playedWords = listOf(
                PlayedWord("GATO", true, 40),
                PlayedWord("ELEFANTE", false, 0),
                PlayedWord("LOBO", true, 45)
            ),
            onShare = {},
            onPlayAgain = {}
        )
    }
}
