package dev.sayed.uns.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * A reusable component to display a state message with an image, title, and description.
 * Supports direct [String] inputs.
 */
@Composable
fun StateMessage(
    imageDrawable: DrawableResource,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    width: Dp = 180.dp,
    height: Dp = 150.dp,
    contentDescription: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier
                .size(width = width, height = height)
                .padding(bottom = 16.dp),
            painter = painterResource(imageDrawable),
            contentDescription = contentDescription
        )
        Text(
            modifier = Modifier.padding(bottom = 8.dp),
            text = title,
            color = Theme.color.surfaces.onSurface,
            style = Theme.textStyle.title.mediumMedium16
        )
        Text(
            text = description,
            color = Theme.color.surfaces.onSurfaceContainer,
            style = Theme.textStyle.label.smallRegular12,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * An overload of [StateMessage] that accepts Compose Multiplatform [StringResource]s.
 */
@Composable
fun StateMessage(
    imageDrawable: DrawableResource,
    titleId: StringResource,
    descriptionId: StringResource,
    modifier: Modifier = Modifier,
    width: Dp = 180.dp,
    height: Dp = 150.dp,
    contentDescription: String? = null
) {
    StateMessage(
        imageDrawable = imageDrawable,
        title = stringResource(titleId),
        description = stringResource(descriptionId),
        modifier = modifier,
        width = width,
        height = height,
        contentDescription = contentDescription
    )
}
