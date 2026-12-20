package dev.sayed.uns.presentation.screens.more

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.model.AppLanguage
import dev.sayed.uns.model.AppTheme
import dev.sayed.uns.presentation.navigation.Route
import dev.sayed.uns.presentation.screens.more.components.MoreHeaderSection
import dev.sayed.uns.presentation.screens.more.components.SettingsItem
import dev.sayed.uns.presentation.screens.more.model.MoreEffect
import dev.sayed.uns.presentation.screens.more.model.MoreUiState
import dev.sayed.uns.presentation.screens.subscription.SubscriptionBottomSheet
import dev.sayed.uns.presentation.screens.subscription.SubscriptionViewModel
import dev.sayed.uns.presentation.utils.CollectEffect
import dev.sayed.uns.presentation.utils.openUrl
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.all_features_unlocked
import uns.presentation.generated.resources.arabic
import uns.presentation.generated.resources.confirm_logout
import uns.presentation.generated.resources.dark_mode
import uns.presentation.generated.resources.edit_profile
import uns.presentation.generated.resources.english
import uns.presentation.generated.resources.ic_activity
import uns.presentation.generated.resources.ic_arrow
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_crown_24
import uns.presentation.generated.resources.ic_language_24
import uns.presentation.generated.resources.ic_logout_24
import uns.presentation.generated.resources.ic_notifications
import uns.presentation.generated.resources.ic_playstore
import uns.presentation.generated.resources.ic_theme_24
import uns.presentation.generated.resources.ic_user
import uns.presentation.generated.resources.img_more_background_dark
import uns.presentation.generated.resources.img_more_background_light
import uns.presentation.generated.resources.language
import uns.presentation.generated.resources.light_mode
import uns.presentation.generated.resources.login
import uns.presentation.generated.resources.logout
import uns.presentation.generated.resources.logout_description
import uns.presentation.generated.resources.more_apps
import uns.presentation.generated.resources.reminders_title
import uns.presentation.generated.resources.settings_section_account
import uns.presentation.generated.resources.settings_section_more
import uns.presentation.generated.resources.settings_section_preferences
import uns.presentation.generated.resources.subscription_active
import uns.presentation.generated.resources.subscription_free_user
import uns.presentation.generated.resources.system_mode
import uns.presentation.generated.resources.theme
import uns.presentation.generated.resources.uns_app_icon
import uns.presentation.generated.resources.upgrade_to_premium
import uns.presentation.generated.resources.user_insights_title

@Composable
fun MoreScreen(
    navController: NavController,
    rootNavController: NavController = navController,
    viewModel: MoreViewModel = koinViewModel(),
    subscriptionViewModel: SubscriptionViewModel = koinViewModel()
) {
    val state by viewModel.screenState.collectAsState()
    val isSubscribed by subscriptionViewModel.isSubscribed.collectAsState()
    val uriHandler = LocalUriHandler.current

    var isSubscriptionSheetOpen by remember { mutableStateOf(false) }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            MoreEffect.NavigateToLogin -> {
                rootNavController.navigate(Route.LoginRoute) {
                    popUpTo(Route.AppRoute) { inclusive = true }
                }
            }
            MoreEffect.NavigateToEditProfile -> {
                navController.navigate(Route.EditProfile)
            }
        }
    }

    MoreScreenContent(
        state = state,
        isSubscribed = isSubscribed,
        isSubscriptionSheetOpen = isSubscriptionSheetOpen,
        listener = viewModel,
        onMoreAppsClick = { openUrl("https://play.google.com/store/apps/developer?id=Elsayed+Magdy", uriHandler) },
        onNotificationsClick = { navController.navigate(Route.ReminderSettings) },
        onSubscriptionClick = { isSubscriptionSheetOpen = true },
        onInsightsClick = { navController.navigate(Route.Leaderboard) }
    )

    SubscriptionBottomSheet(
        isOpen = isSubscriptionSheetOpen,
        onDismiss = { isSubscriptionSheetOpen = false },
        viewModel = subscriptionViewModel,
        onNavigateToLogin = { rootNavController.navigate(Route.LoginRoute) },
        onNavigateToSignUp = { rootNavController.navigate(Route.SignUpRoute) }
    )
}

