package dev.sayed.uns.designsystem.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.modifiers.dropShadow
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_saved_successfully

enum class SnackbarStyle {
    SUCCESS,
    ERROR,
    WARNING,
    INFO,
    UNDO
}

@Composable
fun Snackbar(
    message: String?,
    style: SnackbarStyle,
    modifier: Modifier = Modifier,
    actionText: String? = if (style == SnackbarStyle.UNDO) "تراجع" else null,
    onActionClick: (() -> Unit)? = null
) {
    val bgColor = when (style) {
        SnackbarStyle.ERROR -> Theme.color.system.errorContainer
        SnackbarStyle.WARNING -> Theme.color.warning.warning.copy(alpha = 0.2f)
        else -> Theme.color.surfaces.surfaceContainer
    }
    val contentColor = when (style) {
        SnackbarStyle.ERROR -> Theme.color.system.onErrorContainer
        else -> Theme.color.surfaces.onSurface
    }
    val iconTint = when (style) {
        SnackbarStyle.ERROR -> listOf(Theme.color.system.onErrorContainer, Theme.color.system.onErrorContainer)
        SnackbarStyle.WARNING -> listOf(Theme.color.warning.warning, Theme.color.warning.warning)
        else -> Theme.color.gradients.primary
    }

    Snackbar(
        message = message,
        modifier = modifier,
        backgroundColor = bgColor,
        contentColor = contentColor,
        iconTint = iconTint,
        actionText = actionText,
        onActionClick = onActionClick
    )
}

@Composable
fun Snackbar(
    message: String?,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Theme.color.surfaces.surfaceContainer,
    contentColor: Color = Theme.color.surfaces.onSurface,
    shape: Shape = RoundedCornerShape(16.dp),
    iconPainter: Painter = painterResource(Res.drawable.ic_saved_successfully),
    iconTint: List<Color> = Theme.color.gradients.primary,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val visible = !message.isNullOrEmpty()
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            initialOffsetY = { -it }
        ) + fadeIn(animationSpec = tween(300)),
        exit = slideOutVertically(
            animationSpec = tween(250),
            targetOffsetY = { -it }
        ) + fadeOut(animationSpec = tween(200)),
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(
                shape = shape,
                color = Theme.color.system.dropShadow,
                blur = 16.dp,
                offsetY = 4.dp,
                offsetX = 0.dp,
                spread = 0.dp,
                alpha = 0.12f
            )
            .clip(shape)
            .background(backgroundColor)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        if (message != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painter = iconPainter,
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithCache {
                            val brush = Brush.linearGradient(iconTint)
                            onDrawWithContent {
                                drawContent()
                                drawRect(brush = brush, blendMode = BlendMode.SrcIn)
                            }
                        },
                    tint = Color.Unspecified
                )

                Text(
                    text = message,
                    style = Theme.textStyle.label.mediumMedium14,
                    color = contentColor,
                    modifier = Modifier.weight(1f)
                )

                if (!actionText.isNullOrEmpty() && onActionClick != null) {
                    Text(
                        text = actionText,
                        style = Theme.textStyle.title.mediumMedium14,
                        color = if (styleForContent(backgroundColor) == SnackbarStyle.ERROR) Theme.color.system.onErrorContainer else Theme.color.brand.primary,
                        modifier = Modifier
                            .clickable(onClick = onActionClick)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun styleForContent(bgColor: Color): SnackbarStyle {
    return if (bgColor == Color.Red) SnackbarStyle.ERROR else SnackbarStyle.INFO
}

@Preview
@Composable
fun SnackbarSuccessPreview() {
    UNSTheme(isDarkTheme = true) {
        Box(
            modifier = Modifier
                .background(Theme.color.surfaces.surface)
                .padding(16.dp)
        ) {
            Snackbar(
                message = "Successfully added to your collection."
            )
        }
    }
}

@Preview
@Composable
fun SnackbarActionPreview() {
    UNSTheme(isDarkTheme = true) {
        Box(
            modifier = Modifier
                .background(Theme.color.surfaces.surface)
                .padding(16.dp)
        ) {
            Snackbar(
                message = "Item has been deleted",
                actionText = "Undo",
                onActionClick = {}
            )
        }
    }
}
