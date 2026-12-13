package dev.sayed.uns.presentation.screens.random_reciter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.AppBar
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.OutlinedButton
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
import uns.presentation.generated.resources.random_reciter_dialog_title
import uns.presentation.generated.resources.retry
import uns.presentation.generated.resources.uns_app_icon
import kotlin.math.absoluteValue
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
        onReciterSelected = viewModel::onReciterSelected,
        onSetHasStarted = viewModel::setHasStarted
    )
}

@Composable
fun RandomReciterContent(
    state: RandomReciterUiState,
    onBackClick: () -> Unit,
    onGoToReciterClick: (HomeReciterUiState) -> Unit,
    onRetryClick: () -> Unit,
    onReciterSelected: (HomeReciterUiState, Int) -> Unit,
    onSetHasStarted: (Boolean) -> Unit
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
                .background(Theme.color.surfaces.surface),
            contentAlignment = Alignment.Center
        ) {
            if (state.isLoading) {
                CircularProgressIndicator()
                return@Box
            }

            if (state.error != null || state.reciters.isEmpty()) {
                Column(
                    modifier = Modifier.padding(24.dp),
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
                    Button(
                        text = stringResource(Res.string.retry),
                        onClick = onRetryClick,
                        modifier = Modifier.width(160.dp)
                    )
                }
                return@Box
            }

            val coroutineScope = rememberCoroutineScope()
            var isSpinning by remember { mutableStateOf(false) }

            // Smooth continuous animation progress for the spinning wheel (0f to 1f)
            val spinAnimatable = remember { Animatable(0f) }
            var targetIndex by remember { mutableIntStateOf(0) }
            val centerScale = remember { Animatable(1f) }

            fun startSpinning() {
                if (isSpinning || state.reciters.isEmpty()) return
                coroutineScope.launch {
                    onSetHasStarted(true)
                    isSpinning = true
                    centerScale.snapTo(0.85f)

                    val totalReciters = state.reciters.size
                    targetIndex = Random.nextInt(totalReciters)
                    // Add extra full turns (e.g. 3 full cycles of totalReciters) plus targetIndex offset
                    val totalSteps = (totalReciters * 3) + targetIndex

                    spinAnimatable.snapTo(0f)
                    spinAnimatable.animateTo(
                        targetValue = totalSteps.toFloat(),
                        animationSpec = tween(
                            durationMillis = 900, // Faster spinning movement
                            easing = FastOutSlowInEasing
                        )
                    )

                    val winningReciter = state.reciters[targetIndex]
                    onReciterSelected(winningReciter, targetIndex)
                    isSpinning = false

                    // Spring pop-up effect on center avatar
                    centerScale.animateTo(
                        targetValue = 1.15f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    centerScale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(200)
                    )
                }
            }

            // Compute current indices based on continuous animation progress
            val totalReciters = state.reciters.size
            val currentProgress = spinAnimatable.value
            val centerIndex = if (totalReciters > 0) (currentProgress.toInt() % totalReciters).absoluteValue else 0
            val slotMinus2Index = if (totalReciters > 0) (centerIndex - 2 + totalReciters) % totalReciters else 0
            val slotMinus1Index = if (totalReciters > 0) (centerIndex - 1 + totalReciters) % totalReciters else 0
            val slotPlus1Index = if (totalReciters > 0) (centerIndex + 1) % totalReciters else 0
            val slotPlus2Index = if (totalReciters > 0) (centerIndex + 2) % totalReciters else 0

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Vertical Circular Slot Wheel Container with Motion Blur/Fade Effect
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Slot -2 (Small, highly blurred/faded)
                    SlotAvatar(
                        reciter = if (state.hasStarted) state.reciters.getOrNull(slotMinus2Index) else null,
                        size = 48.dp,
                        alpha = if (!state.hasStarted) 0.05f else if (isSpinning) 0.2f else 0.3f,
                        scale = 0.65f,
                        hasStarted = state.hasStarted,
                        isSpinning = isSpinning
                    )

                    // Slot -1 (Medium)
                    SlotAvatar(
                        reciter = if (state.hasStarted) state.reciters.getOrNull(slotMinus1Index) else null,
                        size = 64.dp,
                        alpha = if (!state.hasStarted) 0.1f else if (isSpinning) 0.4f else 0.6f,
                        scale = 0.8f,
                        hasStarted = state.hasStarted,
                        isSpinning = isSpinning
                    )

                    // Slot 0 (Center - Large, crisp when settled, blurred when spinning)
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .scale(centerScale.value)
                            .clip(CircleShape)
                            .border(
                                width = if (isSpinning) 2.dp else 3.dp,
                                brush = Brush.linearGradient(Theme.color.gradients.primary),
                                shape = CircleShape
                            )
                            .background(Theme.color.surfaces.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!state.hasStarted) {
                            // Question Mark state
                            Text(
                                text = "؟",
                                style = Theme.textStyle.display.largeBold20,
                                color = Theme.color.brand.primary
                            )
                        } else {
                            val currentReciter = state.reciters.getOrNull(centerIndex) ?: state.selectedReciter
                            Image(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .blur(if (isSpinning) 10.dp else 0.dp), // Blurred while spinning, clear when settled
                                model = currentReciter?.imageUrl?.takeIf { it.isNotBlank() },
                                contentDescription = currentReciter?.name,
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(Res.drawable.uns_app_icon),
                                error = painterResource(Res.drawable.uns_app_icon),
                                fallback = painterResource(Res.drawable.uns_app_icon)
                            )
                        }
                    }

                    // Slot +1 (Medium)
                    SlotAvatar(
                        reciter = if (state.hasStarted) state.reciters.getOrNull(slotPlus1Index) else null,
                        size = 64.dp,
                        alpha = if (!state.hasStarted) 0.1f else if (isSpinning) 0.4f else 0.6f,
                        scale = 0.8f,
                        hasStarted = state.hasStarted,
                        isSpinning = isSpinning
                    )

                    // Slot +2 (Small)
                    SlotAvatar(
                        reciter = if (state.hasStarted) state.reciters.getOrNull(slotPlus2Index) else null,
                        size = 48.dp,
                        alpha = if (!state.hasStarted) 0.05f else if (isSpinning) 0.2f else 0.3f,
                        scale = 0.65f,
                        hasStarted = state.hasStarted,
                        isSpinning = isSpinning
                    )
                }

                // Selected Reciter Name & Design System Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val activeReciter = state.selectedReciter
                    if (state.hasStarted && activeReciter != null && !isSpinning) {
                        Text(
                            text = activeReciter.name,
                            style = Theme.textStyle.headline.mediumMedium18,
                            color = Theme.color.surfaces.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Primary Button: Start / Go to reciter profile
                    Button(
                        text = if (!state.hasStarted) "ابدأ التدوير العشوائي" else stringResource(Res.string.go_to_reciter_profile),
                        onClick = {
                            if (!state.hasStarted) {
                                startSpinning()
                            } else {
                                state.selectedReciter?.let { onGoToReciterClick(it) }
                            }
                        },
                        isEnabled = !isSpinning && (state.hasStarted && state.selectedReciter != null || !state.hasStarted)
                    )

                    // Secondary Button: Spin again (OutlinedButton) - Only visible after started
                    AnimatedVisibility(
                        visible = state.hasStarted,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        OutlinedButton(
                            text = "تدوير عشوائي آخر",
                            onClick = {
                                startSpinning()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SlotAvatar(
    reciter: HomeReciterUiState?,
    size: Dp,
    alpha: Float,
    scale: Float,
    hasStarted: Boolean,
    isSpinning: Boolean
) {
    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .alpha(alpha)
            .clip(CircleShape)
            .background(Theme.color.surfaces.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!hasStarted || reciter == null) {
            Text(
                text = "؟",
                style = Theme.textStyle.headline.mediumMedium18,
                color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.5f)
            )
        } else {
            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .blur(if (isSpinning) 8.dp else 0.dp), // Blurred while spinning, clear when settled
                model = reciter.imageUrl.takeIf { it.isNotBlank() },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.uns_app_icon),
                error = painterResource(Res.drawable.uns_app_icon),
                fallback = painterResource(Res.drawable.uns_app_icon)
            )
        }
    }
}
