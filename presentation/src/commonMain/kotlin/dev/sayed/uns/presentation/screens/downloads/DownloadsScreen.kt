package dev.sayed.uns.presentation.screens.downloads

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.presentation.screens.downloads.model.DownloadTrackUiState
import dev.sayed.uns.presentation.screens.downloads.model.DownloadsUiEffect
import dev.sayed.uns.presentation.screens.downloads.model.DownloadsUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.getSurahImageResource
import dev.sayed.uns.presentation.utils.modifiers.noRippleClickable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun DownloadsScreen(
    navController: NavController,
    viewModel: DownloadsViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is DownloadsUiEffect.NavigateBack -> navController.popBackStack()
            is DownloadsUiEffect.ShowSnackbar -> { /* handled by caller via Snackbar */ }
        }
    }

    DownloadsContent(
        state = state,
        onBackClick = { viewModel.onBackClick() },
        onPauseClick = { viewModel.onPauseClick(it) },
        onResumeClick = { viewModel.onResumeClick(it) },
        onDeleteClick = { viewModel.onDeleteClick(it) },
        onDeleteConfirm = { viewModel.onDeleteConfirm() },
        onDeleteDismiss = { viewModel.onDeleteDismiss() }
    )
}

@Composable
fun DownloadsContent(
    state: DownloadsUiState,
    onBackClick: () -> Unit,
    onPauseClick: (String) -> Unit,
    onResumeClick: (String) -> Unit,
    onDeleteClick: (String) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit
) {
    Scaffold(
        topBar = {
            AppBar(
                onBackClick = onBackClick,
                title = stringResource(Res.string.downloads)
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLoading -> {
                    dev.sayed.uns.designsystem.components.CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.downloads.isEmpty() -> {
                    EmptyDownloadsView(modifier = Modifier.align(Alignment.Center))
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = 16.dp,
                            vertical = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = state.downloads,
                            key = { it.trackId }
                        ) { track ->
                            DownloadItem(
                                track = track,
                                onPauseClick = { onPauseClick(track.trackId) },
                                onResumeClick = { onResumeClick(track.trackId) },
                                onDeleteClick = { onDeleteClick(track.trackId) }
                            )
                        }
                    }
                }
            }

            // Delete confirmation bottom sheet
            if (state.showDeleteConfirmDialog) {
                BottomSheet(
                    isVisible = true,
                    onDismiss = onDeleteDismiss
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(Res.string.delete_download),
                            style = Theme.textStyle.headline.largeBold18,
                            color = Theme.color.surfaces.onSurface,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = stringResource(Res.string.confirm_delete_download),
                            style = Theme.textStyle.body.mediumMedium12,
                            color = Theme.color.surfaces.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )
                        Button(
                            text = stringResource(Res.string.delete_download),
                            onClick = onDeleteConfirm,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadItem(
    track: DownloadTrackUiState,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val progressAlpha by animateFloatAsState(
        targetValue = if (track.status == DownloadStatus.DOWNLOADING) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "progressAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .padding(12.dp)
            .animateContentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Surah icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        when (track.status) {
                            DownloadStatus.COMPLETED ->
                                Theme.color.brand.primary.copy(alpha = 0.15f)
                            DownloadStatus.FAILED ->
                                Theme.color.system.error.copy(alpha = 0.12f)
                            else ->
                                Theme.color.surfaces.surfaceVariant.copy(alpha = 0.4f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(getSurahImageResource(track.surahNumber.coerceIn(1, 114))),
                    contentDescription = null,
                    tint = when (track.status) {
                        DownloadStatus.COMPLETED -> Theme.color.brand.primary
                        DownloadStatus.FAILED -> Theme.color.system.error
                        else -> Theme.color.surfaces.onSurfaceVariant
                    },
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            // Title + metadata
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = Theme.textStyle.title.mediumMedium14,
                    color = Theme.color.surfaces.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(track.reciterName)
                        if (!track.albumName.isNullOrBlank()) append(" · ${track.albumName}")
                        if (track.fileSizeMb.isNotBlank()) append(" · ${track.fileSizeMb}")
                    },
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                // Status badge
                DownloadStatusBadge(status = track.status, progress = track.progressPercent)
            }

            Spacer(Modifier.width(8.dp))

            // Action buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (track.status) {
                    DownloadStatus.DOWNLOADING -> {
                        Icon(
                            painter = painterResource(Res.drawable.ic_pause_24),
                            contentDescription = "إيقاف مؤقت",
                            tint = Theme.color.brand.primary,
                            modifier = Modifier
                                .size(22.dp)
                                .noRippleClickable(onPauseClick)
                        )
                    }
                    DownloadStatus.PAUSED, DownloadStatus.FAILED -> {
                        Icon(
                            painter = painterResource(Res.drawable.ic_play_24),
                            contentDescription = "استكمال",
                            tint = Theme.color.brand.primary,
                            modifier = Modifier
                                .size(22.dp)
                                .noRippleClickable(onResumeClick)
                        )
                    }
                    else -> {}
                }

                Icon(
                    painter = painterResource(Res.drawable.ic_delete_24),
                    contentDescription = "حذف",
                    tint = Theme.color.system.error,
                    modifier = Modifier
                        .size(20.dp)
                        .noRippleClickable(onDeleteClick)
                )
            }
        }

        // Progress bar — only visible while DOWNLOADING
        if (track.status == DownloadStatus.DOWNLOADING || track.status == DownloadStatus.QUEUED) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Theme.color.surfaces.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(track.progressPercent / 100f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(Theme.color.brand.primary)
                )
            }
        }
    }
}

@Composable
private fun DownloadStatusBadge(status: DownloadStatus, progress: Int) {
    val (text, color) = when (status) {
        DownloadStatus.QUEUED -> stringResource(Res.string.downloading) to Theme.color.surfaces.onSurfaceVariant
        DownloadStatus.DOWNLOADING -> "${stringResource(Res.string.downloading)} $progress%" to Theme.color.brand.primary
        DownloadStatus.PAUSED -> stringResource(Res.string.download_paused) to Theme.color.system.warning
        DownloadStatus.COMPLETED -> stringResource(Res.string.download_completed) to Theme.color.system.success
        DownloadStatus.FAILED -> stringResource(Res.string.download_failed) to Theme.color.system.error
        DownloadStatus.CANCELLED -> stringResource(Res.string.download_failed) to Theme.color.surfaces.onSurfaceVariant
    }
    Text(
        text = text,
        style = Theme.textStyle.label.smallRegular12,
        color = color
    )
}

@Composable
private fun EmptyDownloadsView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_download_24),
            contentDescription = null,
            tint = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(72.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.no_downloads_yet),
            style = Theme.textStyle.headline.mediumMedium16,
            color = Theme.color.surfaces.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.no_downloads_description),
            style = Theme.textStyle.body.mediumMedium12,
            color = Theme.color.surfaces.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
