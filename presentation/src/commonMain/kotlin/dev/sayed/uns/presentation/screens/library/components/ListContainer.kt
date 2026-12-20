package dev.sayed.uns.presentation.screens.library.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Row
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Library
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_playlist_24
import uns.presentation.generated.resources.tracks_count

@Composable
fun ListContainer(
	numberOfItems: Long,
	listName: String,
	onListClicked: () -> Unit,
	modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "list_container_scale"
    )

	Column(
		modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
			.clip(RoundedCornerShape(8.dp))
			.clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onListClicked
            ),
		verticalArrangement = Arrangement.spacedBy(8.dp)
	) {
		Box(
			modifier = Modifier
				.clip(RoundedCornerShape(8.dp))
				.fillMaxWidth()
		) {
			Image(
				modifier = Modifier
					.fillMaxWidth()
					.height(128.dp),
				painter = painterResource(
					if (Theme.isDark) Res.drawable.Library
					else Res.drawable.Library
				),
				contentDescription = "Library Image",
				contentScale = ContentScale.Crop
			)
			Row(
				modifier = Modifier
					.background(Theme.color.surfaces.surfaceVariant)
					.align(Alignment.BottomCenter)
					.fillMaxWidth()
					.padding(horizontal = 8.dp, vertical = 6.dp),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text(
					modifier = Modifier.weight(1f),
					text = "$numberOfItems ${stringResource(Res.string.tracks_count)}",
					style = Theme.textStyle.label.smallRegular12,
					color = Theme.color.surfaces.onSurfaceVariant
				)
				Icon(
					modifier = Modifier.size(16.dp),
					painter = painterResource(Res.drawable.ic_playlist_24),
					contentDescription = "List Icon",
					tint = Theme.color.surfaces.onSurfaceVariant
				)
			}
		}
		Text(
			text = listName,
			style = Theme.textStyle.title.mediumMedium14,
			color = Theme.color.surfaces.onSurface
		)
	}
}

@Preview(fontScale = 2f)
@Composable
private fun ListContainerPreview() {
	UNSTheme (
		isDarkTheme = true
	) {
		Box(
			modifier = Modifier.background(Theme.color.surfaces.surface)
		) {
			ListContainer(
				modifier = Modifier.width(180.dp),
				numberOfItems = 10,
				listName = "Watchlist",
				onListClicked = {}
			)
		}
	}
}
