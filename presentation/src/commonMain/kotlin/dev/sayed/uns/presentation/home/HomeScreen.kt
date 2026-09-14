package dev.sayed.uns.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.player.AudioMetadata
import dev.sayed.uns.presentation.home.components.BlurredBackground
import dev.sayed.uns.presentation.home.components.ReciterCard
import dev.sayed.uns.presentation.home.components.SectionTitle
import dev.sayed.uns.presentation.home.components.forYouPlayLists
import dev.sayed.uns.presentation.home.model.PlaylistUiState
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_arrow

import dev.sayed.uns.presentation.home.components.TrackItem

import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.player.AudioSource
import org.koin.compose.koinInject

@Composable
fun HomeScreen(navController: NavController) {
    val audioPlayer: AudioPlayer = koinInject()
    val playlists = remember {
        listOf(
            PlaylistUiState(
                id = "minsh_murattal",
                title = "المصحف المرتل",
                description = "محمد صديق المنشاوي • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/00/ee/61/00ee61039099595e831297f0661cdbe2.jpg",
            ),
            PlaylistUiState(
                id = "basit_mjwd",
                title = "المصحف المجود",
                description = "عبد الباسط عبد الصمد • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg",
            ),
            PlaylistUiState(
                id = "husr_murattal",
                title = "المصحف المرتل",
                description = "محمود خليل الحصري • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
            ),
            PlaylistUiState(
                id = "mustafa_mjwd",
                title = "المصحف المجود",
                description = "مصطفى إسماعيل • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/1a/5c/4b/1a5c4b6b1d1d1d1d1d1d1d1d1d1d1d1d.jpg", // Simulated Pinterest URL
            )
        )
    }

    val pagerState = rememberPagerState(
        initialPage = playlists.size * 100,
        pageCount = { Int.MAX_VALUE }
    )

    val currentPlaylist by remember(pagerState, playlists) {
        derivedStateOf { playlists.getOrNull(pagerState.currentPage % playlists.size) }
    }

    val reciters = remember {
        listOf(
            Triple("محمد صديق المنشاوي", "https://i.pinimg.com/736x/00/ee/61/00ee61039099595e831297f0661cdbe2.jpg", "https://server10.mp3quran.net/minsh/"),
            Triple("عبد الباسط عبد الصمد", "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg", "https://server13.mp3quran.net/basit_mjwd/"),
            Triple("محمود خليل الحصري", "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg", "https://server13.mp3quran.net/husr/"),
            Triple("مصطفى إسماعيل", "https://i.pinimg.com/736x/1a/5c/4b/1a5c4b6b1d1d1d1d1d1d1d1d1d1d1d1d.jpg", "https://server8.mp3quran.net/mustafa/"),
            Triple("محمود علي البنا", "https://i.pinimg.com/736x/4c/22/d9/4c22d9b2b2b2b2b2b2b2b2b2b2b2b2b2.jpg", "https://server8.mp3quran.net/banna/"),
            Triple("محمد رفعت", "https://i.pinimg.com/736x/f6/3c/d9/f63cd9b2b2b2b2b2b2b2b2b2b2b2b2b2.jpg", "https://server8.mp3quran.net/rifat/"),
            Triple("ماهر المعيقلي", "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg", "https://server12.mp3quran.net/maher/"),
            Triple("ياسر الدوسري", "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg", "https://server11.mp3quran.net/yasser/"),
        )
    }

    val tracks = remember {
        listOf(
            "سورة الفاتحة" to "001",
            "سورة البقرة" to "002",
            "سورة آل عمران" to "003",
            "سورة النساء" to "004",
            "سورة المائدة" to "005",
            "سورة الأنعام" to "006",
            "سورة الأعراف" to "007",
            "سورة الأنفال" to "008",
            "سورة التوبة" to "009",
            "سورة يونس" to "010",
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        currentPlaylist?.let { playlist ->
            BlurredBackground(
                imageUrl = playlist.imageUrl,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            forYouPlayLists(
                pagerState = pagerState,
                playlists = playlists
            )
            item {
                SectionTitle(
                    modifier = Modifier.padding(top = 8.dp).padding(horizontal = 16.dp),
                    title = "Trend Reciters",
                    trailingText = "See all",
                    trailingIcon = Res.drawable.ic_arrow,
                )
                
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(10) { index ->
                        val reciter = reciters[index % reciters.size]
                        ReciterCard(
                            reciterName = reciter.first,
                            reciterImageUrl = reciter.second
                        )
                    }
                }
            }
            
            item {
                SectionTitle(
                    modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                    title = "Most Played",
                    trailingText = "See all",
                    trailingIcon = Res.drawable.ic_arrow,
                )
                
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    items(2) { columnIndex ->
                        androidx.compose.foundation.layout.Column(
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                            modifier = Modifier.width(300.dp)
                        ) {
                            val baseIndex = columnIndex * 4
                            
                            for (i in 0 until 4) {
                                val trackIndex = (baseIndex + i) % tracks.size
                                val surah = tracks[trackIndex]
                                val trackTitle = surah.first
                                val surahId = surah.second
                                val reciter = reciters[i % reciters.size]
                                val trackArtist = reciter.first
                                val trackUrl = "${reciter.third}$surahId.mp3"

                                TrackItem(
                                    title = trackTitle,
                                    subtitle = trackArtist,
                                    duration = "تلاوة",
                                    onClick = {
                                        audioPlayer.play(
                                            AudioSource.RemoteUrl(
                                                url = trackUrl,
                                                metadata = AudioMetadata(
                                                    title = trackTitle,
                                                    artist = trackArtist,
                                                    imageUrl = reciter.second
                                                )
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionTitle(
                    modifier = Modifier.padding(top = 24.dp).padding(horizontal = 16.dp),
                    title = "Recently Played",
                    trailingText = "See all",
                    trailingIcon = Res.drawable.ic_arrow,
                )
            }

            items(tracks.size) { index ->
                val surah = tracks[index]
                val trackTitle = surah.first
                val surahId = surah.second
                // Use a default reciter for the general list
                val reciter = reciters[index % reciters.size] 
                val trackArtist = reciter.first
                val trackUrl = "${reciter.third}$surahId.mp3"

                TrackItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = trackTitle,
                    subtitle = trackArtist,
                    duration = "سورة رقم $surahId",
                    onClick = {
                        audioPlayer.play(
                            AudioSource.RemoteUrl(
                                url = trackUrl,
                                metadata = AudioMetadata(
                                    title = trackTitle,
                                    artist = trackArtist,
                                    imageUrl = reciter.second
                                )
                            )
                        )
                    }
                )
            }
        }
    }
}
