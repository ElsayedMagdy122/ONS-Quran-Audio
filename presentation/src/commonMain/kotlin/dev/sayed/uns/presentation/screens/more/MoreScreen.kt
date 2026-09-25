package dev.sayed.uns.presentation.screens.more

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.AppLanguage
import dev.sayed.uns.model.AppTheme
import dev.sayed.uns.presentation.screens.more.components.*
import dev.sayed.uns.presentation.screens.more.model.MoreUiState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun MoreScreen(
    navController: NavController,
    onBottomSheetOpenChange: ((Boolean) -> Unit)? = null,
    viewModel: MoreViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()

    val isBottomSheetOpen = state.isThemeBottomSheetOpen || state.isLanguageBottomSheetOpen
    LaunchedEffect(isBottomSheetOpen) {
        onBottomSheetOpenChange?.invoke(isBottomSheetOpen)
    }

    MoreScreenContent(
        state = state,
        listener = viewModel
    )
}

@Composable
fun MoreScreenContent(
    state: MoreUiState,
    listener: MoreInteractionListener
) {
    val animatedBlur by animateDpAsState(
        if (state.isThemeBottomSheetOpen || state.isLanguageBottomSheetOpen || state.isLogoutButtonVisible) 4.dp else 0.dp
    )

    if (!state.isUserLoggedIn) {
        Box(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "You are logged out",
                    style = Theme.textStyle.headline.largeBold18,
                    color = Theme.color.surfaces.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    text = "Login",
                    onClick = { listener.onLoginClick() }
                )
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(
                    if (Theme.isDark) Res.drawable.img_more_background_dark
                    else Res.drawable.img_more_background_light
                ),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .blur(animatedBlur)
            )
            Column(
                modifier = Modifier
                    .blur(animatedBlur)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .padding(top = 104.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MoreHeaderSection(
                    name = state.name,
                    username = state.username,
                    isDark = Theme.isDark
                )
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_theme_24),
                    title = stringResource(Res.string.theme),
                    trailingText = when(state.currentTheme) {
                        AppTheme.DARK -> stringResource(Res.string.dark_mode)
                        AppTheme.LIGHT -> stringResource(Res.string.light_mode)
                        AppTheme.SYSTEM -> stringResource(Res.string.system_mode)
                    },
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    modifier = Modifier.padding(bottom = 12.dp),
                    onClick = { listener.onThemeClick() }
                )
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_language_24),
                    title = stringResource(Res.string.language),
                    trailingText = if (state.currentLanguage == AppLanguage.ARABIC) stringResource(Res.string.arabic) else stringResource(Res.string.english),
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    modifier = Modifier.padding(bottom = 12.dp),
                    onClick = { listener.onLanguageClick() }
                )
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_app_version_24),
                    title = stringResource(Res.string.app_version),
                    trailingText = "v" + state.appVersion,
                    modifier = Modifier.padding(bottom = 12.dp),
                    onClick = {}
                )
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_logout_24),
                    title = stringResource(Res.string.logout),
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    modifier = Modifier.padding(bottom = 12.dp),
                    onClick = { listener.onLogoutClick() }
                )
            }
        }
        ThemeSelectionBottomSheet(
            theme = state.currentTheme,
            isThemeBottomSheetOpen = state.isThemeBottomSheetOpen,
            onConfirmClicked = { listener.onThemeBottomSheetConfirm(it) },
            onDismiss = { listener.onThemeBottomSheetDismiss() }
        )
        LanguageSelectionBottomSheet(
            currentLanguage = state.currentLanguage,
            isBottomSheetOpen = state.isLanguageBottomSheetOpen,
            onConfirmClicked = { listener.onLanguageBottomSheetConfirm(it) },
            onDismiss = { listener.onLanguageBottomSheetDismiss() }
        )
    }
}
