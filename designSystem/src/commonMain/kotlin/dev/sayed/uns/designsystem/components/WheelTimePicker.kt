package dev.sayed.uns.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.theme.Theme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
fun WheelTimePicker(
    selectedHour12: Int,
    selectedMinute: Int,
    isPm: Boolean,
    amText: String = "صباحاً",
    pmText: String = "مساءً",
    onTimeChanged: (hour12: Int, minute: Int, isPm: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val hours = (1..12).toList()
    val minutes = (0..59).toList()
    val periods = listOf(amText, pmText)

    val initialHourIndex = 1000 * hours.size + (selectedHour12 - 1).coerceIn(0, 11)
    val initialMinuteIndex = 1000 * minutes.size + selectedMinute.coerceIn(0, 59)
    val initialPeriodIndex = if (isPm) 1 else 0

    val hourState = rememberLazyListState(initialFirstVisibleItemIndex = initialHourIndex)
    val minuteState = rememberLazyListState(initialFirstVisibleItemIndex = initialMinuteIndex)
    val periodState = rememberLazyListState(initialFirstVisibleItemIndex = initialPeriodIndex)

    val hourFling = rememberSnapFlingBehavior(lazyListState = hourState)
    val minuteFling = rememberSnapFlingBehavior(lazyListState = minuteState)
    val periodFling = rememberSnapFlingBehavior(lazyListState = periodState)

    LaunchedEffect(hourState, minuteState, periodState) {
        snapshotFlow { 
            Triple(
                hourState.firstVisibleItemIndex,
                minuteState.firstVisibleItemIndex,
                periodState.firstVisibleItemIndex
            )
        }
            .distinctUntilChanged()
            .collect { (hIdx, mIdx, pIdx) ->
                val h = hours[hIdx % hours.size]
                val m = minutes[mIdx % minutes.size]
                val pm = pIdx.coerceIn(0, periods.size - 1) == 1
                onTimeChanged(h, m, pm)
            }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.color.surfaces.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Theme.color.brand.primary.copy(alpha = 0.15f))
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WheelColumn(
                state = hourState,
                flingBehavior = hourFling,
                items = hours,
                formatter = { it.toString().padStart(2, '0') },
                width = 64.dp,
                isInfinite = true
            )

            Text(
                text = ":",
                style = Theme.textStyle.title.largeBold16,
                color = Theme.color.surfaces.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            WheelColumn(
                state = minuteState,
                flingBehavior = minuteFling,
                items = minutes,
                formatter = { it.toString().padStart(2, '0') },
                width = 64.dp,
                isInfinite = true
            )

            Spacer(modifier = Modifier.width(8.dp))

            WheelColumn(
                state = periodState,
                flingBehavior = periodFling,
                items = periods,
                formatter = { it },
                width = 72.dp,
                isInfinite = false
            )
        }
    }
}

@Composable
fun <T> WheelColumn(
    state: androidx.compose.foundation.lazy.LazyListState,
    flingBehavior: androidx.compose.foundation.gestures.FlingBehavior,
    items: List<T>,
    formatter: (T) -> String,
    width: androidx.compose.ui.unit.Dp,
    isInfinite: Boolean = true,
    modifier: Modifier = Modifier
) {
    val visibleItemsCount = 3
    val itemHeight = 36.dp

    Box(
        modifier = modifier
            .width(width)
            .height(itemHeight * visibleItemsCount),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = state,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(
                count = if (isInfinite) Int.MAX_VALUE else items.size,
                itemContent = { rawIndex ->
                    val index = if (isInfinite) rawIndex % items.size else rawIndex
                    val item = items[index]
                    Box(
                        modifier = Modifier
                            .height(itemHeight)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatter(item),
                            style = Theme.textStyle.title.mediumMedium16,
                            color = Theme.color.surfaces.onSurface
                        )
                    }
                }
            )
        }
    }
}
