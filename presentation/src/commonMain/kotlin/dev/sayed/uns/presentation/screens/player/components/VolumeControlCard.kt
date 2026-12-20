package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.*
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme

@Composable
fun VolumeControlCard(
    isVisible: Boolean,
    quranVolume: Float,
    backgroundVolume: Float,
    onQuranVolumeChange: (Float) -> Unit,
    onBackgroundVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    // Immersive dark container background matching Figma #1A162F
    val cardBackground = Color(0xFF1A162F)

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(300)) + expandVertically(tween(300)),
        exit = fadeOut(tween(300)) + shrinkVertically(tween(300)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cardBackground)
                .padding(16.dp)
        ) {
            // صوت القرآن (Quran Volume with percentage e.g. 86%)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${(quranVolume * 100).toInt()}%",
                    style = Theme.textStyle.label.smallRegular12,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = stringResource(Res.string.quran_volume),
                    style = Theme.textStyle.title.largeBold14,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Slider(
                value = quranVolume,
                onValueChange = onQuranVolumeChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = Theme.color.brand.primary,
                    activeTrackColor = Theme.color.brand.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // أصوات الطبيعة (Background Sound Volume with percentage e.g. 28%)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${(backgroundVolume * 100).toInt()}%",
                    style = Theme.textStyle.label.smallRegular12,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = stringResource(Res.string.nature_volume),
                    style = Theme.textStyle.title.largeBold14,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Slider(
                value = backgroundVolume,
                onValueChange = onBackgroundVolumeChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = Theme.color.brand.primary,
                    activeTrackColor = Theme.color.brand.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
