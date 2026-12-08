package dev.sayed.uns.presentation.screens.random_reciter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Scaffold
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.go_to_reciter_profile
import uns.presentation.generated.resources.ic_shuffle_24
import uns.presentation.generated.resources.picking_random_reciter
import uns.presentation.generated.resources.random_reciter_dialog_title
import uns.presentation.generated.resources.retry
import uns.presentation.generated.resources.spin_again
import uns.presentation.generated.resources.uns_app_icon
import kotlin.random.Random

@Composable
fun RandomReciterScreen(
    navController: NavController,
    viewModel: RandomReciterViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            RandomReciterUiEffect.NavigateBack -> navController.popBackStack()
            is RandomReciterUiEffect.NavigateToReciterDetail -> {
                navController.navigate(Route.ReciterDetail(effect.reciterId))
            }
        }
    }

    RandomReciterContent(
        state = state,
        onBackClick = viewModel::onBackClick,
        onGoToReciterClick = { reciter -> viewModel.onGoToReciterClick(reciter.id) },
        onRetryClick = viewModel::loadReciters,
        onReciterSelected = viewModel::onReciterSelected
    )
}

@Composable
fun RandomReciterContent(
    state: RandomReciterUiState,
    onBackClick: () -> Unit,
    onGoToReciterClick: (HomeReciterUiState) -> Unit,
    onRetryClick: () -> Unit,
    onReciterSelected: (HomeReciterUiState, Int) -> Unit
) {
    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(Res.string.random_reciter_dialog_title),
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Theme.color.surfaces.surface)
        ) {
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            if (state.error != null || state.reciters.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.error ?: "لا يوجد قارئ متوفر حالياً",
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Theme.color.brand.primary)
                            .clickable(onClick = onRetryClick)
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.retry),
                            style = Theme.textStyle.title.mediumMedium14,
                            color = Color.White
                        )
                    }
                }
                return@Scaffold
            }

            // Main Random Selection Reel View
            val coroutineScope = rememberCoroutineScope()
            val listState = rememberLazyListState()
            var isSpinning by remember { mutableStateOf(false) }
            var currentSpinCount by remember { mutableIntStateOf(0) }
            val cardScale = remember { Animatable(1f) }

            // Infinite repeated reciter list for fast vertical scrolling reel
            val repeatCount = 60
            val fullReelList = remember(state.reciters) {
                List(repeatCount) { state.reciters }.flatten()
            }

            fun triggerFastReelScroll() {
                if (isSpinning || state.reciters.isEmpty()) return
                coroutineScope.launch {
                    isSpinning = true
                    cardScale.snapTo(1f)

                    // Pick random target index in base reciters list
                    val targetIndexInBase = Random.nextInt(state.reciters.size)
                    val targetReciter = state.reciters[targetIndexInBase]

                    // Compute target item index deep in the repeated list
                    val targetLoop = Random.nextInt(25, 45)
                    val targetItemIndex = (targetLoop * state.reciters.size) + targetIndexInBase

                    // Animate fast vertical scroll to target item with realistic deceleration easing
                    listState.animateScrollToItem(
                        index = targetItemIndex,
                        scrollOffset = -110 // center offset inside 320dp height container
                    )

                    // Lock on target reciter and celebrate
                    onReciterSelected(targetReciter, targetIndexInBase)
                    isSpinning = false

                    cardScale.animateTo(
                        targetValue = 1.15f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    cardScale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                    )
                }
            }

            // Auto-trigger reel scroll when screen is first displayed
            LaunchedEffect(state.reciters) {
                if (state.reciters.isNotEmpty()) {
                    triggerFastReelScroll()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header prompt text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isSpinning) {
                            stringResource(Res.string.picking_random_reciter)
                        } else {
                            "✨ القارئ المقترح لك ✨"
                        },
                        style = Theme.textStyle.headline.mediumMedium18,
                        color = if (isSpinning) Theme.color.surfaces.onSurfaceVariant else Theme.color.brand.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "اسحب أو اضغط للتدوير لاكتشاف قارئ عشوائي",
                        style = Theme.textStyle.body.mediumMedium12,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Vertical Slot Machine Reel Box Container (Height: 310.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Theme.color.surfaces.surfaceVariant.copy(alpha = 0.3f))
                        .border(
                            width = 1.dp,
                            color = Theme.color.surfaces.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Central Highlight Frame (Selection Window)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(90.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Theme.color.brand.primary.copy(alpha = 0.12f))
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(Theme.color.gradients.primary),
                                shape = RoundedCornerShape(20.dp)
                            )
                    )

                    // Vertical Scrolling Reel List
                    LazyColumn(
                        state = listState,
                        userScrollEnabled = !isSpinning,
                        contentPadding = PaddingValues(vertical = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(fullReelList) { index, reciter ->
                            val isCurrentSelected = !isSpinning && state.selectedReciter?.id == reciter.id

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .padding(horizontal = 24.dp)
                                    .let {
                                        if (isCurrentSelected) it.scale(cardScale.value) else it
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Image(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isCurrentSelected) 2.dp else 0.dp,
                                            color = if (isCurrentSelected) Theme.color.brand.primary else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                    model = reciter.imageUrl.takeIf { it.isNotBlank() },
                                    contentDescription = reciter.name,
                                    contentScale = ContentScale.Crop,
                                    placeholder = painterResource(Res.drawable.uns_app_icon),
                                    error = painterResource(Res.drawable.uns_app_icon),
                                    fallback = painterResource(Res.drawable.uns_app_icon)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reciter.name,
                                        style = Theme.textStyle.title.largeBold16,
                                        color = if (isCurrentSelected) Theme.color.brand.primary else Theme.color.surfaces.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "القرآن الكريم",
                                        style = Theme.textStyle.body.mediumMedium12,
                                        color = Theme.color.surfaces.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Top & Bottom Gradient Reel Vignette Mask Overlays
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Theme.color.surfaces.surface,
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Theme.color.surfaces.surface
                                    )
                                )
                            )
                    )
                }

                // Selected Reciter Summary & Primary Action Buttons
                val gradientColors = Theme.color.gradients.primary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Primary: "الانتقال لصفحة القارئ"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(gradientColors))
                            .clickable(enabled = !isSpinning && state.selectedReciter != null) {
                                state.selectedReciter?.let { onGoToReciterClick(it) }
                            }
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.go_to_reciter_profile),
                            style = Theme.textStyle.title.mediumMedium16,
                            color = Color.White
                        )
                    }

                    // Secondary: "اختيار قارئ آخر 🔀"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Theme.color.surfaces.surfaceVariant.copy(alpha = 0.5f))
                            .clickable(enabled = !isSpinning) {
                                triggerFastReelScroll()
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_shuffle_24),
                                contentDescription = null,
                                tint = Theme.color.surfaces.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(Res.string.spin_again),
                                style = Theme.textStyle.title.mediumMedium14,
                                color = Theme.color.surfaces.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
