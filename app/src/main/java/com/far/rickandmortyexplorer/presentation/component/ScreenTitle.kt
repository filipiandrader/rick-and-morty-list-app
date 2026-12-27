package com.far.rickandmortyexplorer.presentation.component

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.unit.sp

@Composable
fun ScreenTitle(text: String) {
    // encolhe para caber ao lado das ações quando a fonte do aparelho é ampliada
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = 22.sp),
    )
}

@PreviewFontScale
@Composable
private fun ScreenTitlePreview() {
    PreviewSurface {
        ScreenTitle("Personagens")
    }
}
