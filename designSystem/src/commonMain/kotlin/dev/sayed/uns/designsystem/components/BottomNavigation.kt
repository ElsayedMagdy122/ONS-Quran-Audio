package dev.sayed.uns.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.modifiers.dropShadow
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_home_not_selected
import uns.designsystem.generated.resources.ic_home_selected
import uns.designsystem.generated.resources.ic_library_not_selected
import uns.designsystem.generated.resources.ic_library_selected
import uns.designsystem.generated.resources.ic_more_not_selected
import uns.designsystem.generated.resources.ic_more_selected
import uns.designsystem.generated.resources.ic_search_not_selected
import uns.designsystem.generated.resources.ic_search_selected

@Composable
fun BottomNavigation(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .dropShadow(
                shape = RectangleShape,
                color = Theme.color.system.dropShadow,
                offsetX = 0.dp,
                offsetY = (-1).dp,
                blur = 12.dp,
                spread = 0.dp,
                alpha = 0.06f
            )
            .background(color = Theme.color.surfaces.surface)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(74.dp)
            .fillMaxWidth()
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
fun RowScope.BottomNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    unColoredIcon: DrawableResource,
    coloredIcon: DrawableResource,
    label: String,
    modifier: Modifier = Modifier
) {
    val iconRes = if (selected) coloredIcon else unColoredIcon

    // Smooth glow alpha transition
    val glowAlpha by animateFloatAsState(
        targetValue = if (selected) 0.15f else 0f,
        animationSpec = tween(450, easing = EaseInOut)
    )

    val brandPrimary = Theme.color.brand.primary
    val labelColor by animateColorAsState(
        targetValue = if (selected)
            brandPrimary
        else
            Theme.color.surfaces.onSurfaceVariant,
        animationSpec = tween(450, easing = EaseInOut)
    )

    val gradientColors = Theme.color.gradients.primary

    Column(
        modifier = modifier
            .weight(1f)
            .height(74.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .drawBehind {
                    if (glowAlpha > 0f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    brandPrimary.copy(alpha = glowAlpha),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.minDimension / 1.2f
                            ),
                            radius = size.minDimension / 1.2f
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = iconRes,
                transitionSpec = {
                    (fadeIn(tween(450))).togetherWith(fadeOut(tween(450)))
                },
                label = "Icon Animation"
            ) { targetIcon ->
                val gradientBrush = Brush.linearGradient(gradientColors)
                Icon(
                    modifier = Modifier
                        .size(24.dp)
                        .let {
                            if (selected) {
                                it.graphicsLayer(alpha = 0.99f)
                                    .drawWithContent {
                                        drawContent()
                                        drawRect(
                                            brush = gradientBrush,
                                            blendMode = BlendMode.SrcIn
                                        )
                                    }
                            } else it
                        },
                    painter = painterResource(targetIcon),
                    contentDescription = label,
                    tint = if (selected) Color.White else labelColor
                )
            }
        }
        Text(
            text = label,
            color = labelColor,
            style = Theme.textStyle.label.smallRegular12
        )
    }
}

data class BottomNavItem(
    val unColoredIcon: DrawableResource,
    val coloredIcon: DrawableResource,
    val label: String
)

@Preview
@Composable
fun BottomNavigationPreview() {
    val items = listOf(
        BottomNavItem(Res.drawable.ic_home_not_selected, Res.drawable.ic_home_selected, "Home"),
        BottomNavItem(Res.drawable.ic_search_not_selected, Res.drawable.ic_search_selected, "Search"),
        BottomNavItem(Res.drawable.ic_library_not_selected, Res.drawable.ic_library_selected, "Library"),
        BottomNavItem(Res.drawable.ic_more_not_selected, Res.drawable.ic_more_selected, "More")
    )

    UNSTheme(isDarkTheme = true) {
        Column(
            modifier = Modifier.background(Theme.color.surfaces.surface),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.indices.forEach { selectedIndex ->
                BottomNavigation {
                    items.forEachIndexed { index, item ->
                        BottomNavigationItem(
                            selected = index == selectedIndex,
                            onClick = { },
                            unColoredIcon = item.unColoredIcon,
                            coloredIcon = item.coloredIcon,
                            label = item.label
                        )
                    }
                }
            }
        }
    }
}
