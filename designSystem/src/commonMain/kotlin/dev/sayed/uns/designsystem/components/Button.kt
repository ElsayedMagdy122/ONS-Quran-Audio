package dev.sayed.uns.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_loading_circle

@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    shape: Shape = RoundedCornerShape(24.dp),
    contentColor: Color = Theme.color.brand.onPrimary,
    containerColor: Color = Theme.color.brand.primary,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading_transition")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_animation"
    )
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).clip(shape = shape)
            .background(
                if (isEnabled) containerColor else containerColor.copy(alpha = 0.5f)
            )
            .clickable(
                enabled = isEnabled && !isLoading,
                onClick = onClick,
                interactionSource = interactionSource
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = isLoading,
            enter = fadeIn(
                animationSpec = tween(200)
            ) + expandHorizontally(
                animationSpec = tween(300),
                expandFrom = Alignment.Start
            ),
            exit = fadeOut(
                animationSpec = tween(150)
            ) + shrinkHorizontally(
                animationSpec = tween(250),
                shrinkTowards = Alignment.Start
            )
        ) {
            Icon(
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        rotationZ = rotation
                    },
                painter = painterResource(Res.drawable.ic_loading_circle),
                contentDescription = "Loading",
                tint = contentColor
            )
        }
        Text(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            text = text,
            style = Theme.textStyle.label.mediumMedium14,
            color = contentColor
        )
    }
}

@Composable
fun OutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    shape: Shape = RoundedCornerShape(24.dp),
    contentColor: Color = Theme.color.surfaces.onSurface,
    borderColor: Color = Theme.color.surfaces.onSurface.copy(alpha = 0.12f),
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier.fillMaxWidth().sizeIn(minHeight = 48.dp).clip(shape = shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .background(Color.Transparent)
            .clickable(
                enabled = isEnabled,
                onClick = onClick,
                interactionSource = interactionSource
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            text = text,
            style = Theme.textStyle.label.mediumMedium14,
            color = contentColor
        )
    }
}

@Preview
@Composable
fun ButtonPreview() {
    UNSTheme(isDarkTheme = true) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                text = "Primary Button",
                onClick = {}
            )
            Button(
                text = "Loading Button",
                isLoading = true,
                onClick = {}
            )
            Button(
                text = "Disabled Button",
                isEnabled = false,
                onClick = {}
            )
        }
    }
}

@Preview
@Composable
fun OutlinedButtonPreview() {
    UNSTheme(isDarkTheme = true) {
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                text = "Continue as a guest",
                onClick = {}
            )
        }
    }
}