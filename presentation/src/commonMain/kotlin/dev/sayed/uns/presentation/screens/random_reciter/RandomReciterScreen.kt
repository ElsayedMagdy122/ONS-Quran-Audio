package dev.sayed.uns.presentation.screens.random_reciter

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.go_to_reciter_profile
import uns.presentation.generated.resources.random_reciter_dialog_title
import uns.presentation.generated.resources.retry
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
                .background(Theme.color.surfaces.surface),
            contentAlignment = Alignment.Center
        ) {
            if (state.isLoading) {
                CircularProgressIndicator()
                return@Scaffold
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
                return@Scaffold
            }

            val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
            var isSpinning by remember { mutableStateOf(false) }

            // Slot indices for the 5 vertical slots: [-2, -1, 0 (Center), +1, +2]
            var slotMinus2Index by remember { mutableIntStateOf(0) }
            var slotMinus1Index by remember { mutableIntStateOf(1) }
            var centerIndex by remember { mutableIntStateOf(2) }
            var slotPlus1Index by remember { mutableIntStateOf(3) }
            var slotPlus2Index by remember { mutableIntStateOf(4) }

            val centerScale = remember { Animatable(1f) }

            fun startSpinning() {
                if (isSpinning || state.reciters.isEmpty()) return
                coroutineScope.launch {
                    isSpinning = true
                    centerScale.snapTo(0.8f)

                    val totalReciters = state.reciters.size
                    val targetIndex = Random.nextInt(totalReciters)

                    // Slot machine easing: start fast, gradually slow down with blur/speed effect
                    val delays = listOf(
                        25L, 25L, 30L, 35L, 45L, 60L, 80L, 110L, 150L, 200L, 280L, 380L
                    )

                    for (d in delays) {
                        slotMinus2Index = Random.nextInt(totalReciters)
                        slotMinus1Index = Random.nextInt(totalReciters)
                        centerIndex = Random.nextInt(totalReciters)
                        slotPlus1Index = Random.nextInt(totalReciters)
                        slotPlus2Index = Random.nextInt(totalReciters)
                        delay(d)
                    }

                    // Land smoothly on target
                    centerIndex = targetIndex
                    slotMinus2Index = (targetIndex - 2 + totalReciters) % totalReciters
                    slotMinus1Index = (targetIndex - 1 + totalReciters) % totalReciters
                    slotPlus1Index = (targetIndex + 1) % totalReciters
                    slotPlus2Index = (targetIndex + 2) % totalReciters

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

            LaunchedEffect(state.reciters) {
                if (state.reciters.isNotEmpty()) {
                    startSpinning()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Title
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isSpinning) "جاري اختيار قارئ عشوائي..." else "القارئ المقترح لك",
                        style = Theme.textStyle.headline.mediumMedium18,
                        color = if (isSpinning) Theme.color.surfaces.onSurfaceVariant else Theme.color.brand.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "اضغط للتدوير لاكتشاف قارئ جديد",
                        style = Theme.textStyle.body.mediumMedium12,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Vertical Circular Slot Wheel Container with Motion Blur/Fade Effect
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Slot -2 (Small, highly blurred/faded)
                    SlotAvatar(
                        reciter = state.reciters.getOrNull(slotMinus2Index),
                        size = 52.dp,
                        alpha = if (isSpinning) 0.15f else 0.3f,
                        scale = 0.65f
                    )

                    // Slot -1 (Medium)
                    SlotAvatar(
                        reciter = state.reciters.getOrNull(slotMinus1Index),
                        size = 70.dp,
                        alpha = if (isSpinning) 0.35f else 0.6f,
                        scale = 0.8f
                    )

                    // Slot 0 (Center - Large, crisp, active with primary gradient border)
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .scale(centerScale.value)
                            .clip(CircleShape)
                            .border(
                                width = if (isSpinning) 1.5.dp else 3.dp,
                                brush = Brush.linearGradient(Theme.color.gradients.primary),
                                shape = CircleShape
                            )
                            .background(Theme.color.surfaces.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        val currentReciter = state.reciters.getOrNull(centerIndex) ?: state.selectedReciter
                        Image(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .let { if (isSpinning) it.alpha(0.7f) else it },
                            model = currentReciter?.imageUrl?.takeIf { it.isNotBlank() },
                            contentDescription = currentReciter?.name,
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(Res.drawable.uns_app_icon),
                            error = painterResource(Res.drawable.uns_app_icon),
                            fallback = painterResource(Res.drawable.uns_app_icon)
                        )
                    }

                    // Slot +1 (Medium)
                    SlotAvatar(
                        reciter = state.reciters.getOrNull(slotPlus1Index),
                        size = 70.dp,
                        alpha = if (isSpinning) 0.35f else 0.6f,
                        scale = 0.8f
                    )

                    // Slot +2 (Small)
                    SlotAvatar(
                        reciter = state.reciters.getOrNull(slotPlus2Index),
                        size = 52.dp,
                        alpha = if (isSpinning) 0.15f else 0.3f,
                        scale = 0.65f
                    )
                }

                // Selected Reciter Name & Design System Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val activeReciter = state.selectedReciter
                    if (activeReciter != null && !isSpinning) {
                        Text(
                            text = activeReciter.name,
                            style = Theme.textStyle.headline.mediumMedium18,
                            color = Theme.color.surfaces.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // Primary Button: Go to reciter profile
                    Button(
                        text = stringResource(Res.string.go_to_reciter_profile),
                        onClick = {
                            state.selectedReciter?.let { onGoToReciterClick(it) }
                        },
                        isEnabled = !isSpinning && state.selectedReciter != null
                    )

                    // Secondary Button: Spin again (OutlinedButton)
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

@Composable
fun SlotAvatar(
    reciter: HomeReciterUiState?,
    size: Dp,
    alpha: Float,
    scale: Float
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
        Image(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            model = reciter?.imageUrl?.takeIf { it.isNotBlank() },
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(Res.drawable.uns_app_icon),
            error = painterResource(Res.drawable.uns_app_icon),
            fallback = painterResource(Res.drawable.uns_app_icon)
        )
    }
}
