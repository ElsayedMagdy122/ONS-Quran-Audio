package dev.sayed.uns.presentation.screens.subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.RestoreResult
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Image
import dev.sayed.uns.designsystem.components.OutlinedButton
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.utils.openUrl
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.create_account
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.ic_crown_24
import uns.presentation.generated.resources.login
import uns.presentation.generated.resources.login_required_for_subscription_desc
import uns.presentation.generated.resources.login_required_title
import uns.presentation.generated.resources.manage_subscription
import uns.presentation.generated.resources.monthly_plan_active_desc
import uns.presentation.generated.resources.monthly_plan_desc
import uns.presentation.generated.resources.privacy_policy
import uns.presentation.generated.resources.restore_failed
import uns.presentation.generated.resources.restore_no_purchases
import uns.presentation.generated.resources.restore_purchases
import uns.presentation.generated.resources.restoring_purchases
import uns.presentation.generated.resources.subscribe_now
import uns.presentation.generated.resources.subscription_auto_renew_disclosure
import uns.presentation.generated.resources.subscription_benefit_downloads
import uns.presentation.generated.resources.subscription_benefit_insights
import uns.presentation.generated.resources.subscription_benefit_playlists
import uns.presentation.generated.resources.subscription_benefit_quality
import uns.presentation.generated.resources.subscription_benefit_sounds
import uns.presentation.generated.resources.subscription_general_error
import uns.presentation.generated.resources.subscription_monthly_plan
import uns.presentation.generated.resources.subscription_monthly_price
import uns.presentation.generated.resources.subscription_not_supported_ios
import uns.presentation.generated.resources.subscription_pending
import uns.presentation.generated.resources.subscription_price_loading
import uns.presentation.generated.resources.subscription_processing_error
import uns.presentation.generated.resources.subscription_reason_album_download
import uns.presentation.generated.resources.subscription_reason_download_limit
import uns.presentation.generated.resources.subscription_reason_insights
import uns.presentation.generated.resources.subscription_reason_playlist_limit
import uns.presentation.generated.resources.subscription_reason_wallpapers
import uns.presentation.generated.resources.subscription_retry
import uns.presentation.generated.resources.subscription_store_disconnected
import uns.presentation.generated.resources.subscription_subtitle
import uns.presentation.generated.resources.subscription_success_message
import uns.presentation.generated.resources.subscription_title
import uns.presentation.generated.resources.terms_of_use
import uns.presentation.generated.resources.uns_app_icon
import uns.presentation.generated.resources.you_are_subscribed

private const val PLAY_SUBSCRIPTIONS_URL = "https://play.google.com/store/account/subscriptions"
private const val TERMS_OF_USE_URL = "https://elsayed-magdy.github.io/UNS-App/terms.html"
private const val PRIVACY_POLICY_URL = "https://elsayed-magdy.github.io/UNS-App/privacy.html"

private enum class SubscriptionMessageType {
    SUCCESS,
    INFO,
    ERROR
}

private data class SubscriptionBannerMessage(
    val text: String,
    val type: SubscriptionMessageType
)

