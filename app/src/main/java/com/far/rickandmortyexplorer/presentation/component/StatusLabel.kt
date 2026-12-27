package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.CharacterStatus

@Composable
fun StatusLabel(status: CharacterStatus, modifier: Modifier = Modifier) {
    val color = when (status) {
        CharacterStatus.ALIVE -> Color(0xFF2E9E5B)
        CharacterStatus.DEAD -> Color(0xFFD64545)
        CharacterStatus.UNKNOWN -> Color(0xFF8A8F98)
    }
    val label = stringResource(status.labelRes)
    val description = stringResource(R.string.status_description, label)
    Row(
        // a cor da bolinha não é lida, então o texto diz do que se trata
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

private class StatusProvider : PreviewParameterProvider<CharacterStatus> {
    override val values = CharacterStatus.entries.asSequence()
}

@PreviewLightDark
@Composable
private fun StatusLabelPreview(@PreviewParameter(StatusProvider::class) status: CharacterStatus) {
    PreviewSurface {
        StatusLabel(status, Modifier.padding(16.dp))
    }
}