@Composable
fun MoreScreenContent(
    state: MoreUiState,
    isSubscribed: Boolean,
    listener: MoreInteractionListener,
    isSubscriptionSheetOpen: Boolean = false,
    onMoreAppsClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onSubscriptionClick: () -> Unit = {},
    onInsightsClick: () -> Unit = {}
) {
    val animatedBlur by animateDpAsState(
        if (
            state.isThemeBottomSheetOpen ||
            state.isLanguageBottomSheetOpen ||
            state.isLogoutButtonVisible ||
            isSubscriptionSheetOpen
        ) 4.dp else 0.dp
    )
    val layoutDirection = LocalLayoutDirection.current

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
                .padding(top = 84.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MoreHeaderSection(
                name = state.name,
                username = state.username,
                profileImageUrl = state.userProfileImage,
                isSubscribed = isSubscribed,
                showEditBadge = state.isUserLoggedIn,
                onEditClick = if (state.isUserLoggedIn) {
                    { listener.onEditProfileClick() }
                } else null
            )

            // Subscription Status Card (Design System aligned)
            SubscriptionStatusCard(
                isSubscribed = isSubscribed,
                isRtl = layoutDirection == LayoutDirection.Rtl,
                onClick = onSubscriptionClick,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            )

            // Account Group
            SectionHeaderLabel(text = stringResource(Res.string.settings_section_account))
            SettingsGroupCard(modifier = Modifier.padding(bottom = 16.dp)) {
                if (state.isUserLoggedIn) {
                    SettingsItem(
                        icon = painterResource(Res.drawable.ic_user),
                        title = stringResource(Res.string.edit_profile),
                        trailingIcon = painterResource(Res.drawable.ic_arrow),
                        onClick = { listener.onEditProfileClick() }
                    )
                    SettingsItemDivider()
                }
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_activity),
                    title = stringResource(Res.string.user_insights_title),
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    onClick = onInsightsClick
                )
            }

            // Preferences Group
            SectionHeaderLabel(text = stringResource(Res.string.settings_section_preferences))
            SettingsGroupCard(modifier = Modifier.padding(bottom = 16.dp)) {
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_theme_24),
                    title = stringResource(Res.string.theme),
                    trailingText = when (state.currentTheme) {
                        AppTheme.DARK -> stringResource(Res.string.dark_mode)
                        AppTheme.LIGHT -> stringResource(Res.string.light_mode)
                        AppTheme.SYSTEM -> stringResource(Res.string.system_mode)
                    },
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    onClick = { listener.onThemeClick() }
                )
                SettingsItemDivider()
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_language_24),
                    title = stringResource(Res.string.language),
                    trailingText = if (state.currentLanguage == AppLanguage.ARABIC) {
                        stringResource(Res.string.arabic)
                    } else {
                        stringResource(Res.string.english)
                    },
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    onClick = { listener.onLanguageClick() }
                )
                SettingsItemDivider()
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_notifications),
                    title = stringResource(Res.string.reminders_title),
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    onClick = onNotificationsClick
                )
            }

            // More Group
            SectionHeaderLabel(text = stringResource(Res.string.settings_section_more))
            SettingsGroupCard {
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_playstore),
                    title = stringResource(Res.string.more_apps),
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    onClick = onMoreAppsClick
                )
                SettingsItemDivider()
                SettingsItem(
                    icon = painterResource(Res.drawable.ic_logout_24),
                    title = if (state.isUserLoggedIn) {
                        stringResource(Res.string.logout)
                    } else {
                        stringResource(Res.string.login)
                    },
                    trailingIcon = painterResource(Res.drawable.ic_arrow),
                    onClick = {
                        if (state.isUserLoggedIn) {
                            listener.onLogoutClick()
                        } else {
                            listener.onLoginClick()
                        }
                    }
                )
            }
        }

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
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(Res.string.logout_description),
                        style = Theme.textStyle.label.smallRegular14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = TextAlign.Center,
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

@Composable
private fun SubscriptionStatusCard(
    isSubscribed: Boolean,
    isRtl: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = if (isSubscribed) {
        Brush.linearGradient(Theme.color.gradients.primary)
    } else {
        Brush.linearGradient(
            listOf(
                Theme.color.surfaces.onSurfaceAt3,
                Theme.color.surfaces.onSurfaceAt3
            )
        )
    }

    val cardBackground = if (isSubscribed) {
        Theme.color.surfaces.onSurfaceAt5
    } else {
        Theme.color.surfaces.surfaceContainer
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBackground)
            .border(
                width = if (isSubscribed) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSubscribed) Brush.linearGradient(Theme.color.gradients.primary)
                        else Brush.linearGradient(
                            listOf(
                                Theme.color.surfaces.onSurfaceAt5,
                                Theme.color.surfaces.onSurfaceAt5
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_crown_24),
                    contentDescription = null,
                    tint = if (isSubscribed) Theme.color.brand.onPrimary else Theme.color.brand.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (isSubscribed) {
                        stringResource(Res.string.subscription_active)
                    } else {
                        stringResource(Res.string.subscription_free_user)
                    },
                    style = Theme.textStyle.title.largeBold16,
                    color = Theme.color.surfaces.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isSubscribed) {
                        stringResource(Res.string.all_features_unlocked)
                    } else {
                        stringResource(Res.string.upgrade_to_premium)
                    },
                    style = Theme.textStyle.label.smallRegular12,
                    color = if (isSubscribed) {
                        Theme.color.brand.primary
                    } else {
                        Theme.color.surfaces.onSurfaceVariant
                    }
                )
            }
        }

        if (isSubscribed) {
            Icon(
                painter = painterResource(Res.drawable.ic_check_circle),
                contentDescription = null,
                tint = Theme.color.brand.primary,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Icon(
                painter = painterResource(Res.drawable.ic_arrow),
                contentDescription = null,
                tint = Theme.color.surfaces.onSurfaceVariant,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        if (isRtl) scaleX = -1f
                    }
            )
        }
    }
}

@Composable
private fun SectionHeaderLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = Theme.textStyle.label.mediumMedium12,
        color = Theme.color.surfaces.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingsGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Theme.color.surfaces.surfaceContainer)
            .border(
                width = 1.dp,
                color = Theme.color.surfaces.onSurfaceAt3,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(vertical = 4.dp),
        content = content
    )
}

@Composable
private fun SettingsItemDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(Theme.color.surfaces.onSurfaceAt3)
    )
}
