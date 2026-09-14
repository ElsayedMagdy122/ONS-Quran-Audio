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
                id = "1",
                title = "المصحف المرتل",
                description = "محمود خليل الحصري • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
            ),
            PlaylistUiState(
                id = "2",
                title = "المصحف المرتل",
                description = "عبد الباسط عبد الصمد • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg",
            ),
            PlaylistUiState(
                id = "3",
                title = "المصحف المعلم",
                description = "المنشاوي • حفص عن عاصم",
                imageUrl = "https://i.pinimg.com/736x/00/ee/61/00ee61039099595e831297f0661cdbe2.jpg",
            )
        )
    }

    val pagerState = rememberPagerState(
        initialPage = playlists.size,
        pageCount = { Int.MAX_VALUE }
    )

    val currentPlaylist by remember(pagerState, playlists) {
        derivedStateOf { playlists.getOrNull(pagerState.currentPage % playlists.size) }
    }

    val reciters = remember {
        listOf(
            "محمد صديق المنشاوي" to "https://i.pinimg.com/736x/00/ee/61/00ee61039099595e831297f0661cdbe2.jpg",
            "عبد الباسط عبد الصمد" to "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg",
            "محمود خليل الحصري" to "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
            "مصطفى إسماعيل" to "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1a/Mustafa_Ismail.jpg/220px-Mustafa_Ismail.jpg",
            "محمود علي البنا" to "https://upload.wikimedia.org/wikipedia/ar/thumb/4/4c/%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%B9%D9%84%D9%8A_%D8%A7%D9%84%D8%A8%D9%86%D8%A7.jpg/220px-%D9%85%D8%AD%D9%85%D9%88%D8%AF_%D8%B9%D9%84%D9%8A_%D8%A7%D9%84%D8%A8%D9%86%D8%A7.jpg",
            "محمد رفعت" to "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f6/Muhammad_Rifat.jpg/220px-Muhammad_Rifat.jpg",
            "ماهر المعيقلي" to "https://i.pinimg.com/736x/8e/44/c8/8e44c8be78948cb92d83e2cc9fbef6ea.jpg",
            "ياسر الدوسري" to "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg",
        )
    }

    val tracks = remember {
        listOf(
            "سورة الفاتحة" to "مشاري راشد العفاسي" to "0:45",
            "سورة البقرة" to "مشاري راشد العفاسي" to "120:00",
            "سورة آل عمران" to "مشاري راشد العفاسي" to "80:00",
            "سورة النساء" to "مشاري راشد العفاسي" to "90:00",
            "سورة المائدة" to "مشاري راشد العفاسي" to "75:00",
            "سورة الأنعام" to "مشاري راشد العفاسي" to "85:00",
            "سورة الأعراف" to "مشاري راشد العفاسي" to "95:00",
            "سورة الأنفال" to "مشاري راشد العفاسي" to "40:00",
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
                                val track = tracks[trackIndex]
                                val trackTitle = track.first.first
                                val trackArtist = track.first.second
                                val trackDuration = track.second
                                val trackUrl = "https://server8.mp3quran.net/afs/${(trackIndex + 1).toString().padStart(3, '0')}.mp3"

                                TrackItem(
                                    title = trackTitle,
                                    subtitle = trackArtist,
                                    duration = trackDuration,
                                    onClick = {
                                        audioPlayer.play(
                                            AudioSource.RemoteUrl(
                                                url = trackUrl,
                                                metadata = AudioMetadata(
                                                    title = trackTitle,
                                                    artist = trackArtist,
                                                    imageUrl = "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg"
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
                val track = tracks[index]
                val trackTitle = track.first.first
                val trackArtist = track.first.second
                val trackDuration = track.second
                val trackUrl = "https://server8.mp3quran.net/afs/${(index + 1).toString().padStart(3, '0')}.mp3"

                TrackItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = trackTitle,
                    subtitle = trackArtist,
                    duration = trackDuration,
                    onClick = {
                        audioPlayer.play(
                            AudioSource.RemoteUrl(
                                url = trackUrl,
                                metadata = AudioMetadata(
                                    title = trackTitle,
                                    artist = trackArtist,
                                    imageUrl = "https://i.pinimg.com/736x/26/c2/04/26c204ae372031e7109f93e210ae7bef.jpg"
                                )
                            )
                        )
                    }
                )
            }
        }
    }
}
