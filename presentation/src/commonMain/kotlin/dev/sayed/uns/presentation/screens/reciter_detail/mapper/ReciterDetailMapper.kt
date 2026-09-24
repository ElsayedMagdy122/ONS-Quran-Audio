package dev.sayed.uns.presentation.screens.reciter_detail.mapper

import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailAlbumUiState

fun RecitationAlbum.toReciterDetailAlbumUiState(): ReciterDetailAlbumUiState = ReciterDetailAlbumUiState(
    id = id,
    title = titleArabic,
    imageUrl = coverImageUrl,
    reciterName = reciter?.name ?: titleArabic,
    riwayaName = riwaya.name,
    recitationType = type.substringAfterLast("-").substringAfterLast("–").trim()
)
