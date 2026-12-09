package dev.sayed.uns.presentation.screens.insights

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.modifiers.shimmer

@Composable
fun InsightsScreenShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Filter chips shimmer
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .width(90.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .shimmer(shape = RoundedCornerShape(50.dp))
                )
            }
        }

        // Main metric card shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmer(shape = RoundedCornerShape(20.dp))
        )

        // Top Reciter card shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmer(shape = RoundedCornerShape(20.dp))
        )

        // Daily goal card shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmer(shape = RoundedCornerShape(20.dp))
        )
    }
}
