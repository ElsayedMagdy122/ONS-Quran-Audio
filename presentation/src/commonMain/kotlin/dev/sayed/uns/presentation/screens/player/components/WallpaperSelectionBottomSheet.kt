package dev.sayed.uns.presentation.screens.player.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import uns.presentation.generated.resources.choose_wallpaper
import uns.presentation.generated.resources.confirm
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.img_search_no_result_dark
import uns.presentation.generated.resources.img_search_no_result_light
import uns.presentation.generated.resources.no_wallpapers
import uns.presentation.generated.resources.no_wallpapers_description
import uns.presentation.generated.resources.search_placeholder
import uns.presentation.generated.resources.wallpaper_label
import uns.presentation.generated.resources.wallpaper_subtitle
import kotlin.math.cos
import kotlin.math.sin

data class WallpaperItem(
    val id: String,
    val title: String = "",
    val category: String = "الكل",
    val imageUrl: String,
    val isVideo: Boolean = false,
    val isFree: Boolean = false,
    val isDownloaded: Boolean = false,
    val aspectRatio: Float = 1.0f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperSelectionBottomSheet(
    isBottomSheetOpen: Boolean,
    selectedWallpaperUrl: String?,
    onWallpaperSelected: (String?) -> Unit,
    onDismiss: () -> Unit,
    wallpapers: List<WallpaperItem> = emptyList(),
    isLoading: Boolean = false,
    isSubscribed: Boolean = false,
    onOpenSubscription: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }

    val imageWallpapers = remember(wallpapers) {
        wallpapers.filter { !it.isVideo }
    }

    val categories = remember(imageWallpapers) {
        val dynamicCategories = imageWallpapers.map { it.category }.filter { it.isNotBlank() }.distinct()
        if (dynamicCategories.isNotEmpty()) {
            (listOf("الكل") + dynamicCategories).distinct()
        } else {
            listOf("الكل")
        }
    }

    val filteredWallpapers = remember(imageWallpapers, selectedCategory, searchQuery) {
        val categoryFiltered = if (selectedCategory == "الكل") imageWallpapers
        else imageWallpapers.filter { it.category == selectedCategory }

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
            // Header: Title, Subtitle, Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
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

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = stringResource(Res.string.choose_wallpaper),
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.wallpaper_subtitle),
                        style = Theme.textStyle.label.smallRegular12,
                        color = Theme.color.surfaces.onSurfaceVariant
                    )
                }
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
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

            // Staggered Grid with dynamic card heights and shimmer loading / empty state
            val placeholderRatios = listOf(0.85f, 1.25f, 1.10f, 0.75f, 1.30f, 0.90f)

            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalItemSpacing = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp)
            ) {
                if (isLoading && imageWallpapers.isEmpty()) {
                    // Shimmer loading placeholders
                    items(6) { index ->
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
                } else if (filteredWallpapers.isEmpty()) {
                    // Empty State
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
                    items(filteredWallpapers) { item ->
                        val isSelected = item.imageUrl == selectedWallpaperUrl
                        val isLocked = !item.isFree && !isSubscribed
                        var isImageLoading by remember { mutableStateOf(true) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(item.aspectRatio)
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
                                        onWallpaperSelected(item.imageUrl)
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
                                        text = "مجاني",
                                        style = Theme.textStyle.body.smallRegular10.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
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
                                        contentDescription = "Locked Wallpaper",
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

            // Option for Original Background
            val isOriginalSelected = selectedWallpaperUrl.isNullOrEmpty() || selectedWallpaperUrl == "original"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .then(
                        if (isOriginalSelected) {
                            Modifier.border(
                                width = 2.dp,
                                color = Theme.color.brand.primary,
                                shape = RoundedCornerShape(16.dp)
                            )
                        } else Modifier
                    )
                    .clickable { onWallpaperSelected("original") }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isOriginalSelected) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_check_circle),
                            contentDescription = null,
                            tint = Theme.color.brand.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(20.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.wallpaper_label),
                            style = Theme.textStyle.label.mediumMedium14,
                            color = Theme.color.surfaces.onSurface
                        )
                        NoBackgroundIcon()
                    }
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

@Composable
private fun NoBackgroundIcon() {
    val contentColor = Theme.color.surfaces.onSurface
    Canvas(modifier = Modifier.size(20.dp)) {
        val strokeWidth = 2.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2f
        drawCircle(
            color = contentColor,
            radius = radius,
            style = Stroke(width = strokeWidth)
        )
        val angle = 45f * (kotlin.math.PI.toFloat() / 180f)
        val dx = radius * cos(angle)
        val dy = radius * sin(angle)
        drawLine(
            color = contentColor,
            start = Offset(center.x - dx, center.y + dy),
            end = Offset(center.x + dx, center.y - dy),
            strokeWidth = strokeWidth
        )
    }
}
