package dev.sayed.uns.presentation.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.modifiers.shimmer
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme

private val HorizontalPadding = 16.dp
private val SectionContentSpacing = 12.dp
private val SectionTopSpacing = 24.dp
private val AlbumItemSpacing = 12.dp
private val ReciterItemSpacing = 12.dp

@Composable
fun HomeHeaderShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = HorizontalPadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmer(shape = RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer(shape = RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(130.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer(shape = RoundedCornerShape(4.dp))
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmer(shape = RoundedCornerShape(12.dp))
            )
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmer(shape = RoundedCornerShape(12.dp))
            )
        }
    }
}

@Composable
fun SectionTitleShimmer(
    modifier: Modifier = Modifier,
    hasSeeAll: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 40.dp)
            .padding(horizontal = HorizontalPadding),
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
        if (hasSeeAll) {
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(shape = RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun RecitersHeaderShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .padding(horizontal = HorizontalPadding),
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
fun ContinueListeningCardShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .width(220.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .shimmer(shape = RoundedCornerShape(10.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(90.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(shape = RoundedCornerShape(4.dp))
            )
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(shape = RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun ReciterCardShimmer(
    modifier: Modifier = Modifier,
    cardWidth: Dp? = 92.dp
) {
    Column(
        modifier = modifier
            .let { m -> if (cardWidth != null) m.width(cardWidth) else m }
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
fun QuranAlbumCardShimmer(
    modifier: Modifier = Modifier,
    cardWidth: Dp? = 124.dp,
    imageHeight: Dp = 150.dp
) {
    Column(
        modifier = modifier.let { m -> if (cardWidth != null) m.width(cardWidth) else m },
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .clip(RoundedCornerShape(12.dp))
                .shimmer(shape = RoundedCornerShape(12.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .fillMaxWidth(0.85f)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .fillMaxWidth(0.6f)
                .height(12.dp)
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
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .shimmer(shape = CircleShape)
            )
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .shimmer(shape = CircleShape)
                )
            }
        }
    }
}

@Composable
fun HomeScreenShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 24.dp)
    ) {
        HomeHeaderShimmer()
        Spacer(modifier = Modifier.height(16.dp))

        SectionTitleShimmer(hasSeeAll = false)
        Spacer(modifier = Modifier.height(SectionContentSpacing))
        LazyRow(
            contentPadding = PaddingValues(horizontal = HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(3) {
                ContinueListeningCardShimmer()
            }
        }

        Spacer(modifier = Modifier.height(SectionTopSpacing))

        SectionTitleShimmer()
        Spacer(modifier = Modifier.height(SectionContentSpacing))
        PlaylistCardShimmer()

        Spacer(modifier = Modifier.height(SectionTopSpacing))

        RecitersHeaderShimmer()
        Spacer(modifier = Modifier.height(SectionContentSpacing))
        LazyRow(
            contentPadding = PaddingValues(horizontal = HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(ReciterItemSpacing)
        ) {
            items(4) {
                ReciterCardShimmer()
            }
        }

        Spacer(modifier = Modifier.height(SectionTopSpacing))

        SectionTitleShimmer()
        Spacer(modifier = Modifier.height(SectionContentSpacing))
        LazyRow(
            contentPadding = PaddingValues(horizontal = HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(AlbumItemSpacing)
        ) {
            items(4) {
                QuranAlbumCardShimmer()
            }
        }
    }
}

@Composable
fun ReciterListItemShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .shimmer(shape = RoundedCornerShape(4.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .shimmer(shape = CircleShape)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(shape = RoundedCornerShape(4.dp))
            )
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(shape = RoundedCornerShape(4.dp))
            )
        }
    }
}

@Preview
@Composable
private fun HomeScreenShimmerPreview() {
    UNSTheme {
        HomeScreenShimmer()
    }
}
