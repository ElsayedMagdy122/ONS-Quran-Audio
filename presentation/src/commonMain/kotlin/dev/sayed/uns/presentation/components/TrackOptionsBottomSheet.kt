package dev.sayed.uns.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.add_to_favorites
import uns.presentation.generated.resources.add_to_playlist
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_heart_selected
import uns.presentation.generated.resources.ic_playlist_24
import uns.presentation.generated.resources.ic_quran_24
import uns.presentation.generated.resources.remove_from_favorites

@Composable
fun TrackOptionsBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onAddToFavoriteClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false
) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = {
                        onAddToFavoriteClick()
                        onDismiss()
                    })
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(if (isFavorite) Res.drawable.ic_heart_selected else Res.drawable.ic_heart_not_selected),
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Theme.color.system.onErrorContainer else Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (isFavorite) stringResource(Res.string.remove_from_favorites) else stringResource(Res.string.add_to_favorites),
                    style = Theme.textStyle.title.mediumMedium16,
                    color = Theme.color.surfaces.onSurface
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .noRippleClickable {
                        onAddToPlaylistClick()
                        onDismiss()
                    }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_playlist_24),
                    contentDescription = "Playlist",
                    tint = Theme.color.surfaces.onSurface,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(Res.string.add_to_playlist),
                    style = Theme.textStyle.title.mediumMedium16,
                    color = Theme.color.surfaces.onSurface
                )
            }
        }
    }
}
