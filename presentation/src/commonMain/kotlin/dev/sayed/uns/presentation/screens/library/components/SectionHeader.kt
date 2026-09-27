package dev.sayed.uns.presentation.screens.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.screens.library.LibraryViewModel
import dev.sayed.uns.presentation.screens.library.model.LibraryUiState
import org.jetbrains.compose.resources.painterResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.ic_heart_not_selected
import uns.presentation.generated.resources.ic_history_24

@Composable
fun SectionHeader(
    sectionTitle: String,
    onSectionClick: () -> Unit,
    modifier: Modifier = Modifier,
    sectionDescription: String? = null,
    actionText: String = "View all",
    leadingIcon: Painter? = null,
) {
    val layoutDirection = LocalLayoutDirection.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (leadingIcon != null) {
            Icon(
                painter = leadingIcon,
                tint=Theme.color.surfaces.onSurface,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
        }


        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = sectionTitle,
                style = Theme.textStyle.headline.mediumMedium18,
                color = Theme.color.surfaces.onSurface
            )

            sectionDescription?.let { description ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.surfaces.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onSectionClick)
        ) {
            Text(
                text = actionText,
                style = Theme.textStyle.label.smallRegular14,
                color = Theme.color.surfaces.onSurfaceVariant
            )
            Icon(
                painter = painterResource(Res.drawable.ic_arrow),
                contentDescription = null,
                tint = Theme.color.surfaces.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .graphicsLayer {
                        if (layoutDirection == LayoutDirection.Rtl) {
                            scaleX = -1f
                        }
                    }
            )
        }
    }
}

@Composable
fun FavoriteSection(
    screenState: LibraryUiState,
    listener: LibraryViewModel
) {
    Column {
        SectionHeader(
            sectionTitle = "Favorites",
            sectionDescription = "This list has empty",
            leadingIcon = painterResource(Res.drawable.ic_heart_not_selected),
            onSectionClick = listener::onFavoritesViewAllClick
        )
    }
}

@Composable
fun HistorySection(
    screenState: LibraryUiState,
    listener: LibraryViewModel
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionHeader(
            sectionTitle = "History",
            sectionDescription = "This list has empty",
            leadingIcon = painterResource(Res.drawable.ic_history_24),
            onSectionClick = listener::onHistoryViewAllClick
        )
    }
}