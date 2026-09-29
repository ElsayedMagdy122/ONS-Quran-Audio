package dev.sayed.uns.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme

@Composable
fun BoxScope.BlurredCircle() {
    Box(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .size(230.dp)
            .align(Alignment.TopEnd)
            .blur(264.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
            .background(
                color = Theme.color.surfaces.onSurfaceAt5,
                shape = CircleShape
            )
    ) {

    }

}