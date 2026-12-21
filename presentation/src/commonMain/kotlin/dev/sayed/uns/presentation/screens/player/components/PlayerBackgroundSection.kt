package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.modifiers.smartBlur
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.uns_app_icon
import kotlin.math.cos
import kotlin.math.sin

private fun isVideoUrl(url: String): Boolean {
    val cleanUrl = url.lowercase().substringBefore("?")
    return cleanUrl.endsWith(".mp4") ||
            cleanUrl.endsWith(".webm") ||
            cleanUrl.endsWith(".m4v") ||
            cleanUrl.endsWith(".mov") ||
            cleanUrl.endsWith(".mkv") ||
            cleanUrl.contains("/videos/") ||
            cleanUrl.contains("video=") ||
            cleanUrl.contains("type=video")
}

@Composable
fun PlayerBackgroundSection(
    imageUrl: String,
    modifier: Modifier = Modifier,
    selectedTheme: String = "none",
    selectedWallpaperUrl: String? = null
) {
    Box(modifier = modifier.fillMaxSize().background(Theme.color.surfaces.surface)) {
        if (!selectedWallpaperUrl.isNullOrEmpty() && selectedWallpaperUrl != "original") {
            CustomWallpaperBackground(wallpaperUrl = selectedWallpaperUrl)
        } else if (!selectedTheme.isNullOrEmpty() && selectedTheme != "none" && (selectedTheme.startsWith("http") || isVideoUrl(selectedTheme))) {
            CustomWallpaperBackground(wallpaperUrl = selectedTheme)
        } else if (selectedTheme == "none") {
            // Design System-based Fluid Ink Background
            DesignSystemFluidBackground()
        } else {
            AmbientThemeBackground(imageUrl = imageUrl)
        }
    }
}

@Composable
private fun CustomWallpaperBackground(wallpaperUrl: String) {
    val isVideo = isVideoUrl(wallpaperUrl)

    Box(modifier = Modifier.fillMaxSize()) {
        // Fluid background underneath while video is buffering
        DesignSystemFluidBackground()

        if (isVideo) {
            BackgroundVideoPlayer(
                videoUrl = wallpaperUrl,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                model = wallpaperUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Dark gradient overlay for optimal contrast and readability of player text and controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.10f),
                            Color.Black.copy(alpha = 0.40f),
                            Color.Black.copy(alpha = 0.40f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun DesignSystemFluidBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "fluid_bg_transition")

    val time1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * kotlin.math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time1"
    )

    val time2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * kotlin.math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time2"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val baseSurface = Theme.color.surfaces.surface
    val primaryBrand = Theme.color.brand.primary
    val surfaceContainer = Theme.color.surfaces.surfaceContainer

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseSurface)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Blob 1: Primary Brand Ink Bleed
            val x1 = width * 0.3f
            val px1 = x1 + sin(time1) * (width * 0.25f)
            val py1 = height * 0.35f + cos(time1) * (height * 0.2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryBrand.copy(alpha = 0.45f),
                        primaryBrand.copy(alpha = 0.1f),
                        Color.Transparent
                    ),
                    center = Offset(px1, py1),
                    radius = (width * 0.7f) * pulse
                ),
                radius = (width * 0.7f) * pulse,
                center = Offset(px1, py1)
            )

            // Blob 2: Surface Container Ink Bleed
            val px2 = width * 0.7f + cos(time2) * (width * 0.3f)
            val py2 = height * 0.65f + sin(time2) * (height * 0.25f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        surfaceContainer.copy(alpha = 0.6f),
                        surfaceContainer.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(px2, py2),
                    radius = (width * 0.8f) / pulse
                ),
                radius = (width * 0.8f) / pulse,
                center = Offset(px2, py2)
            )
        }
    }
}

@Composable
private fun AmbientThemeBackground(
    imageUrl: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            model = imageUrl.takeIf { it.isNotEmpty() },
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .smartBlur(60.dp),
            placeholder = painterResource(Res.drawable.uns_app_icon),
            fallback = painterResource(Res.drawable.uns_app_icon),
            error = painterResource(Res.drawable.uns_app_icon)
        )
    }
}

@Preview
@Composable
private fun PlayerBackgroundSectionPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerBackgroundSection(imageUrl = "", selectedTheme = "none")
    }
}
