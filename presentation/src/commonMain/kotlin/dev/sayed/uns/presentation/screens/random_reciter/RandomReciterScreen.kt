package dev.sayed.uns.presentation.screens.random_reciter

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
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
import uns.presentation.generated.resources.random_reciter_choosing
import uns.presentation.generated.resources.random_reciter_dialog_title
import uns.presentation.generated.resources.random_reciter_empty
import uns.presentation.generated.resources.random_reciter_error
import uns.presentation.generated.resources.random_reciter_hint
import uns.presentation.generated.resources.random_reciter_spin_again
import uns.presentation.generated.resources.random_reciter_start
import uns.presentation.generated.resources.retry
import uns.presentation.generated.resources.uns_app_icon
import kotlin.math.absoluteValue
import kotlin.math.floor
import kotlin.random.Random

private val SereneWheelEasing = CubicBezierEasing(0.18f, 0.90f, 0.24f, 1.0f)
private val WheelViewportHeight = 360.dp
private val CenterCardSize = 132.dp
private val SlotSpacing = 100.dp
private const val VISIBLE_NEIGHBOR_SLOTS = 3
private const val SPIN_DURATION_MS = 2400
private const val MIN_SPIN_STEPS = 16
private const val MAX_VELOCITY_FOR_BLUR = 18f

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
        onSetHasStarted = viewModel::setHasStarted,
        onSpinningChanged = viewModel::onSpinningChanged
    )
}

