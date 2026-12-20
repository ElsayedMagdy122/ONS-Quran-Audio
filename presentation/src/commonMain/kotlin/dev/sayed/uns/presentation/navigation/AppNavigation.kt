package dev.sayed.uns.presentation.navigation

import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.sayed.uns.designsystem.components.CircularProgressIndicator
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import dev.sayed.uns.model.AppTheme
import dev.sayed.uns.player.AudioPlayer
import dev.sayed.uns.presentation.screens.forgot_password.ForgotPasswordScreen
import dev.sayed.uns.presentation.screens.login.LoginScreen
import dev.sayed.uns.presentation.screens.player.PlayerScreen
import dev.sayed.uns.presentation.screens.signup.SignUpScreen
import dev.sayed.uns.presentation.screens.notifications.NotificationsScreen
import dev.sayed.uns.presentation.utils.UpdateLocale
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val audioPlayer: AudioPlayer = koinInject()
    val settingsRepository: SettingsRepository = koinInject()
    val userRepository: UserRepository = koinInject()

    val themeStr by settingsRepository.themeFlow.collectAsState(initial = "dark")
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Theme.color.surfaces.surface)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Route.SplashRoute,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable<Route.SplashRoute> {
                        LaunchedEffect(Unit) {
                            try {
                                settingsRepository.recordAppLaunch(dev.sayed.uns.presentation.utils.getCurrentTimeMillis())
                            } catch (_: Throwable) {}

                            val currentUser = try {
                                userRepository.getCurrentUser()
                            } catch (_: Throwable) {
                                null
                            }

                            val isGuest = try {
                                settingsRepository.isGuestFlow.first()
                            } catch (_: Throwable) {
                                false
                            }

                            if (currentUser?.isBanned == true) {
                                try {
                                    userRepository.signOut()
                                } catch (_: Throwable) {}
                                navController.navigate(Route.LoginRoute) {
                                    popUpTo(Route.SplashRoute) { inclusive = true }
                                }
                            } else if (currentUser != null || isGuest) {
                                navController.navigate(Route.AppRoute) {
                                    popUpTo(Route.SplashRoute) { inclusive = true }
                                }
                            } else {
                                navController.navigate(Route.LoginRoute) {
                                    popUpTo(Route.SplashRoute) { inclusive = true }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Theme.color.surfaces.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    composable<Route.AppRoute> {
                        MainContainer(
                            rootNavController = navController,
                            audioPlayer = audioPlayer
                        )
                    }

                    composable<Route.LoginRoute>(
                        enterTransition = {
                            fadeIn(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        }
                    ) {
                        LoginScreen(navController)
                    }

                    composable<Route.SignUpRoute>(
                        enterTransition = {
                            fadeIn(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        }
                    ) {
                        SignUpScreen(navController)
                    }

                    composable<Route.ForgotPasswordRoute>(
                        enterTransition = {
                            fadeIn(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(450, easing = FastOutSlowInEasing))
                        }
                    ) { backStackEntry ->
                        val args = backStackEntry.toRoute<Route.ForgotPasswordRoute>()
                        ForgotPasswordScreen(
                            navController = navController,
                            initialEmail = args.initialEmail,
                            fromProfile = args.fromProfile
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

                    composable<Route.Notifications> {
                        NotificationsScreen(navController)
                    }

                    composable<Route.ReminderSettings> {
                        dev.sayed.uns.presentation.screens.reminders.ReminderSettingsScreen(navController)
                    }
                }
            }
        }
    }
}
