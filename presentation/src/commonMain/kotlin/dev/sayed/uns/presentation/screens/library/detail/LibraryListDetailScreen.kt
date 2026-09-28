package dev.sayed.uns.presentation.screens.library.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavController
import androidx.navigation.toRoute
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.RefreshBox
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.components.BlurredCircle
import dev.sayed.uns.presentation.components.StateMessage
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.library.components.CreateListBottomSheet
import dev.sayed.uns.presentation.screens.library.components.ListContainer
import dev.sayed.uns.presentation.utils.CollectEffect
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_plus_add
import uns.presentation.generated.resources.img_happy_listen_dark
import uns.presentation.generated.resources.img_happy_listen_light

data class LibraryListItemUiState(
    val id: String,
    val title: String,
    val category: String,
    val posterPath: String? = null,
    val ratingText: String = "0.0"
)

data class LibraryListDetailUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val showAddBottomSheet: Boolean = false,
    val newItemName: String = "",
    val items: List<LibraryListItemUiState> = emptyList()
)

sealed interface LibraryListDetailEffect {
    data object OnNavigateBack : LibraryListDetailEffect
    data class OnItemClicked(val itemId: String) : LibraryListDetailEffect
}

interface LibraryListDetailInteractionListener {
    fun onBackClick()
    fun onRefresh()
    fun onItemClick(itemId: String)
    fun onAddFabClick()
    fun onDismissAddBottomSheet()
    fun onItemNameChange(name: String)
    fun onSubmitAddItemClick()
}

class LibraryListDetailViewModel(
    savedStateHandle: SavedStateHandle
) : BaseViewModel<LibraryListDetailUiState, LibraryListDetailEffect>(
    LibraryListDetailUiState()
), LibraryListDetailInteractionListener {

    init {
        val route = try {
            savedStateHandle.toRoute<Route.LibraryListDetail>()
        } catch (e: Exception) {
            null
        }
    }

    override fun onBackClick() {
        sendEffect(LibraryListDetailEffect.OnNavigateBack)
    }

    override fun onRefresh() {
        updateState { it.copy(isRefreshing = true) }
        updateState { it.copy(isRefreshing = false) }
    }

    override fun onItemClick(itemId: String) {
        sendEffect(LibraryListDetailEffect.OnItemClicked(itemId))
    }

    override fun onAddFabClick() {
        updateState { it.copy(showAddBottomSheet = true, newItemName = "") }
    }

    override fun onDismissAddBottomSheet() {
        updateState { it.copy(showAddBottomSheet = false) }
    }

    override fun onItemNameChange(name: String) {
        updateState { it.copy(newItemName = name) }
    }

    override fun onSubmitAddItemClick() {
        val name = screenState.value.newItemName.trim()
        if (name.isNotEmpty()) {
            val newItem = LibraryListItemUiState(
                id = kotlin.random.Random.nextLong().toString(),
                title = name,
                category = "Watchlist Item",
                ratingText = "5.0"
            )
            updateState { state ->
                state.copy(
                    items = state.items + newItem,
                    showAddBottomSheet = false,
                    newItemName = ""
                )
            }
        }
    }
}

@Composable
fun LibraryListDetailScreen(
    navController: NavController,
    listName: String = "Watchlist",
    viewModel: LibraryListDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            LibraryListDetailEffect.OnNavigateBack -> {
                navController.popBackStack()
            }
            is LibraryListDetailEffect.OnItemClicked -> {
                // Handle item click
            }
        }
    }

    LibraryListDetailContent(
        uiState = uiState,
        listName = listName,
        listener = viewModel
    )
}

@Composable
private fun LibraryListDetailContent(
    uiState: LibraryListDetailUiState,
    listName: String,
    listener: LibraryListDetailInteractionListener
) {
    Scaffold(
        topBar = {
            AppBar(
                title = listName,
                onBackClick = listener::onBackClick
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            RefreshBox(
                modifier = Modifier.fillMaxSize(),
                isRefreshing = uiState.isRefreshing,
                onRefresh = listener::onRefresh,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Theme.color.surfaces.surface)
                ) {
                    BlurredCircle()

                    if (uiState.items.isNotEmpty()) {
                        LibraryListContent(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 12.dp),
                            items = uiState.items,
                            listener = listener
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            StateMessage(
                                imageDrawable = if (Theme.isDark) Res.drawable.img_happy_listen_dark else Res.drawable.img_happy_listen_light,
                                title = "🎬 Nothing here yet!",
                                description = "Add movies and TV shows to build your personal watchlist. The perfect binge starts here!"
                            )
                        }
                    }

                    FloatingActionButton(
                        onClick = listener::onAddFabClick,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .size(56.dp),
                        shape = CircleShape,
                        containerColor = Theme.color.brand.primary,
                        contentColor = Theme.color.brand.onPrimary
                    ) {
                        Icon(
                            painter = org.jetbrains.compose.resources.painterResource(Res.drawable.ic_plus_add),
                            contentDescription = "Add",
                            modifier = Modifier.size(32.dp),
                            tint = Theme.color.brand.onPrimary
                        )
                    }
                }
            }

            CreateListBottomSheet(
                isVisible = uiState.showAddBottomSheet,
                onDismiss = listener::onDismissAddBottomSheet,
                listName = uiState.newItemName,
                onValueChange = listener::onItemNameChange,
                onSubmitClick = listener::onSubmitAddItemClick,
                title = "Add item to $listName",
                description = "Enter the title of the movie or show you want to add."
            )
        }
    }
}

@Composable
private fun LibraryListContent(
    items: List<LibraryListItemUiState>,
    listener: LibraryListDetailInteractionListener,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(158.dp),
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        items(items, key = { it.id }) { item ->
            ListContainer(
                numberOfItems = 1L,
                listName = item.title,
                onListClicked = { listener.onItemClick(item.id) }
            )
        }
    }
}
