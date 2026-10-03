package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.player.RepeatMode
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_repeat_24
import uns.presentation.generated.resources.ic_shuffle_24

@Composable
fun PlayerTrackInfo(
    title: String,
    artist: String,
    shuffleEnabled: Boolean,
    onShuffleClick: () -> Unit,
    repeatMode: RepeatMode,
    onRepeatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repeatScale = remember { Animatable(1f) }
    LaunchedEffect(repeatMode) {
        repeatScale.snapTo(0.75f)
        repeatScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val shuffleScale = remember { Animatable(1f) }
    LaunchedEffect(shuffleEnabled) {
        shuffleScale.snapTo(0.75f)
        shuffleScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val repeatTargetColor =
        if (repeatMode != RepeatMode.OFF) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant
    val shuffleTargetColor =
        if (shuffleEnabled) Theme.color.brand.primary else Theme.color.surfaces.onSurfaceVariant

    val repeatTint by animateColorAsState(
        targetValue = repeatTargetColor,
        animationSpec = tween(300),
        label = "repeat_tint"
    )
    val shuffleTint by animateColorAsState(
        targetValue = shuffleTargetColor,
        animationSpec = tween(300),
        label = "shuffle_tint"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Shuffle Icon
        Icon(
            painter = painterResource(Res.drawable.ic_shuffle_24),
            contentDescription = "Shuffle",
            tint = shuffleTint,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = shuffleScale.value
                    scaleY = shuffleScale.value
                }
                .clickable { onShuffleClick() }
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Center: Title & Artist
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = artist,
                style = Theme.textStyle.body.smallRegular16,
                color = Theme.color.surfaces.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right: Repeat Icon
        Icon(
            painter = painterResource(Res.drawable.ic_repeat_24),
            contentDescription = "Repeat",
            tint = repeatTint,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = repeatScale.value
                    scaleY = repeatScale.value
                }
                .clickable { onRepeatClick() }
        )
    }
}

@Preview
@Composable
private fun PlayerTrackInfoPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerTrackInfo(
            title = "سورة الفاتحة",
            artist = "الشيخ محمود الحصري",
            shuffleEnabled = true,
            onShuffleClick = {},
            repeatMode = RepeatMode.ALL,
            onRepeatClick = {}
        )
    }
}
