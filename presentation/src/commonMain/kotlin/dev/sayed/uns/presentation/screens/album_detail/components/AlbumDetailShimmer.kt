package dev.sayed.uns.presentation.screens.album_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.modifiers.shimmer

@Composable
fun AlbumDetailShimmer(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Top Cover & Info Row Shimmer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Cover Box Shimmer
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .shimmer(shape = RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Category / Tag Line Shimmer
                Box(
                    modifier = Modifier
                        .width(110.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer(shape = RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Album Title Line Shimmer
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(22.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer(shape = RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Reciter / Riwaya Line Shimmer
                Box(
                    modifier = Modifier
                        .width(130.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer(shape = RoundedCornerShape(4.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Action Buttons Row Shimmer (Play + Shuffle + Download)
        Row(
            modifier = Modifier.fillMaxWidth(),
<<<<<<< HEAD
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
=======
            horizontalArrangement = Arrangement.spacedBy(12.dp)
>>>>>>> origin/develop
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
<<<<<<< HEAD
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .shimmer(shape = RoundedCornerShape(22.dp))
=======
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .shimmer(shape = RoundedCornerShape(24.dp))
>>>>>>> origin/develop
            )

            Box(
                modifier = Modifier
<<<<<<< HEAD
                    .size(40.dp)
                    .clip(CircleShape)
                    .shimmer(shape = CircleShape)
=======
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .shimmer(shape = RoundedCornerShape(24.dp))
>>>>>>> origin/develop
            )

            Box(
                modifier = Modifier
<<<<<<< HEAD
                    .size(40.dp)
                    .clip(CircleShape)
                    .shimmer(shape = CircleShape)
=======
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .shimmer(shape = RoundedCornerShape(24.dp))
>>>>>>> origin/develop
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tracks Shimmer List
        repeat(7) {
            TrackItemShimmer()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun TrackItemShimmer(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Surah Number Circle Shimmer
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .shimmer(shape = CircleShape)
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Surah Title & Duration Lines Shimmer
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(shape = RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(shape = RoundedCornerShape(4.dp))
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Action Icon Shimmer
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .shimmer(shape = CircleShape)
        )
    }
}
