package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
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
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.InputField
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.modifiers.shimmer
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.StateMessage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.background_sounds
import uns.presentation.generated.resources.confirm
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.ic_play_24
import uns.presentation.generated.resources.img_search_no_result_dark
import uns.presentation.generated.resources.img_search_no_result_light
import uns.presentation.generated.resources.no_wallpapers
import uns.presentation.generated.resources.no_wallpapers_description
import uns.presentation.generated.resources.search_placeholder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundSoundsBottomSheet(
    isBottomSheetOpen: Boolean,
    selectedThemeId: String?,
    onThemeSelected: (String?) -> Unit,
    onDismiss: () -> Unit,
    wallpapers: List<WallpaperItem> = emptyList(),
    isLoading: Boolean = false,
    isSubscribed: Boolean = false,
    onOpenSubscription: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }

    val videoAtmospheres = remember(wallpapers) {
        wallpapers.filter { it.isVideo }
    }

    val categories = remember(videoAtmospheres) {
        val dynamicCategories = videoAtmospheres.map { it.category }.filter { it.isNotBlank() }.distinct()
        if (dynamicCategories.isNotEmpty()) {
            (listOf("الكل") + dynamicCategories).distinct()
        } else {
            listOf("الكل")
        }
    }

    val filteredAtmospheres = remember(videoAtmospheres, selectedCategory, searchQuery) {
        val categoryFiltered = if (selectedCategory == "الكل") videoAtmospheres
        else videoAtmospheres.filter { it.category == selectedCategory }

        if (searchQuery.isBlank()) categoryFiltered
        else categoryFiltered.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true)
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
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Theme.color.surfaces.surfaceContainer)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✕",
                        style = Theme.textStyle.label.mediumMedium14,
                        color = Theme.color.surfaces.onSurface
                    )
                }

                Text(
                    text = stringResource(Res.string.background_sounds),
                    style = Theme.textStyle.headline.largeBold18,
                    color = Theme.color.surfaces.onSurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Input Field
            InputField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(Res.string.search_placeholder),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) Theme.color.brand.primary else Theme.color.surfaces.surfaceContainer)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            style = Theme.textStyle.body.mediumMedium12,
                            color = if (isSelected) Color.White else Theme.color.surfaces.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Staggered Grid of Atmosphere Video Items
            val placeholderRatios = listOf(1.0f, 1.2f, 0.9f, 1.1f)

            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalItemSpacing = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp)
            ) {
                if (isLoading && videoAtmospheres.isEmpty()) {
                    items(4) { index ->
                        val ratio = placeholderRatios[index % placeholderRatios.size]
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio)
                                .clip(RoundedCornerShape(20.dp))
                                .shimmer(
                                    visible = true,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        )
                    }
                } else if (filteredAtmospheres.isEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine) {
                        val isDark = Theme.isDark
                        val illustration = if (isDark) {
                            Res.drawable.img_search_no_result_dark
                        } else {
                            Res.drawable.img_search_no_result_light
                        }

                        StateMessage(
                            imageDrawable = illustration,
                            title = stringResource(Res.string.no_wallpapers),
                            description = stringResource(Res.string.no_wallpapers_description),
                            width = 160.dp,
                            height = 130.dp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    items(filteredAtmospheres) { item ->
                        val isSelected = item.imageUrl == selectedThemeId
                        val isLocked = !item.isFree && !isSubscribed
                        var isImageLoading by remember { mutableStateOf(true) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (item.aspectRatio > 0f) item.aspectRatio else 1.0f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Theme.color.surfaces.surfaceContainer)
                                .then(
                                    if (isImageLoading) {
                                        Modifier.shimmer(
                                            visible = true,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                    } else Modifier
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 2.5.dp,
                                            color = Theme.color.brand.primary,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                    } else Modifier
                                )
                                .clickable {
                                    if (isLocked) {
                                        onOpenSubscription()
                                    } else {
                                        onThemeSelected(item.imageUrl)
                                    }
                                }
                        ) {
                            Image(
                                model = item.imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                onLoading = { isImageLoading = true },
                                onSuccess = { isImageLoading = false },
                                onError = { isImageLoading = false }
                            )

                            // Free Badge
                            if (item.isFree) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF2E7D32))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.free_label),
                                        style = Theme.textStyle.body.smallRegular10.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }

                            // Video Indicator Badge
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_play_24),
                                    contentDescription = "فيديو",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            if (isLocked) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Theme.color.surfaces.surface.copy(alpha = 0.85f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_lock),
                                        contentDescription = "Locked Atmosphere",
                                        tint = Theme.color.brand.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Theme.color.brand.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_check_circle),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Option for No Atmosphere / None
            val isNoneSelected = selectedThemeId.isNullOrEmpty() || selectedThemeId == "none"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .then(
                        if (isNoneSelected) {
                            Modifier.border(
                                width = 2.dp,
                                color = Theme.color.brand.primary,
                                shape = RoundedCornerShape(16.dp)
                            )
                        } else Modifier
                    )
                    .clickable { onThemeSelected("none") }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isNoneSelected) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_check_circle),
                            contentDescription = null,
                            tint = Theme.color.brand.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(20.dp))
                    }

                    Text(
                        text = stringResource(Res.string.no_ambient_sound),
                        style = Theme.textStyle.label.mediumMedium14,
                        color = Theme.color.surfaces.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Done Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(Theme.color.brand.primary)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.confirm),
                    style = Theme.textStyle.headline.largeBold18,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
