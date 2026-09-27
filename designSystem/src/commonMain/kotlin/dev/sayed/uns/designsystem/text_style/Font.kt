package dev.sayed.uns.designsystem.text_style

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.hafs
import uns.designsystem.generated.resources.inter_bold
import uns.designsystem.generated.resources.inter_medium
import uns.designsystem.generated.resources.inter_regular

val Inter: FontFamily
    @Composable
    get() = FontFamily(
        Font(Res.font.inter_bold, FontWeight.Bold),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_regular, FontWeight.Normal)
    )

val Hafs: FontFamily
    @Composable
    get() = FontFamily(
        Font(Res.font.hafs, FontWeight.Normal)
    )
