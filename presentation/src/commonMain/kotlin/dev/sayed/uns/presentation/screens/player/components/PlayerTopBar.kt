package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow_left_24
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected

@Composable
fun PlayerTopBar(
    title: String,
    swipeFraction: Float,
    isFavorite: Boolean,
    isDataLoaded: Boolean,
    onFavoriteClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasCustomBackground: Boolean = false
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(isFavorite) {
        scale.snapTo(0.75f)
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val contentColor = if (hasCustomBackground) Color.White else Theme.color.surfaces.onSurface

    AppBar(
        modifier = modifier,
        onBackClick = onBackClick,
        backIcon = Res.drawable.ic_arrow_left_24,
        contentColor = contentColor,
        titleContent = {
            Text(
                text = title,
                style = Theme.textStyle.title.largeBold16,
                color = contentColor,
                modifier = Modifier.graphicsLayer(
                    alpha = (swipeFraction * 2f - 1f).coerceIn(0f, 1f),
                    translationY = (1f - swipeFraction) * 20f
                )
            )
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = isDataLoaded,
                    enter = fadeIn(animationSpec = tween(durationMillis = 300)) + scaleIn(
                        initialScale = 0.8f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ),
                    exit = fadeOut(animationSpec = tween(durationMillis = 200))
                ) {
                    // Favorite Heart Icon - 24dp
                    Icon(
                        painter = painterResource(
                            if (isFavorite) Res.drawable.ic_heart_selected
                            else Res.drawable.ic_heart_not_selected
                        ),
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Theme.color.system.onErrorContainer else contentColor,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = scale.value
                                scaleY = scale.value
                            }
                            .clickable { onFavoriteClick() }
                    )
                }
            }
        }
    )
}

@Preview
@Composable
private fun PlayerTopBarPreview() {
    UNSTheme(isDarkTheme = true) {
        PlayerTopBar(
            title = "سورة الفاتحة",
            swipeFraction = 1f,
            isFavorite = true,
            isDataLoaded = true,
            onFavoriteClick = {},
            onBackClick = {}
        )
    }
}
