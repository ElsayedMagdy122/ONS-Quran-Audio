package dev.sayed.uns.presentation.screens.reciter_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.home.components.QuranAlbumCard
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailAlbumUiState

import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun ReciterAlbumsSection(
    albums: List<ReciterDetailAlbumUiState>,
    onAlbumClick: (ReciterDetailAlbumUiState) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.known_for)
) {
    if (albums.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Section Title
        Text(
            text = title,
            style = Theme.textStyle.headline.largeBold16,
            color = Theme.color.surfaces.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Horizontal Carousel
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(albums) { album ->
                QuranAlbumCard(
                    albumTitle = album.title,
                    reciterName = album.reciterName,
                    imageUrl = album.imageUrl,
                    riwayaName = album.riwayaName,
                    recitationType = album.recitationType,
                    onClick = { onAlbumClick(album) }
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun ReciterAlbumsSectionPreview() {
    dev.sayed.uns.designsystem.theme.UNSTheme {
        ReciterAlbumsSection(
            albums = listOf(
                ReciterDetailAlbumUiState("1", "المصحف المرتل", "", "الشيخ محمود خليل الحصري", "حفص عن عاصم", "مرتل"),
                ReciterDetailAlbumUiState("2", "المصحف المجود", "", "الشيخ محمود خليل الحصري", "حفص عن عاصم", "مجود"),
                ReciterDetailAlbumUiState("3", "مصحف ورش", "", "الشيخ محمود خليل الحصري", "ورش عن نافع", "مرتل")
            ),
            onAlbumClick = {}
        )
    }
}
