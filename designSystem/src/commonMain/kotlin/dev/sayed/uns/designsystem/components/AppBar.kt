package dev.sayed.uns.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_back_arrow
import uns.designsystem.generated.resources.ic_more_selected
import uns.designsystem.generated.resources.ic_search_selected


@Composable
fun AppBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleContent: (@Composable () -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    backIcon: DrawableResource = Res.drawable.ic_back_arrow,
    contentColor: Color = Theme.color.surfaces.onSurface,
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (onBackClick != null) {
            Icon(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.CenterStart)
                    .graphicsLayer {
                        if (isRtl) {
                            scaleX = -1f
                        }
                    }
                    .clickable(
                        onClick = onBackClick,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ),
                painter = painterResource(backIcon),
                contentDescription = "Back",
                tint = contentColor
            )
        }

        if (titleContent != null) {
            Box(modifier = Modifier.align(Alignment.Center)) {
                titleContent()
            }
        } else if (title != null) {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = title,
                color = contentColor,
                style = Theme.textStyle.headline.largeBold16
            )
        }

        if (actions != null) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions()
            }
        }
    }
}

@Preview
@Composable
fun UNSTopAppBarPreview() {
    UNSTheme(isDarkTheme = true) {
        Column(
            modifier = Modifier
                .background(Theme.color.surfaces.surface)
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Full AppBar
            AppBar(
                title = "Full App Bar",
                onBackClick = {},
                actions = {
                    Icon(
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(
                                onClick = {},
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ),
                        painter = painterResource(Res.drawable.ic_search_selected),
                        contentDescription = "Search",
                        tint = Theme.color.surfaces.onSurface
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(
                                onClick = {},
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ),
                        painter = painterResource(Res.drawable.ic_more_selected),
                        contentDescription = "More",
                        tint = Theme.color.surfaces.onSurface
                    )
                }
            )

            // Title only
            AppBar(title = "Title Only")

            // Back + Title
            AppBar(
                title = "Back + Title",
                onBackClick = {}
            )

            // Title + Actions
            AppBar(
                title = "Title + Actions",
                actions = {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(Res.drawable.ic_search_selected),
                        contentDescription = "Search",
                        tint = Theme.color.surfaces.onSurface
                    )
                }
            )
        }
    }
}
