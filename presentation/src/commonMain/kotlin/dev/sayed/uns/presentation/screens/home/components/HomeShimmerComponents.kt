package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.Box
import dev.sayed.uns.designsystem.components.Column
import dev.sayed.uns.designsystem.modifiers.shimmer

@Composable
fun SectionTitleShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 40.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun RecitersHeaderShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
        Box(
            modifier = Modifier
                .width(110.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(50.dp))
                .shimmer(shape = RoundedCornerShape(50.dp))
        )
    }
}

@Composable
fun ReciterCardShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .width(92.dp)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .shimmer(shape = CircleShape)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun QuranAlbumCardShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(124.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmer(shape = RoundedCornerShape(12.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(14.dp)
                .padding(horizontal = 2.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(72.dp)
                .height(12.dp)
                .padding(horizontal = 2.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun PlaylistCardShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(ActiveCardWidth)
                .height(ActiveCardHeight)
                .clip(RoundedCornerShape(PlaylistCardCorner))
                .shimmer(shape = RoundedCornerShape(PlaylistCardCorner))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(220.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(6.dp)
                .clip(CircleShape)
                .shimmer(shape = CircleShape)
        )
    }
}
