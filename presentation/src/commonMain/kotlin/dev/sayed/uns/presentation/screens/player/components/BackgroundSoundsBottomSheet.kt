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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Chip
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.background_sounds
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.ic_sleep_timer_24
import uns.presentation.generated.resources.premium

data class BackgroundSoundCategory(
    val id: String,
    val title: String
)

val soundCategories = listOf(
    BackgroundSoundCategory("all", "الكل"),
    BackgroundSoundCategory("rain", "أمطار وطقس 🌧️"),
    BackgroundSoundCategory("nature", "طبيعة وحيوانات 🌿"),
    BackgroundSoundCategory("ambience", "أجواء وهدوء 🕯️")
)

data class BackgroundThemeItem(
    val id: String,
    val title: String,
    val categoryId: String,
    val isPremium: Boolean = false
)

val backgroundThemesList = listOf(
    BackgroundThemeItem("none", "بدون صوت", "all"),
    BackgroundThemeItem("rain", "أمطار غزيرة", "rain"),
    BackgroundThemeItem("thunder", "رعد وعواصف", "rain", isPremium = true),
    BackgroundThemeItem("wind", "رياح هادئة", "rain", isPremium = true),
    BackgroundThemeItem("river", "خرير المياه", "nature", isPremium = true),
    BackgroundThemeItem("wave", "أمواج البحر", "nature", isPremium = true),
    BackgroundThemeItem("bird", "تغريد الطيور", "nature", isPremium = true),
    BackgroundThemeItem("whale", "صوت الحوت", "nature", isPremium = true),
    BackgroundThemeItem("crickets", "صرار الليل", "nature", isPremium = true),
    BackgroundThemeItem("owl", "صوت البومة", "nature", isPremium = true),
    BackgroundThemeItem("fire", "دفيء النار", "ambience", isPremium = true),
    BackgroundThemeItem("cat", "خرخرة القط", "ambience", isPremium = true),
    BackgroundThemeItem("train", "صوت القطار", "ambience", isPremium = true)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundSoundsBottomSheet(
    isBottomSheetOpen: Boolean,
    selectedThemeId: String,
    onThemeSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    isSubscribed: Boolean = true,
    onOpenSubscription: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("all") }

    val filteredList = remember(selectedCategory) {
        if (selectedCategory == "all") {
            backgroundThemesList
        } else {
            backgroundThemesList.filter { it.categoryId == selectedCategory || it.id == "none" }
        }
    }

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

            Spacer(modifier = Modifier.height(16.dp))

            // Category Chips Row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(soundCategories) { category ->
                    Chip(
                        title = category.title,
                        isSelected = selectedCategory == category.id,
                        onClick = { selectedCategory = category.id }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid of Sound Items
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                items(filteredList) { item ->
                    val isSelected = item.id == selectedThemeId
                    val isLocked = item.isPremium && !isSubscribed

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) Theme.color.brand.primary.copy(alpha = 0.2f)
                                else Theme.color.surfaces.surfaceContainer
                            )
                            .clickable {
                                if (isLocked) {
                                    onOpenSubscription()
                                } else {
                                    onThemeSelected(item.id)
                                }
                            }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLocked) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_lock),
                                contentDescription = "Locked",
                                tint = Theme.color.brand.primary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.TopEnd)
                            )
                        } else if (isSelected) {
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
