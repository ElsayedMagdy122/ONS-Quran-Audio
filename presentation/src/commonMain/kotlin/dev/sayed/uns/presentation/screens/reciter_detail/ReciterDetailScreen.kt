package dev.sayed.uns.presentation.screens.reciter_detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.reciter_detail.components.ReciterAlbumsSection
import dev.sayed.uns.presentation.screens.reciter_detail.components.ReciterDetailShimmer
import dev.sayed.uns.presentation.screens.reciter_detail.components.ReciterHeader
import dev.sayed.uns.presentation.screens.reciter_detail.components.ReciterInfoSection
import dev.sayed.uns.presentation.screens.reciter_detail.components.ReciterSuggestedSection
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailAlbumUiState
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailUiEffect
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReciterDetailScreen(
    navController: NavController,
    viewModel: ReciterDetailViewModel = koinViewModel(),
    onAlbumClick: ((ReciterDetailAlbumUiState) -> Unit)? = null
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is ReciterDetailUiEffect.NavigateBack -> {
                navController.popBackStack()
            }
            is ReciterDetailUiEffect.NavigateToAlbum -> {
                navController.navigate(Route.AlbumDetail(effect.albumId))
            }
            is ReciterDetailUiEffect.NavigateToReciter -> {
                navController.navigate(Route.ReciterDetail(effect.reciterId))
            }
            is ReciterDetailUiEffect.NavigateToAllReciters -> {
                navController.navigate(Route.SectionDetail(Route.SectionType.TRENDING_RECITERS.name, "جميع القرّاء"))
            }
        }
    }

    ReciterDetailContent(
        state = state,
        onBackClick = { viewModel.onBackClick() },
        onToggleBioExpansion = { viewModel.toggleBioExpansion() },
        onRefresh = { viewModel.refresh() },
        onAlbumClick = { album ->
            if (onAlbumClick != null) {
                onAlbumClick(album)
            } else {
                viewModel.onAlbumClick(album.id)
            }
        },
        onSuggestedReciterClick = { reciter ->
            viewModel.onSuggestedReciterClick(reciter.id)
        },
        onViewAllClick = {
            viewModel.onViewAllRecitersClick()
        }
    )
}

@Composable
fun ReciterDetailContent(
    state: ReciterDetailUiState,
    onBackClick: () -> Unit,
    onToggleBioExpansion: () -> Unit,
    onRefresh: () -> Unit,
    onAlbumClick: (ReciterDetailAlbumUiState) -> Unit,
    onSuggestedReciterClick: (Reciter) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold {
        RefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                if (state.isLoading || state.isRefreshing) {
                    ReciterDetailShimmer()
                    return@Box
                }

                if (state.errorMessage != null) {
                    dev.sayed.uns.designsystem.components.Text(
                        text = state.errorMessage,
                        style = Theme.textStyle.headline.mediumMedium16,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    return@Box
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 110.dp)
                ) {
                    // Header
                    ReciterHeader(
                        reciterImageUrl = state.photoUrl,
                        onBackClick = onBackClick
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Info Section
                    ReciterInfoSection(
                        reciterName = state.reciterName,
                        reciterRole = state.reciterRole,
                        birthDate = state.birthDate,
                        country = state.country,
                        bio = state.bio,
                        isBioExpanded = state.isBioExpanded,
                        onToggleBioExpansion = onToggleBioExpansion
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Albums Section ("Known For")
                    ReciterAlbumsSection(
                        albums = state.albums,
                        onAlbumClick = onAlbumClick
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Suggested Reciters Section ("قراء مقترحة")
                    ReciterSuggestedSection(
                        reciters = state.suggestedReciters,
                        onReciterClick = onSuggestedReciterClick,
                        onViewAllClick = onViewAllClick
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun ReciterDetailContentPreview() {
    dev.sayed.uns.designsystem.theme.UNSTheme {
        ReciterDetailContent(
            state = ReciterDetailUiState(
                isLoading = false,
                reciterName = "Keanu Reeves",
                reciterRole = "Acting",
                photoUrl = "",
                birthDate = "September 2, 1964",
                country = "Lebanon",
                bio = "Keanu Charles Reeves is a Canadian actor. Reeves is known for his roles in Bill & Ted's Excellent Adventure, Speed, Point Break, and The Matrix franchise as Neo. He has collaborated with major directors such as Stephen...",
                isBioExpanded = false,
                albums = listOf(
                    ReciterDetailAlbumUiState("1", "Spider-Man: Into the Spider-Verse", "", "Keanu Reeves", "Hafs", "Murattal"),
                    ReciterDetailAlbumUiState("2", "The Dark Knight", "", "Keanu Reeves", "Hafs", "Murattal"),
                    ReciterDetailAlbumUiState("3", "Grave of the Fireflies", "", "Keanu Reeves", "Hafs", "Murattal")
                ),
                suggestedReciters = listOf(
                    Reciter("1", "الشيخ عبدالباسط عبدالصمد", "", null, null),
                    Reciter("2", "الشيخ محمد صديق المنشاوي", "", null, null)
                )
            ),
            onBackClick = {},
            onToggleBioExpansion = {},
            onRefresh = {},
            onAlbumClick = {},
            onSuggestedReciterClick = {},
            onViewAllClick = {}
        )
    }
}
