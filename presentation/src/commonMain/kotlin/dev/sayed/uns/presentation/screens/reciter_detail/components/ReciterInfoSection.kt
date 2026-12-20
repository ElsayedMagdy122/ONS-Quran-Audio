package dev.sayed.uns.presentation.screens.reciter_detail.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun ReciterInfoSection(
    reciterName: String,
    reciterRole: String,
    birthDate: String?,
    country: String?,
    bio: String?,
    isBioExpanded: Boolean,
    onToggleBioExpansion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Reciter Name
        Text(
            text = reciterName,
            style = Theme.textStyle.display.largeBold20,
            color = Theme.color.surfaces.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Role / Title
        Text(
            text = reciterRole,
            style = Theme.textStyle.label.smallRegular12,
            color = Theme.color.surfaces.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Info Chips Row (Date & Location)
        val displayDate = birthDate ?: "September 2, 1964"
        val displayCountry = country ?: "Lebanon"

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Calendar / Date Chip
            InfoChip(
                iconRes = Res.drawable.ic_calender,
                text = displayDate
            )

            // Location Chip
            if (!displayCountry.isNullOrBlank()) {
                InfoChip(
                    iconRes = Res.drawable.ic_location,
                    text = displayCountry
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bio Paragraph
        if (!bio.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Text(
                    text = bio,
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.surfaces.onSurface.copy(alpha = 0.8f),
                    maxLines = if (isBioExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isBioExpanded) stringResource(Res.string.read_less) else stringResource(Res.string.read_more),
                    style = Theme.textStyle.label.mediumMedium12,
                    color = Theme.color.surfaces.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleBioExpansion
                    )
                )
            }
        }
    }
}

@Composable
private fun InfoChip(
    iconRes: org.jetbrains.compose.resources.DrawableResource,
    text: String,
    modifier: Modifier = Modifier
) {
    val chipBackgroundColor = Theme.color.surfaces.onSurface.copy(alpha = 0.06f)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(chipBackgroundColor)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Theme.color.surfaces.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = text,
            style = Theme.textStyle.label.smallRegular12,
            color = Theme.color.surfaces.onSurface.copy(alpha = 0.7f)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun ReciterInfoSectionPreview() {
    dev.sayed.uns.designsystem.theme.UNSTheme {
        ReciterInfoSection(
            reciterName = "Keanu Reeves",
            reciterRole = "Acting",
            birthDate = "September 2, 1964",
            country = "Lebanon",
            bio = "Keanu Charles Reeves is a Canadian actor. Reeves is known for his roles in Bill & Ted's Excellent Adventure, Speed, Point Break, and The Matrix franchise as Neo. He has collaborated with major directors such as Stephen...",
            isBioExpanded = false,
            onToggleBioExpansion = {}
        )
    }
}
