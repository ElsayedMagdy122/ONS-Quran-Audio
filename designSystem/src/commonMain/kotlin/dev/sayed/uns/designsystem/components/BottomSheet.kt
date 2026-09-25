package dev.sayed.uns.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import dev.sayed.uns.designsystem.theme.Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Theme.color.surfaces.surface,
    scrimColor: Color = Theme.color.surfaces.onSurfaceAt4,
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val maxHeightDp = maxHeight.value
        var bottomSheetHeightDp by remember { mutableFloatStateOf(maxHeightDp * 0.95f) }
        var contentHeight by remember { mutableFloatStateOf(maxHeightDp - 40) }
        val animatedScrimColor by animateColorAsState(
            targetValue = if (isVisible) scrimColor else Color.Transparent,
            animationSpec = tween(500)
        )

        BackHandler(enabled = isVisible, onBack = onDismiss)

        LaunchedEffect(isVisible) {
            if (isVisible) {
                delay(50)
                bottomSheetHeightDp = minOf(contentHeight + 40, maxHeightDp)
            } else {
                delay(500)
                bottomSheetHeightDp = maxHeightDp
                contentHeight = maxHeightDp - 40
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    other = if (isVisible) Modifier
                        .background(animatedScrimColor)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = onDismiss
                        )
                    else Modifier
                )
        ) {
            AnimatedVisibility(
                modifier = Modifier.align(Alignment.BottomCenter),
                visible = isVisible,
                enter = slideInVertically(
                    animationSpec = tween(
                        durationMillis = 500, delayMillis = 100
                    ), initialOffsetY = { it }),
                exit = slideOutVertically(animationSpec = tween(500), targetOffsetY = { 2 * it }),
            ) {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .height(bottomSheetHeightDp.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(containerColor)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = { }),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectVerticalDragGestures { _, dragAmount ->
                                    val displacement = with(density) { dragAmount.toDp().value }
                                    val canBottomSheetExpand = bottomSheetHeightDp - contentHeight < 40
                                    if (displacement < 0 && !canBottomSheetExpand) return@detectVerticalDragGestures
                                    bottomSheetHeightDp = minOf(
                                        maxHeightDp, bottomSheetHeightDp - displacement
                                    )
                                    if (bottomSheetHeightDp < 150) onDismiss()
                                }
                            }, contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 16.dp)
                                .size(36.dp, 4.dp)
                                .background(
                                    color = Theme.color.surfaces.surfaceVariant, shape = CircleShape
                                )
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize()
                            .onGloballyPositioned {
                                contentHeight = with(density) { it.size.height.toDp().value }
                            },
                        content = content
                    )
                }
            }
        }
    }
}
