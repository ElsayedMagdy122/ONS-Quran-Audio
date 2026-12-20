package dev.sayed.uns.presentation.screens.reciter_detail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.presentation.screens.home.components.ReciterCard
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.*

@Composable
fun ReciterSuggestedSection(
    reciters: List<Reciter>,
    onReciterClick: (Reciter) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    if (reciters.isEmpty()) return

    val sectionTitle = title ?: stringResource(Res.string.suggested_reciters)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Header Row: Title + "عرض المزيد"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sectionTitle,
                style = Theme.textStyle.headline.largeBold16,
                color = Theme.color.surfaces.onSurface
            )

            Text(
                text = stringResource(Res.string.show_more),
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onViewAllClick
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Horizontal Carousel of Reciters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(reciters) { reciter ->
                ReciterCard(
                    reciterName = reciter.name,
                    reciterImageUrl = reciter.photoUrl,
                    onClick = { onReciterClick(reciter) }
                )
            }
        }
    }
}