@Composable
fun SubscriptionBottomSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    viewModel: SubscriptionViewModel,
    reason: SubscriptionPaywallReason = SubscriptionPaywallReason.GENERAL,
    onNavigateToLogin: (() -> Unit)? = null,
    onNavigateToSignUp: (() -> Unit)? = null
) {
    val isSubscribed by viewModel.isSubscribed.collectAsState()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsState()
    val subscriptionProducts by viewModel.subscriptionProducts.collectAsState()
    val isBillingConnected by viewModel.isBillingConnected.collectAsState()
    val isPurchasing by viewModel.isPurchasing.collectAsState()
    val isRestoring by viewModel.isRestoring.collectAsState()
    val isPlatformSupported = viewModel.isPlatformSupported
    val launchSubscription = rememberSubscriptionLauncher(viewModel)
    val uriHandler = LocalUriHandler.current

    var isLoginPromptOpen by remember { mutableStateOf(false) }
    var bannerMessage by remember { mutableStateOf<SubscriptionBannerMessage?>(null) }

    LaunchedEffect(isOpen) {
        if (isOpen) {
            bannerMessage = null
            viewModel.checkUserLoggedIn()
            viewModel.refresh()
        }
    }

    LaunchedEffect(viewModel.events) {
        viewModel.events.collectLatest { event ->
            bannerMessage = when (event) {
                is BillingEvent.Success -> SubscriptionBannerMessage(
                    getString(Res.string.subscription_success_message),
                    SubscriptionMessageType.SUCCESS
                )
                BillingEvent.Pending -> SubscriptionBannerMessage(
                    getString(Res.string.subscription_pending),
                    SubscriptionMessageType.INFO
                )
                BillingEvent.ProcessingError -> SubscriptionBannerMessage(
                    getString(Res.string.subscription_processing_error),
                    SubscriptionMessageType.ERROR
                )
                BillingEvent.NotSupported -> SubscriptionBannerMessage(
                    getString(Res.string.subscription_not_supported_ios),
                    SubscriptionMessageType.INFO
                )
                BillingEvent.GeneralError -> SubscriptionBannerMessage(
                    getString(Res.string.subscription_general_error),
                    SubscriptionMessageType.ERROR
                )
                BillingEvent.UserCancelled -> null
            }
        }
    }

    LaunchedEffect(viewModel.restoreResult) {
        viewModel.restoreResult.collectLatest { result ->
            bannerMessage = when (result) {
                RestoreResult.Restored -> SubscriptionBannerMessage(
                    getString(Res.string.subscription_success_message),
                    SubscriptionMessageType.SUCCESS
                )
                RestoreResult.NoActiveSubscription -> SubscriptionBannerMessage(
                    getString(Res.string.restore_no_purchases),
                    SubscriptionMessageType.INFO
                )
                RestoreResult.NotSupported -> SubscriptionBannerMessage(
                    getString(Res.string.subscription_not_supported_ios),
                    SubscriptionMessageType.INFO
                )
                RestoreResult.Error -> SubscriptionBannerMessage(
                    getString(Res.string.restore_failed),
                    SubscriptionMessageType.ERROR
                )
            }
        }
    }

    val rawPrice = subscriptionProducts.firstOrNull()?.price.orEmpty()
    val subtitleText = when (reason) {
        SubscriptionPaywallReason.DOWNLOAD_LIMIT -> stringResource(Res.string.subscription_reason_download_limit)
        SubscriptionPaywallReason.ALBUM_DOWNLOAD -> stringResource(Res.string.subscription_reason_album_download)
        SubscriptionPaywallReason.PLAYLIST_LIMIT -> stringResource(Res.string.subscription_reason_playlist_limit)
        SubscriptionPaywallReason.INSIGHTS -> stringResource(Res.string.subscription_reason_insights)
        SubscriptionPaywallReason.WALLPAPERS -> stringResource(Res.string.subscription_reason_wallpapers)
        SubscriptionPaywallReason.GENERAL -> stringResource(Res.string.subscription_subtitle)
    }

    val isStoreUnavailable = isPlatformSupported && !isSubscribed && (!isBillingConnected || rawPrice.isBlank())

    BottomSheet(
        isVisible = isOpen,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Crown Badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSubscribed) {
                            Brush.linearGradient(Theme.color.gradients.primary)
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    Theme.color.surfaces.onSurfaceAt5,
                                    Theme.color.surfaces.onSurfaceAt5
                                )
                            )
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(Theme.color.gradients.primary),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_crown_24),
                    contentDescription = null,
                    tint = if (isSubscribed) Theme.color.brand.onPrimary else Theme.color.brand.primary,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title & Contextual Subtitle
            Text(
                text = if (isSubscribed) {
                    stringResource(Res.string.you_are_subscribed)
                } else {
                    stringResource(Res.string.subscription_title)
                },
                style = Theme.textStyle.display.largeBold20,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitleText,
                style = Theme.textStyle.label.smallRegular14,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Benefits Card matching real implemented features
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .border(
                        width = 1.dp,
                        color = Theme.color.surfaces.onSurfaceAt3,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BenefitItem(text = stringResource(Res.string.subscription_benefit_downloads))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_playlists))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_insights))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_sounds))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_quality))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Plan Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Theme.color.surfaces.onSurfaceAt5)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(Theme.color.gradients.logo),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.subscription_monthly_plan),
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.surfaces.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isSubscribed) {
                            stringResource(Res.string.monthly_plan_active_desc)
                        } else if (!isPlatformSupported) {
                            stringResource(Res.string.subscription_not_supported_ios)
                        } else {
                            stringResource(Res.string.monthly_plan_desc)
                        },
                        style = Theme.textStyle.label.smallRegular12,
                        color = Theme.color.surfaces.onSurfaceVariant
                    )
                }

                if (isPlatformSupported) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (rawPrice.isNotBlank()) {
                            stringResource(Res.string.subscription_monthly_price, rawPrice)
                        } else {
                            stringResource(Res.string.subscription_price_loading)
                        },
                        style = if (rawPrice.isNotBlank()) {
                            Theme.textStyle.title.largeBold14
                        } else {
                            Theme.textStyle.label.smallRegular12
                        },
                        color = if (rawPrice.isNotBlank()) {
                            Theme.color.brand.primary
                        } else {
                            Theme.color.surfaces.onSurfaceVariant
                        }
                    )
                }
            }

            // Store disconnected / retry row (only on supported platforms when not subscribed)
            if (isStoreUnavailable && !isBillingConnected) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Theme.color.system.warning.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.subscription_store_disconnected),
                        style = Theme.textStyle.label.smallRegular12,
                        color = Theme.color.system.warning,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.subscription_retry),
                        style = Theme.textStyle.label.mediumMedium12,
                        color = Theme.color.brand.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.refresh() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Feedback Banner with semantic colors
            bannerMessage?.let { msg ->
                val bgColor = when (msg.type) {
                    SubscriptionMessageType.SUCCESS -> Theme.color.system.success.copy(alpha = 0.14f)
                    SubscriptionMessageType.INFO -> Theme.color.system.warning.copy(alpha = 0.14f)
                    SubscriptionMessageType.ERROR -> Theme.color.system.errorContainer
                }
                val textColor = when (msg.type) {
                    SubscriptionMessageType.SUCCESS -> Theme.color.system.success
                    SubscriptionMessageType.INFO -> Theme.color.system.warning
                    SubscriptionMessageType.ERROR -> Theme.color.system.onErrorContainer
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = msg.text,
                        style = Theme.textStyle.label.smallRegular12,
                        color = textColor,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Action Button
            Button(
                onClick = {
                    if (!isPlatformSupported) {
                        bannerMessage = null
                        viewModel.refresh()
                    } else if (!isUserLoggedIn) {
                        isLoginPromptOpen = true
                    } else if (isStoreUnavailable) {
                        viewModel.refresh()
                    } else if (!isSubscribed) {
                        launchSubscription()
                    }
                },
                isEnabled = isPlatformSupported && !isSubscribed && !isRestoring && (rawPrice.isNotBlank() || !isBillingConnected),
                isLoading = isPurchasing,
                text = when {
                    isSubscribed -> stringResource(Res.string.you_are_subscribed)
                    !isPlatformSupported -> stringResource(Res.string.subscription_not_supported_ios)
                    isStoreUnavailable && !isBillingConnected -> stringResource(Res.string.subscription_retry)
                    else -> stringResource(Res.string.subscribe_now)
                }
            )

            // Secondary Actions (only for supported platforms)
            if (isPlatformSupported) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSubscribed) {
                        Text(
                            text = stringResource(Res.string.manage_subscription),
                            style = Theme.textStyle.label.mediumMedium12,
                            color = Theme.color.brand.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    openUrl(PLAY_SUBSCRIPTIONS_URL, uriHandler)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    } else {
                        Text(
                            text = if (isRestoring) {
                                stringResource(Res.string.restoring_purchases)
                            } else {
                                stringResource(Res.string.restore_purchases)
                            },
                            style = Theme.textStyle.label.mediumMedium12,
                            color = if (isRestoring || isPurchasing) {
                                Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.5f)
                            } else {
                                Theme.color.surfaces.onSurfaceVariant
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isRestoring && !isPurchasing) {
                                    if (!isUserLoggedIn) {
                                        isLoginPromptOpen = true
                                    } else {
                                        viewModel.restorePurchases()
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Store compliance auto-renewal disclosure & legal links
                Text(
                    text = stringResource(Res.string.subscription_auto_renew_disclosure),
                    style = Theme.textStyle.body.smallRegular10,
                    color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.terms_of_use),
                        style = Theme.textStyle.body.smallRegular10,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { openUrl(TERMS_OF_USE_URL, uriHandler) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(Theme.color.surfaces.onSurfaceAt2)
                    )
                    Text(
                        text = stringResource(Res.string.privacy_policy),
                        style = Theme.textStyle.body.smallRegular10,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { openUrl(PRIVACY_POLICY_URL, uriHandler) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    // Login Required BottomSheet with Login & Sign Up actions
    if (isLoginPromptOpen) {
        BottomSheet(
            isVisible = isLoginPromptOpen,
            onDismiss = { isLoginPromptOpen = false }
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
                    text = stringResource(Res.string.login_required_title),
                    style = Theme.textStyle.headline.largeBold18,
                    color = Theme.color.surfaces.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = stringResource(Res.string.login_required_for_subscription_desc),
                    style = Theme.textStyle.label.smallRegular14,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Button(
                    text = stringResource(Res.string.login),
                    onClick = {
                        isLoginPromptOpen = false
                        onDismiss()
                        onNavigateToLogin?.invoke()
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (onNavigateToSignUp != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        text = stringResource(Res.string.create_account),
                        onClick = {
                            isLoginPromptOpen = false
                            onDismiss()
                            onNavigateToSignUp.invoke()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun BenefitItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_check_circle),
            contentDescription = null,
            tint = Theme.color.brand.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = Theme.textStyle.title.mediumMedium14,
            color = Theme.color.surfaces.onSurface
        )
    }
}