@Composable
fun RandomReciterContent(
    state: RandomReciterUiState,
    onBackClick: () -> Unit,
    onGoToReciterClick: (HomeReciterUiState) -> Unit,
    onRetryClick: () -> Unit,
    onReciterSelected: (HomeReciterUiState, Int) -> Unit,
    onSetHasStarted: (Boolean) -> Unit,
    onSpinningChanged: (Boolean) -> Unit = {}
) {
    Scaffold(
        fullScreen = true,
        backgroundColor = Theme.color.surfaces.surface,
        topBar = {
            AppBar(
                title = stringResource(Res.string.random_reciter_dialog_title),
                onBackClick = onBackClick
            )
        }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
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
                    val errorText = when {
                        state.error != null -> state.error.ifBlank {
                            stringResource(Res.string.random_reciter_error)
                        }
                        else -> stringResource(Res.string.random_reciter_empty)
                    }
                    Text(
                        text = errorText,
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

            // Continuous monotonic progress — never snaps back to 0 on re-spin
            val wheelProgress = remember { Animatable(0f) }
            val centerHighlight = remember { Animatable(0f) }

            val rawSpeed = (wheelProgress.velocity.absoluteValue / MAX_VELOCITY_FOR_BLUR)
                .coerceIn(0f, 1f)
            val motionBlurFactor by animateFloatAsState(
                targetValue = if (isSpinning) rawSpeed else 0f,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                label = "wheel_motion_blur"
            )

            // Gentle breathing aura for calm, spiritual ambiance
            val infiniteTransition = rememberInfiniteTransition(label = "ambient_aura")
            val auraBreath by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "aura_breath"
            )

            fun startSpinning() {
                if (isSpinning || state.reciters.isEmpty()) return
                coroutineScope.launch {
                    val totalReciters = state.reciters.size
                    val currentSlot = floor(wheelProgress.value).toInt()
                    val currentNormalized = ((currentSlot % totalReciters) + totalReciters) % totalReciters

                    // Pick a fresh reciter different from current when possible
                    var chosenIndex = Random.nextInt(totalReciters)
                    if (totalReciters > 1 && chosenIndex == currentNormalized) {
                        chosenIndex = (chosenIndex + Random.nextInt(1, totalReciters)) % totalReciters
                    }

                    val deltaToTarget = (chosenIndex - currentNormalized + totalReciters) % totalReciters
                    val stepsNeeded = if (deltaToTarget < MIN_SPIN_STEPS) {
                        val extraCycles = (MIN_SPIN_STEPS - deltaToTarget + totalReciters - 1) / totalReciters
                        deltaToTarget + extraCycles * totalReciters
                    } else {
                        deltaToTarget
                    }

                    onSetHasStarted(true)
                    isSpinning = true
                    onSpinningChanged(true)

                    // Gently soften highlight ring during glide
                    launch {
                        centerHighlight.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                        )
                    }

                    wheelProgress.animateTo(
                        targetValue = (currentSlot + stepsNeeded).toFloat(),
                        animationSpec = tween(
                            durationMillis = SPIN_DURATION_MS,
                            easing = SereneWheelEasing
                        )
                    )

                    val winningReciter = state.reciters[chosenIndex]
                    onReciterSelected(winningReciter, chosenIndex)
                    isSpinning = false
                    onSpinningChanged(false)

                    // Soft, understated settle glow + gentle breathing scale
                    centerHighlight.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
            }

            val auraAlpha = if (isSpinning) {
                0.14f + auraBreath * 0.06f
            } else if (state.hasStarted) {
                0.20f + auraBreath * 0.08f
            } else {
                0.10f + auraBreath * 0.05f
            }

            val primaryColor = Theme.color.brand.primary
            val surfaceColor = Theme.color.surfaces.surface

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Centered Wheel Viewport with soft ambient aura & edge fades
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WheelViewportHeight)
                        .clip(RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // Ambient radial glow behind the center card (harmonious in both dark & light themes)
                    Box(
                        modifier = Modifier
                            .size(280.dp)
                            .graphicsLayer {
                                val s = 0.94f + auraBreath * 0.08f + centerHighlight.value * 0.06f
                                scaleX = s
                                scaleY = s
                            }
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = auraAlpha),
                                        primaryColor.copy(alpha = auraAlpha * 0.35f),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )

                    AnimatedContent(
                        targetState = state.hasStarted,
                        transitionSpec = {
                            fadeIn(tween(420, easing = FastOutSlowInEasing)) togetherWith
                                fadeOut(tween(260, easing = FastOutSlowInEasing))
                        },
                        label = "wheel_state_crossfade"
                    ) { started ->
                        if (!started) {
                            IdleWheelPlaceholder(
                                auraBreath = auraBreath
                            )
                        } else {
                            SmoothReciterWheel(
                                reciters = state.reciters,
                                progress = wheelProgress.value,
                                motionBlurFactor = motionBlurFactor,
                                settleHighlight = centerHighlight.value,
                                isSpinning = isSpinning
                            )
                        }
                    }

                    // Soft center focus halo frame (always anchored harmoniously at center)
                    val frameScale by animateFloatAsState(
                        targetValue = when {
                            isSpinning -> 0.96f
                            state.hasStarted -> 1f + centerHighlight.value * 0.03f
                            else -> 1f + auraBreath * 0.025f
                        },
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "center_frame_scale"
                    )
                    val frameBorderAlpha by animateFloatAsState(
                        targetValue = when {
                            isSpinning -> 0.45f
                            state.hasStarted -> 0.92f
                            else -> 0.55f
                        },
                        animationSpec = tween(320),
                        label = "center_frame_alpha"
                    )
                    Box(
                        modifier = Modifier
                            .size(CenterCardSize + 10.dp)
                            .graphicsLayer {
                                scaleX = frameScale
                                scaleY = frameScale
                                alpha = frameBorderAlpha
                            }
                            .border(
                                width = if (state.hasStarted && !isSpinning) 2.5.dp else 1.5.dp,
                                brush = Brush.linearGradient(Theme.color.gradients.primary),
                                shape = CircleShape
                            )
                    )

                    // Top edge soft fade mask into surface
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(76.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(surfaceColor, Color.Transparent)
                                )
                            )
                    )

                    // Bottom edge soft fade mask into surface
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(76.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, surfaceColor)
                                )
                            )
                    )
                }

                // Bottom area: Fixed-height label slot (zero layout jump) + buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val captionState = when {
                        !state.hasStarted -> CaptionState.Idle
                        isSpinning -> CaptionState.Spinning
                        state.selectedReciter != null -> CaptionState.Selected(state.selectedReciter.name)
                        else -> CaptionState.Idle
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = captionState,
                            transitionSpec = {
                                (fadeIn(tween(320, easing = FastOutSlowInEasing)) +
                                    slideInVertically(tween(320)) { it / 4 }) togetherWith
                                    (fadeOut(tween(180)) +
                                        slideOutVertically(tween(180)) { -it / 4 })
                            },
                            label = "reciter_caption_transition"
                        ) { caption ->
                            when (caption) {
                                CaptionState.Idle -> {
                                    Text(
                                        text = stringResource(Res.string.random_reciter_hint),
                                        style = Theme.textStyle.body.mediumMedium14,
                                        color = Theme.color.surfaces.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                CaptionState.Spinning -> {
                                    Text(
                                        text = stringResource(Res.string.random_reciter_choosing),
                                        style = Theme.textStyle.body.mediumMedium14,
                                        color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                                is CaptionState.Selected -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = caption.name,
                                            style = Theme.textStyle.display.largeBold20,
                                            color = Theme.color.surfaces.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .height(3.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(Theme.color.gradients.primary)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Primary CTA
                    Button(
                        text = if (!state.hasStarted) {
                            stringResource(Res.string.random_reciter_start)
                        } else {
                            stringResource(Res.string.go_to_reciter_profile)
                        },
                        onClick = {
                            if (!state.hasStarted) {
                                startSpinning()
                            } else {
                                state.selectedReciter?.let { onGoToReciterClick(it) }
                            }
                        },
                        isEnabled = !isSpinning && (!state.hasStarted || state.selectedReciter != null)
                    )

                    // Secondary Action: Spin Again
                    AnimatedVisibility(
                        visible = state.hasStarted,
                        enter = fadeIn(tween(320)) + expandVertically(tween(320)),
                        exit = fadeOut(tween(180)) + shrinkVertically(tween(180))
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                text = stringResource(Res.string.random_reciter_spin_again),
                                isEnabled = !isSpinning,
                                onClick = { startSpinning() }
                            )
                        }
                    }
                }
            }
        }
    }
}

