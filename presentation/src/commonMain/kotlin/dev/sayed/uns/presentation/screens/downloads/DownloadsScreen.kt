package dev.sayed.uns.presentation.screens.downloads

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Row
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.screens.downloads.model.DownloadTrackUiState
import dev.sayed.uns.presentation.screens.downloads.model.DownloadsUiEffect
import dev.sayed.uns.presentation.screens.downloads.model.DownloadsUiState
import dev.sayed.uns.presentation.screens.home.components.TrackItem
import dev.sayed.uns.presentation.screens.library.components.DownloadedTrackItem
import dev.sayed.uns.presentation.utils.CollectEffect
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
            is DownloadsUiEffect.ShowSnackbar -> {}
        }
    }

    DownloadsContent(
        state = state,
        onBackClick = { viewModel.onBackClick() },
        onPauseClick = { viewModel.onPauseClick(it) },
        onResumeClick = { viewModel.onResumeClick(it) },
        onDeleteClick = { viewModel.onDeleteClick(it) },
        onDeleteConfirm = { viewModel.onDeleteConfirm() },
        onDeleteDismiss = { viewModel.onDeleteDismiss() },
        onCancelAllClick = { viewModel.onCancelAllClick() }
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
    onDeleteDismiss: () -> Unit,
    onCancelAllClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            AppBar(
                onBackClick = onBackClick,
                title = stringResource(Res.string.downloads)
            )
        },
        backgroundColor = Theme.color.surfaces.surface
    ) { paddingValues ->
        RefreshBox(
            isRefreshing = state.isLoading && state.downloads.isNotEmpty(),
            onRefresh = {},
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Theme.color.surfaces.surface)
            ) {
                when {
                    state.isLoading && state.downloads.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Theme.color.brand.primary
                            )
                        }
                    }

                    state.downloads.isEmpty() -> {
                        EmptyDownloadsView(modifier = Modifier.align(Alignment.Center))
                    }

                    else -> {
                        val downloadingList = state.downloads.filter {
                            it.status == DownloadStatus.DOWNLOADING ||
                                    it.status == DownloadStatus.QUEUED ||
                                    it.status == DownloadStatus.PAUSED ||
                                    it.status == DownloadStatus.FAILED
                        }
                        val completedList = state.downloads.filter {
                            it.status == DownloadStatus.COMPLETED
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // 1. Storage Header Card
                            item {
                                StorageHeaderCard(downloads = state.downloads)
                            }

                            // 2. Downloading Section
                            if (downloadingList.isNotEmpty()) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.downloading_progress),
                                                style = Theme.textStyle.headline.largeBold16,
                                                color = Theme.color.surfaces.onSurface
                                            )
                                            Text(
                                                text = "(${downloadingList.size})",
                                                style = Theme.textStyle.body.mediumMedium12,
                                                color = Theme.color.surfaces.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = stringResource(Res.string.cancel_all),
                                            style = Theme.textStyle.label.smallRegular12,
                                            color = Theme.color.system.error,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .noRippleClickable { onCancelAllClick() }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                items(items = downloadingList, key = { it.trackId }) { track ->
                                    val dismissState = rememberSwipeToDismissBoxState(
                                        confirmValueChange = { dismissValue ->
                                            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                                onDeleteClick(track.trackId)
                                                false
                                            } else false
                                        }
                                    )

                                    SwipeToDismissBox(
                                        modifier = Modifier.animateItem(),
                                        state = dismissState,
                                        enableDismissFromStartToEnd = false,
                                        enableDismissFromEndToStart = true,
                                        backgroundContent = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(vertical = 2.dp, horizontal = 4.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Theme.color.brand.primary)
                                                    .padding(horizontal = 20.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_trash),
                                                    contentDescription = "حذف",
                                                    tint = Theme.color.brand.onPrimary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    ) {
                                        TrackItem(
                                            title = track.title,
                                            duration = track.durationText,
                                            surahNumber = track.surahNumber,
                                            subtitle = track.reciterName,
                                            albumName = track.albumName,
                                            showReciterName = true,
                                            onMoreClick = { onDeleteClick(track.trackId) },
                                            onDownloadClick = {
                                                if (track.status == DownloadStatus.DOWNLOADING) {
                                                    onPauseClick(track.trackId)
                                                } else {
                                                    onResumeClick(track.trackId)
                                                }
                                            },
                                            downloadStatus = track.status,
                                            downloadProgress = track.progressPercent
                                        )
                                    }
                                }
                            }

                            // 3. Completed Section
                            if (completedList.isNotEmpty()) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = if (downloadingList.isNotEmpty()) 12.dp else 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.downloads_completed_ready),
                                            style = Theme.textStyle.headline.largeBold16,
                                            color = Theme.color.surfaces.onSurface
                                        )
                                        Text(
                                            text = "${completedList.size} عناصر",
                                            style = Theme.textStyle.body.mediumMedium12,
                                            color = Theme.color.surfaces.onSurfaceVariant
                                        )
                                    }
                                }
                                items(items = completedList, key = { it.trackId }) { track ->
                                    val dismissState = rememberSwipeToDismissBoxState(
                                        confirmValueChange = { dismissValue ->
                                            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                                onDeleteClick(track.trackId)
                                                false
                                            } else false
                                        }
                                    )

                                    SwipeToDismissBox(
                                        modifier = Modifier.animateItem(),
                                        state = dismissState,
                                        enableDismissFromStartToEnd = false,
                                        enableDismissFromEndToStart = true,
                                        backgroundContent = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(vertical = 2.dp, horizontal = 4.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Theme.color.brand.primary)
                                                    .padding(horizontal = 20.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_trash),
                                                    contentDescription = "حذف",
                                                    tint = Theme.color.brand.onPrimary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    ) {
                                        DownloadedTrackItem(
                                            title = track.title,
                                            reciterName = track.reciterName,
                                            riwayaOrType = track.albumName ?: "مرتل",
                                            surahNumber = track.surahNumber,
                                            isPlaying = false,
                                            onClick = {}
                                        )
                                    }
                                }
                            }

                            // 4. Footer info note
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🔒 تلاواتك المحملة متاحة للاستماع بدون إنترنت",
                                        style = Theme.textStyle.body.mediumMedium12,
                                        color = Theme.color.surfaces.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                            }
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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.delete_download),
                            style = Theme.textStyle.headline.largeBold18,
                            color = Theme.color.surfaces.onSurface
                        )
                        Text(
                            text = stringResource(Res.string.confirm_delete_download),
                            style = Theme.textStyle.body.mediumMedium14,
                            color = Theme.color.surfaces.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Theme.color.surfaces.surfaceContainer)
                                    .noRippleClickable(onDeleteDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(Res.string.cancel),
                                    style = Theme.textStyle.title.mediumMedium14,
                                    color = Theme.color.surfaces.onSurface
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Theme.color.system.error)
                                    .noRippleClickable(onDeleteConfirm),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(Res.string.delete),
                                    style = Theme.textStyle.title.mediumMedium14.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageHeaderCard(downloads: List<DownloadTrackUiState>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.storage_used_downloads),
                    style = Theme.textStyle.title.mediumMedium16,
                    color = Theme.color.surfaces.onSurface
                )
                Text(
                    text = "${downloads.size} ملفات",
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.brand.primary
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Theme.color.surfaces.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (downloads.isNotEmpty()) 0.35f else 0.05f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Theme.color.brand.primary)
                )
            }
            Text(
                text = stringResource(Res.string.downloads_saved_safely),
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyDownloadsView(modifier: Modifier = Modifier) {
    StateMessage(
        imageDrawable = if (Theme.isDark) Res.drawable.img_downloaded_tracks_dark else Res.drawable.img_downloaded_tracks_light,
        titleId = Res.string.no_downloads_yet,
        descriptionId = Res.string.no_downloads_description,
        modifier = modifier
    )
}
