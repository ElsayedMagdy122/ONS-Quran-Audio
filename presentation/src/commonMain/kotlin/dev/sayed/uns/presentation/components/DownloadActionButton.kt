package dev.sayed.uns.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.a11y_download
import uns.presentation.generated.resources.a11y_download_premium
import uns.presentation.generated.resources.a11y_downloaded
import uns.presentation.generated.resources.a11y_resume_download
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_download_24
import uns.presentation.generated.resources.ic_lock
import uns.presentation.generated.resources.ic_pause_24
import uns.presentation.generated.resources.ic_play_24

@Composable
fun DownloadActionButton(
    status: DownloadStatus?,
    progressPercent: Int? = null,
    isLocked: Boolean = false,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = Pair(status, isLocked),
            transitionSpec = {
                fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
            },
            label = "DownloadActionButtonAnimation"
        ) { (currentStatus, locked) ->
            if (locked && currentStatus != DownloadStatus.COMPLETED) {
                Icon(
                    painter = painterResource(Res.drawable.ic_lock),
                    contentDescription = stringResource(Res.string.a11y_download_premium),
                    tint = Theme.color.brand.primary,
                    modifier = Modifier
                        .size(16.dp)
                        .noRippleClickable(onDownloadClick)
                )
            } else {
                when (currentStatus) {
                    DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                        val progressFloat = progressPercent?.let { it / 100f }
                        if (progressFloat != null && progressFloat > 0f) {
                            CircularProgressIndicator(
                                progress = { progressFloat },
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Theme.color.brand.primary,
                                trackColor = Theme.color.surfaces.surfaceVariant.copy(alpha = 0.5f)
                            )
                        } else {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Theme.color.brand.primary
                            )
                        }
                    }

                    DownloadStatus.COMPLETED -> {
                        Icon(
                            painter = painterResource(Res.drawable.ic_check_circle),
                            contentDescription = stringResource(Res.string.a11y_downloaded),
                            tint = Theme.color.brand.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DownloadStatus.PAUSED -> {
                        Icon(
                            painter = painterResource(Res.drawable.ic_play_24),
                            contentDescription = stringResource(Res.string.a11y_resume_download),
                            tint = Theme.color.system.warning,
                            modifier = Modifier
                                .size(18.dp)
                                .noRippleClickable(onDownloadClick)
                        )
                    }

                    else -> {
                        Icon(
                            painter = painterResource(Res.drawable.ic_download_24),
                            contentDescription = stringResource(Res.string.a11y_download),
                            tint = Theme.color.surfaces.onSurfaceVariant,
                            modifier = Modifier
                                .size(16.dp)
                                .noRippleClickable(onDownloadClick)
                        )
                    }
                }
            }
        }
    }
}
