package dev.sayed.uns.presentation.navigation

import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.model.AppTheme
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.presentation.screens.lyrics.LyricsScreen
import dev.sayed.uns.presentation.screens.player.PlayerScreen
import dev.sayed.uns.presentation.utils.UpdateLocale
import dev.sayed.uns.repository.SettingsRepository
import org.koin.compose.koinInject


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val audioPlayer: AudioPlayer = koinInject()
    val settingsRepository: SettingsRepository = koinInject()

    val themeStr by settingsRepository.themeFlow.collectAsState(initial = "system")
    val langCode by settingsRepository.languageFlow.collectAsState(initial = "ar")
    val isSystemDarkTheme = isSystemInDarkTheme()

    val appTheme = AppTheme.fromValue(themeStr)
    val isAppDark = when (appTheme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> isSystemDarkTheme
    }

    val layoutDirection = when (langCode) {
        "ar" -> LayoutDirection.Rtl
        else -> LayoutDirection.Ltr
    }

    UpdateLocale(langCode)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection
    ) {
        UNSTheme(isDarkTheme = isAppDark) {
            NavHost(
                navController = navController,
                startDestination = Route.AppRoute
            ) {
                composable<Route.AppRoute> {
                    MainContainer(
                        rootNavController = navController,
                        audioPlayer = audioPlayer
                    )
                }

                composable<Route.Player>(
                    enterTransition = {
                        slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(400, easing = EaseOutCubic)
                        ) + fadeIn(animationSpec = tween(400))
                    },
                    exitTransition = {
                        slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(400, easing = EaseInCubic)
                        ) + fadeOut(animationSpec = tween(400))
                    },
                    popEnterTransition = {
                        slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(400, easing = EaseOutCubic)
                        ) + fadeIn(animationSpec = tween(400))
                    },
                    popExitTransition = {
                        slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(400, easing = EaseInCubic)
                        ) + fadeOut(animationSpec = tween(400))
                    }
                ) {
                    PlayerScreen(navController)
                }

                composable<Route.Lyrics>(
                    enterTransition = {
                        slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(400, easing = EaseOutCubic)
                        ) + fadeIn(animationSpec = tween(400))
                    },
                    exitTransition = {
                        slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(400, easing = EaseInCubic)
                        ) + fadeOut(animationSpec = tween(400))
                    },
                    popEnterTransition = {
                        slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(400, easing = EaseOutCubic)
                        ) + fadeIn(animationSpec = tween(400))
                    },
                    popExitTransition = {
                        slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(400, easing = EaseInCubic)
                        ) + fadeOut(animationSpec = tween(400))
                    }
                ) {
                    LyricsScreen(navController, audioPlayer)
                }

                composable<Route.ReciterDetail> {
                    dev.sayed.uns.presentation.screens.reciter_detail.ReciterDetailScreen(navController)
                }
            }
        }
    }
}
