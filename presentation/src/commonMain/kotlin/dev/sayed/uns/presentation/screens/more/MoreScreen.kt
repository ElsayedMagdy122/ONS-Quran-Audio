package dev.sayed.uns.presentation.screens.more

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.AppLanguage
import dev.sayed.uns.model.AppTheme
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.more.components.*
import androidx.compose.ui.platform.LocalUriHandler
import dev.sayed.uns.presentation.utils.openUrl
import dev.sayed.uns.presentation.screens.more.model.MoreEffect
import dev.sayed.uns.presentation.screens.more.model.MoreUiState
import dev.sayed.uns.presentation.utils.CollectEffect
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import dev.sayed.uns.presentation.donation.DonationBottomSheet
import dev.sayed.uns.presentation.donation.DonationViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.*

@Composable
fun MoreScreen(
    rootNavController: NavController,
    viewModel: MoreViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val uriHandler = LocalUriHandler.current

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            MoreEffect.NavigateToLogin -> {
                rootNavController.navigate(Route.LoginRoute) {
                    popUpTo(Route.AppRoute) { inclusive = true }
                }
            }
        }
    }

    MoreScreenContent(
        state = state,
        listener = viewModel,
        onMoreAppsClick = { openUrl("https://play.google.com/store/apps/developer?id=Elsayed+Magdy", uriHandler) },
        onDownloadsClick = { rootNavController.navigate(Route.Downloads) },
        onNotificationsClick = { rootNavController.navigate(Route.ReminderSettings) }
    )
}

@Composable
fun MoreScreenContent(
    state: MoreUiState,
    listener: MoreInteractionListener,
    onMoreAppsClick: () -> Unit = {},
    onDownloadsClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val animatedBlur by animateDpAsState(
        if (state.isThemeBottomSheetOpen || state.isLanguageBottomSheetOpen || state.isLogoutButtonVisible) 4.dp else 0.dp
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(
                if (Theme.isDark) Res.drawable.img_more_background_dark
                else Res.drawable.img_more_background_light
            ),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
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
                icon = painterResource(Res.drawable.ic_downloaded_tracks),
                title = stringResource(Res.string.downloads),
                trailingIcon = painterResource(Res.drawable.ic_arrow),
                modifier = Modifier.padding(bottom = 12.dp),
                onClick = onDownloadsClick
            )
            SettingsItem(
                icon = painterResource(Res.drawable.ic_notifications),
                title = stringResource(Res.string.notifications),
                trailingIcon = painterResource(Res.drawable.ic_arrow),
                modifier = Modifier.padding(bottom = 12.dp),
                onClick = onNotificationsClick
            )
            SettingsItem(
                icon = painterResource(Res.drawable.ic_playstore),
                title = stringResource(Res.string.more_apps),
                trailingIcon = painterResource(Res.drawable.ic_arrow),
                modifier = Modifier.padding(bottom = 12.dp),
                onClick = onMoreAppsClick
            )
            SettingsItem(
                icon = painterResource(Res.drawable.ic_donation),
                title = "دعم التطبيق وتطويره",
                trailingIcon = painterResource(Res.drawable.ic_arrow),
                modifier = Modifier.padding(bottom = 12.dp),
                onClick = { listener.onSupportAppClick() }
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

        DonationBottomSheet(
            isOpen = state.isDonationBottomSheetOpen,
            onDismiss = { listener.onDonationBottomSheetDismiss() },
            viewModel = koinViewModel()
        )

        if (state.isLogoutButtonVisible) {
            BottomSheet(
                isVisible = state.isLogoutButtonVisible,
                onDismiss = { listener.onLogoutDismiss() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Theme.color.surfaces.surfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.uns_app_icon),
                            contentDescription = null,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(Res.string.confirm_logout),
                        style = Theme.textStyle.headline.largeBold18,
                        color = Theme.color.surfaces.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(Res.string.logout_description),
                        style = Theme.textStyle.label.smallRegular14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                    Button(
                        text = stringResource(Res.string.logout),
                        onClick = { listener.onLogoutConfirm() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )
                }
            }
        }
    }
}
