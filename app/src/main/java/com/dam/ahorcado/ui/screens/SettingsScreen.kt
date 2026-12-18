package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settings by settingsViewModel.uiState.collectAsState()

    SettingsContent(
        settings = settings,
        onDarkThemeChange = settingsViewModel::setDarkTheme,
        onWordsPerGameChange = settingsViewModel::setWordsPerGame,
        onHintsChange = settingsViewModel::setHintsEnabled,
        onShowCategoryChange = settingsViewModel::setShowCategory,
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    settings: SettingsUiState,
    onDarkThemeChange: (Boolean) -> Unit,
    onWordsPerGameChange: (Int) -> Unit,
    onHintsChange: (Boolean) -> Unit,
    onShowCategoryChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SwitchSetting(
            label = stringResource(R.string.dark_theme),
            checked = settings.darkTheme,
            onCheckedChange = onDarkThemeChange
        )
        WordsPerGameSetting(
            selected = settings.wordsPerGame,
            onSelected = onWordsPerGameChange
        )
        SwitchSetting(
            label = stringResource(R.string.hints_enabled),
            checked = settings.hintsEnabled,
            onCheckedChange = onHintsChange
        )
        CheckboxSetting(
            label = stringResource(R.string.show_category),
            checked = settings.showCategory,
            onCheckedChange = onShowCategoryChange
        )
    }
}

@Composable
fun SwitchSetting(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun WordsPerGameSetting(
    selected: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.words_per_game),
            style = MaterialTheme.typography.bodyLarge
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            listOf(5, 10).forEach { option ->
                RadioButton(
                    selected = selected == option,
                    onClick = { onSelected(option) }
                )
                Text(
                    text = option.toString(),
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        }
    }
}

@Composable
fun CheckboxSetting(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsContentPreview() {
    AhorcadoTheme {
        SettingsContent(
            settings = SettingsUiState(),
            onDarkThemeChange = {},
            onWordsPerGameChange = {},
            onHintsChange = {},
            onShowCategoryChange = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "en")
@Composable
fun SettingsContentDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        SettingsContent(
            settings = SettingsUiState(darkTheme = true),
            onDarkThemeChange = {},
            onWordsPerGameChange = {},
            onHintsChange = {},
            onShowCategoryChange = {}
        )
    }
}
