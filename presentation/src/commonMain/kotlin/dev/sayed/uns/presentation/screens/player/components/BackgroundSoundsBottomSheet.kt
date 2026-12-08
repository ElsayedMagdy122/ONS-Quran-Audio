package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.background_sounds
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_sleep_timer_24
import uns.presentation.generated.resources.premium

data class BackgroundThemeItem(
    val id: String,
    val title: String,
    val isPremium: Boolean = false
)

val backgroundThemesList = listOf(
    BackgroundThemeItem("none", "No sounds"),
    BackgroundThemeItem("rain", "Rain"),
    BackgroundThemeItem("cat", "Cat", isPremium = true),
    BackgroundThemeItem("fire", "Fire", isPremium = true),
    BackgroundThemeItem("owl", "Owl", isPremium = true),
    BackgroundThemeItem("river", "River", isPremium = true),
    BackgroundThemeItem("wave", "Wave", isPremium = true),
    BackgroundThemeItem("whale", "Whale", isPremium = true),
    BackgroundThemeItem("wind", "Wind", isPremium = true),
    BackgroundThemeItem("bird", "Bird", isPremium = true),
    BackgroundThemeItem("crickets", "Crickets", isPremium = true),
    BackgroundThemeItem("thunder", "Thunder", isPremium = true),
    BackgroundThemeItem("train", "Train", isPremium = true)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundSoundsBottomSheet(
    isBottomSheetOpen: Boolean,
    selectedThemeId: String,
    onThemeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheet(
        isVisible = isBottomSheetOpen,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(28.dp))
                Text(
                    text = stringResource(Res.string.background_sounds),
                    style = Theme.textStyle.headline.largeBold18,
                    color = Theme.color.surfaces.onSurface
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Theme.color.surfaces.surfaceContainer)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✕",
                        style = Theme.textStyle.label.mediumMedium12,
                        color = Theme.color.surfaces.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                items(backgroundThemesList) { item ->
                    val isSelected = item.id == selectedThemeId

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) Theme.color.brand.primary.copy(alpha = 0.2f) else Theme.color.surfaces.surfaceContainer)
                            .clickable { onThemeSelected(item.id) }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_check_circle),
                                contentDescription = null,
                                tint = Theme.color.brand.primary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_sleep_timer_24),
                                contentDescription = item.title,
                                tint = if (isSelected) Theme.color.brand.primary else Theme.color.surfaces.onSurface,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.title,
                                style = Theme.textStyle.label.mediumMedium12,
                                color = Theme.color.surfaces.onSurface
                            )
                            if (item.isPremium && !isSelected) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Theme.color.surfaces.surfaceVariant)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.premium),
                                        style = Theme.textStyle.body.smallRegular10,
                                        color = Theme.color.surfaces.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
