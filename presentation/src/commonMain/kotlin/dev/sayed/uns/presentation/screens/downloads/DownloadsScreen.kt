package dev.sayed.uns.presentation.screens.downloads

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.DownloadStatus
import dev.sayed.uns.presentation.components.StateMessage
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
        RefreshBox(
            isRefreshing = state.isLoading && state.downloads.isNotEmpty(),
            onRefresh = {},
            modifier = Modifier.fillMaxSize()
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
                                        Text(
                                            text = "جاري التحميل",
                                            style = Theme.textStyle.headline.largeBold16,
                                            color = Theme.color.surfaces.onSurface
                                        )
                                        Text(
                                            text = "${downloadingList.size} عناصر",
                                            style = Theme.textStyle.body.mediumMedium12,
                                            color = Theme.color.surfaces.onSurfaceVariant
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
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Theme.color.system.error)
                                                    .padding(horizontal = 24.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_delete_24),
                                                    contentDescription = "حذف",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    ) {
                                        DownloadItem(
                                            track = track,
                                            onPauseClick = { onPauseClick(track.trackId) },
                                            onResumeClick = { onResumeClick(track.trackId) },
                                            onDeleteClick = { onDeleteClick(track.trackId) }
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
                                            text = "المكتملة (جاهزة بدون إنترنت)",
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
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Theme.color.system.error)
                                                    .padding(horizontal = 24.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_delete_24),
                                                    contentDescription = "حذف",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    ) {
                                        DownloadItem(
                                            track = track,
                                            onPauseClick = { onPauseClick(track.trackId) },
                                            onResumeClick = { onResumeClick(track.trackId) },
                                            onDeleteClick = { onDeleteClick(track.trackId) }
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
                                    text = "إلغاء",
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
                                    text = "حذف",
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
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التخزين المستخدم للتحميلات",
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.surfaces.onSurface
                )
                Text(
                    text = "${downloads.size} ملفات",
                    style = Theme.textStyle.body.mediumMedium12,
                    color = Theme.color.brand.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "جميع التلاوات المحملة محفوظة بأمان على جهازك للاستماع في أي وقت.",
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant
            )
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .padding(14.dp)
            .animateContentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Surah icon container
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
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
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            // Title + metadata
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = Theme.textStyle.title.mediumMedium14,
                    fontWeight = FontWeight.Bold,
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
                DownloadStatusBadge(status = track.status, progress = track.progressPercent)
            }

            Spacer(Modifier.width(8.dp))

            // Action buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (track.status) {
                    DownloadStatus.DOWNLOADING -> {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Theme.color.brand.primary.copy(alpha = 0.12f))
                                .noRippleClickable(onPauseClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_pause_24),
                                contentDescription = "إيقاف مؤقت",
                                tint = Theme.color.brand.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    DownloadStatus.PAUSED, DownloadStatus.FAILED -> {
                        Box(
                            modifier = Modifier.size(36.dp)
                                .clip(CircleShape)
                                .background(Theme.color.brand.primary.copy(alpha = 0.12f))
                                .noRippleClickable(onResumeClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_play_24),
                                contentDescription = "استكمال",
                                tint = Theme.color.brand.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    else -> {}
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Theme.color.system.error.copy(alpha = 0.12f))
                        .noRippleClickable(onDeleteClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete_24),
                        contentDescription = "حذف",
                        tint = Theme.color.system.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Progress bar — only visible while DOWNLOADING or QUEUED
        if (track.status == DownloadStatus.DOWNLOADING || track.status == DownloadStatus.QUEUED) {
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Theme.color.surfaces.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(track.progressPercent / 100f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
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
        DownloadStatus.COMPLETED -> "جاهز للاستماع بدون إنترنت" to Theme.color.system.success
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
    StateMessage(
        imageDrawable = if (Theme.isDark) Res.drawable.img_downloaded_tracks_dark else Res.drawable.img_downloaded_tracks_light,
        titleId = Res.string.no_downloads_yet,
        descriptionId = Res.string.no_downloads_description,
        modifier = modifier
    )
}
