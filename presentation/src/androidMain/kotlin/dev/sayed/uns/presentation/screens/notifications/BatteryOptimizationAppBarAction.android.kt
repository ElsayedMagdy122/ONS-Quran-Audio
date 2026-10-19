package dev.sayed.uns.presentation.screens.notifications

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
actual fun BatteryOptimizationAppBarAction(onClick: () -> Unit) {
    Icon(
        modifier = Modifier
            .size(24.dp)
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        painter = painterResource(Res.drawable.ic_warning),
        contentDescription = "Battery Optimization",
        tint = Theme.color.system.warning
    )
}
