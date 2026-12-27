package com.far.rickandmortyexplorer.presentation.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    currentMode: ThemeMode,
    onConfirm: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        ThemePickerContent(currentMode = currentMode, onConfirm = onConfirm)
    }
}

@Composable
private fun ThemePickerContent(currentMode: ThemeMode, onConfirm: (ThemeMode) -> Unit) {
    // a escolha só vale depois do Confirmar; fechar o sheet descarta
    var selected by rememberSaveable { mutableStateOf(currentMode) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // com fonte ampliada ou em paisagem as opções não cabem sem rolagem
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.theme_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        Column(Modifier.selectableGroup()) {
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .selectable(
                            selected = mode == selected,
                            onClick = { selected = mode },
                            role = Role.RadioButton,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = mode == selected, onClick = null)
                    Text(stringResource(mode.labelRes), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Button(onClick = { onConfirm(selected) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_confirm))
        }
    }
}

@get:StringRes
private val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }

private class ThemeModeProvider : PreviewParameterProvider<ThemeMode> {
    override val values = ThemeMode.entries.asSequence()
}

@PreviewLightDark
@Composable
private fun ThemePickerContentPreview(
    @PreviewParameter(ThemeModeProvider::class) mode: ThemeMode,
) {
    PreviewSurface {
        ThemePickerContent(currentMode = mode, onConfirm = {})
    }
}

@PreviewFontScale
@Composable
private fun ThemePickerFontScalePreview() {
    PreviewSurface {
        ThemePickerContent(currentMode = ThemeMode.SYSTEM, onConfirm = {})
    }
}
