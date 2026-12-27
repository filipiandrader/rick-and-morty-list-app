package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.AppError

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            Modifier.semantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
        )
    }
}

@Composable
fun ErrorState(error: AppError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageState(
        title = stringResource(R.string.error_title),
        message = stringResource(error.messageRes),
        modifier = modifier,
    ) {
        Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

@Composable
fun MessageState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
            action()
        }
    }
}

@PreviewLightDark
@Composable
private fun LoadingStatePreview() {
    PreviewSurface {
        LoadingState(Modifier.height(200.dp))
    }
}

private class ErrorProvider : PreviewParameterProvider<AppError> {
    override val values = AppError.entries.asSequence()
}

@PreviewLightDark
@Composable
private fun ErrorStatePreview(@PreviewParameter(ErrorProvider::class) error: AppError) {
    PreviewSurface {
        ErrorState(error = error, onRetry = {}, modifier = Modifier.height(320.dp))
    }
}

@PreviewLightDark
@Composable
private fun MessageStatePreview() {
    PreviewSurface {
        MessageState(
            title = stringResource(R.string.list_empty_title),
            message = stringResource(R.string.list_empty_message),
            modifier = Modifier.height(320.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun MessageStateWithActionPreview() {
    PreviewSurface {
        MessageState(
            title = "Um título bem longo para verificar a quebra de linha",
            message = "Uma mensagem longa o bastante para ocupar várias linhas e mostrar " +
                "como o texto fica centralizado em telas estreitas.",
            modifier = Modifier.height(400.dp),
        ) {
            Button(onClick = {}) { Text(stringResource(R.string.action_retry)) }
        }
    }
}
