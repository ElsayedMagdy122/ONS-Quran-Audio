package dev.sayed.uns.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_plus_add

@Composable
fun PlaylistSelectionBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    playlists: List<PlaylistSelectionItem>,
    onCreateNewListClick: () -> Unit,
    onPlaylistClick: (playlistId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var loadingPlaylistId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(playlists) {
        loadingPlaylistId = null
    }

    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Create a new list option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCreateNewListClick)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_plus_add),
                        contentDescription = "Create new list",
                        tint = Theme.color.brand.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Create a new list",
                    style = Theme.textStyle.title.mediumMedium16,
                    color = Theme.color.brand.primary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Playlists list
            playlists.forEach { playlist ->
                val isLoading = loadingPlaylistId == playlist.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = {
                            loadingPlaylistId = playlist.id
                            onPlaylistClick(playlist.id)
                        })
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = playlist.title,
                        style = Theme.textStyle.title.mediumMedium16,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Theme.color.brand.primary
                            )
                        } else if (playlist.isAdded) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_check_circle),
                                contentDescription = "Added",
                                tint = Theme.color.brand.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Theme.color.surfaces.surfaceContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_plus_add),
                                    contentDescription = "Add",
                                    tint = Theme.color.surfaces.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
