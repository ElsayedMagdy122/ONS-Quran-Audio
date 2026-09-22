package dev.sayed.uns.presentation.screens.reciter_detail.mapper

import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.presentation.screens.reciter_detail.model.ReciterDetailAlbumUiState

fun RecitationAlbum.toReciterDetailAlbumUiState(): ReciterDetailAlbumUiState = ReciterDetailAlbumUiState(
    id = id,
    title = titleArabic,
    imageUrl = coverImageUrl,
    reciterName = reciter?.nameArabic ?: titleArabic,
    riwayaName = riwaya.nameArabic,
    recitationType = type.substringAfterLast("-").substringAfterLast("–").trim()
)
