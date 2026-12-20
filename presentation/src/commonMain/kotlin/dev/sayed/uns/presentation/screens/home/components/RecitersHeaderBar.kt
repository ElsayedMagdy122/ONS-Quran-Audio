package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.browse_all_reciters
import uns.presentation.generated.resources.ic_shuffle_24
import uns.presentation.generated.resources.random_reciter

@Composable
fun RecitersHeaderBar(
    title: String = stringResource(Res.string.browse_all_reciters),
    onBrowseAllClick: () -> Unit,
    onRandomReciterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = Theme.textStyle.headline.largeBold16,
            color = Theme.color.surfaces.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBrowseAllClick
                )
        )

        // Pill Button: "قارئ عشوائي" with Shuffle Icon
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(Theme.color.brand.primaryContainer)
                .clickable(onClick = onRandomReciterClick)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_shuffle_24),
                    contentDescription = null,
                    tint = Theme.color.brand.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(Res.string.random_reciter),
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.brand.onPrimaryContainer
                )
            }
        }
    }
}