private sealed interface CaptionState {
    data object Idle : CaptionState
    data object Spinning : CaptionState
    data class Selected(val name: String) : CaptionState
}

@Composable
private fun IdleWheelPlaceholder(
    auraBreath: Float
) {
    val slotSpacingPx = with(LocalDensity.current) { SlotSpacing.toPx() }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        for (offset in -2..2) {
            val distance = offset.absoluteValue.toFloat()
            val scale = when (offset.absoluteValue) {
                0 -> 1f + auraBreath * 0.02f
                1 -> 0.62f
                else -> 0.42f
            }
            val alpha = when (offset.absoluteValue) {
                0 -> 1f
                1 -> 0.38f + auraBreath * 0.06f
                else -> 0.16f
            }

            Box(
                modifier = Modifier
                    .size(CenterCardSize)
                    .zIndex(-distance)
                    .graphicsLayer {
                        translationY = offset * slotSpacingPx
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .clip(CircleShape)
                    .background(
                        if (offset == 0) {
                            Theme.color.surfaces.surfaceContainer
                        } else {
                            Theme.color.surfaces.surfaceVariant.copy(alpha = 0.7f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "؟",
                    style = if (offset == 0) {
                        Theme.textStyle.display.largeBold24
                    } else {
                        Theme.textStyle.headline.mediumMedium18
                    },
                    color = if (offset == 0) {
                        Theme.color.brand.primary
                    } else {
                        Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.55f)
                    }
                )
            }
        }
    }
}

@Composable
private fun SmoothReciterWheel(
    reciters: List<HomeReciterUiState>,
    progress: Float,
    motionBlurFactor: Float,
    settleHighlight: Float,
    isSpinning: Boolean
) {
    val totalReciters = reciters.size
    if (totalReciters == 0) return

    val slotSpacingPx = with(LocalDensity.current) { SlotSpacing.toPx() }
    val baseSlot = floor(progress).toInt()
    val fraction = progress - baseSlot

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        for (slotIndex in (baseSlot - VISIBLE_NEIGHBOR_SLOTS)..(baseSlot + VISIBLE_NEIGHBOR_SLOTS)) {
            key(slotIndex) {
                val reciterIndex = ((slotIndex % totalReciters) + totalReciters) % totalReciters
                val reciter = reciters[reciterIndex]

                val relativeOffset = (slotIndex - baseSlot) - fraction
                val distance = relativeOffset.absoluteValue

                // Smooth curved perspective falloff
                val scale = (1f - (distance * 0.28f)).coerceIn(0.38f, 1.0f) +
                    if (distance < 0.15f && !isSpinning) settleHighlight * 0.03f else 0f

                val alpha = when {
                    distance <= 1f -> 1f - (distance * 0.44f) // 1.0 -> 0.56
                    distance <= 2f -> 0.56f - ((distance - 1f) * 0.34f) // 0.56 -> 0.22
                    distance <= 2.85f -> (0.22f * (1f - (distance - 2f) / 0.85f)).coerceAtLeast(0f)
                    else -> 0f
                }

                // Harmonious Depth-of-Field blur + silky velocity-coupled motion blur
                val depthBlur = (distance * 2.8f).coerceIn(0f, 8.5f)
                val velocityBlur = motionBlurFactor * 4.5f
                val totalBlurDp = (depthBlur + velocityBlur).coerceIn(0f, 12f).dp

                val translationYPx = relativeOffset * slotSpacingPx

                Box(
                    modifier = Modifier
                        .size(CenterCardSize)
                        .zIndex(-distance)
                        .graphicsLayer {
                            translationY = translationYPx
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .clip(CircleShape)
                        .background(Theme.color.surfaces.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .then(
                                if (totalBlurDp > 0.2.dp) Modifier.blur(totalBlurDp) else Modifier
                            ),
                        model = reciter.imageUrl.takeIf { it.isNotBlank() },
                        contentDescription = if (distance < 0.3f) reciter.name else null,
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(Res.drawable.uns_app_icon),
                        error = painterResource(Res.drawable.uns_app_icon),
                        fallback = painterResource(Res.drawable.uns_app_icon)
                    )

                    // Subtle veil overlay on non-center cards for graceful focus separation
                    // (ensures smooth frosted depth even on Android < 12 where Modifier.blur is limited)
                    if (distance > 0.05f || motionBlurFactor > 0.05f) {
                        val veilAlpha = ((distance * 0.20f) + (motionBlurFactor * 0.10f))
                            .coerceIn(0f, 0.55f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Theme.color.surfaces.surface.copy(alpha = veilAlpha))
                        )
                    }
                }
            }
        }
    }
}
