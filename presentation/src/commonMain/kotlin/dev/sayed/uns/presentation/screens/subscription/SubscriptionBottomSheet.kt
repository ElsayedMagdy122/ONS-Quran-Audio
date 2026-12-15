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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Icon
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.utils.openUrl
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.ic_check_circle
import uns.presentation.generated.resources.login
import uns.presentation.generated.resources.login_required_for_subscription_desc
import uns.presentation.generated.resources.login_required_title
import uns.presentation.generated.resources.restore_purchases
import uns.presentation.generated.resources.subscribe_now
import uns.presentation.generated.resources.subscription_benefit_downloads
import uns.presentation.generated.resources.subscription_benefit_insights
import uns.presentation.generated.resources.subscription_benefit_playlists
import uns.presentation.generated.resources.subscription_benefit_quality
import uns.presentation.generated.resources.subscription_benefit_sounds
import uns.presentation.generated.resources.subscription_monthly_plan
import uns.presentation.generated.resources.subscription_monthly_price
import uns.presentation.generated.resources.subscription_subtitle
import uns.presentation.generated.resources.subscription_success_message
import uns.presentation.generated.resources.subscription_title
import uns.presentation.generated.resources.toggle_test_subscription

@Composable
fun SubscriptionBottomSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    viewModel: SubscriptionViewModel,
    onNavigateToLogin: (() -> Unit)? = null,
    onNavigateToSignUp: (() -> Unit)? = null
) {
    val isSubscribed by viewModel.isSubscribed.collectAsState()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsState()
    val subscriptionProducts by viewModel.subscriptionProducts.collectAsState()
    val launchSubscription = rememberSubscriptionLauncher(viewModel)
    val uriHandler = LocalUriHandler.current

    var isLoginPromptOpen by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val successMsg = stringResource(Res.string.subscription_success_message)

    LaunchedEffect(isOpen) {
        if (isOpen) {
            viewModel.checkUserLoggedIn()
            viewModel.refresh()
        }
    }

    LaunchedEffect(viewModel.events) {
        viewModel.events.collectLatest { event ->
            message = when (event) {
                BillingEvent.Success -> Pair(successMsg, true)
                BillingEvent.Pending -> Pair("طلب الشراء قيد المعالجة...", false)
                BillingEvent.ProcessingError -> Pair("حدث خطأ أثناء معالجة عملية الشراء", false)
                BillingEvent.GeneralError -> Pair("يتعذر الاتصال بـ Google Play. يرجى المحاولة لاحقاً", false)
            }
        }
    }

    val priceText = subscriptionProducts.firstOrNull()?.price ?: "$2.99"

    BottomSheet(
        isVisible = isOpen,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Crown / Badge
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "👑",
                    style = Theme.textStyle.display.largeBold18
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title & Description
            Text(
                text = stringResource(Res.string.subscription_title),
                style = Theme.textStyle.display.largeBold18,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.subscription_subtitle),
                style = Theme.textStyle.body.smallRegular16,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Benefits List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.surfaces.surfaceVariant)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BenefitItem(text = stringResource(Res.string.subscription_benefit_downloads))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_playlists))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_insights))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_sounds))
                BenefitItem(text = stringResource(Res.string.subscription_benefit_quality))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Plan Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Theme.color.brand.primary.copy(alpha = 0.12f))
                    .border(
                        width = 2.dp,
                        color = Theme.color.brand.primary,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(Res.string.subscription_monthly_plan),
                            style = Theme.textStyle.title.largeBold16,
                            color = Theme.color.surfaces.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isSubscribed) "أنت مشترك في الباقة المميزة 🌟" else "وصول كامل لكافة المزايا المميزة",
                            style = Theme.textStyle.body.smallRegular10,
                            color = Theme.color.surfaces.onSurfaceVariant
                        )
                    }

                    Text(
                        text = stringResource(Res.string.subscription_monthly_price, priceText),
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.brand.primary
                    )
                }
            }

            message?.let { (msgText, isSuccess) ->
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSuccess) Theme.color.system.success.copy(alpha = 0.15f)
                            else Theme.color.system.error.copy(alpha = 0.15f)
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = msgText,
                        style = Theme.textStyle.body.smallRegular16,
                        color = if (isSuccess) Theme.color.system.success else Theme.color.system.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Action Button: Check if logged in first!
            Button(
                onClick = {
                    if (!isUserLoggedIn) {
                        isLoginPromptOpen = true
                    } else if (!isSubscribed) {
                        launchSubscription()
                    }
                },
                isEnabled = !isSubscribed,
                text = if (isSubscribed) "أنت مشترك في الباقة المميزة 👑" else stringResource(Res.string.subscribe_now)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Subscribed manage option or restore purchases option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSubscribed) {
                    Text(
                        text = "إدارة الاشتراك في Google Play",
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.brand.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                openUrl("https://play.google.com/store/account/subscriptions", uriHandler)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.restore_purchases),
                        style = Theme.textStyle.body.mediumMedium14,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (!isUserLoggedIn) {
                                    isLoginPromptOpen = true
                                } else {
                                    viewModel.restorePurchases()
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(
                            Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(2.dp)
                        )
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = stringResource(Res.string.toggle_test_subscription),
                    style = Theme.textStyle.body.mediumMedium14,
                    color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (!isUserLoggedIn) {
                                isLoginPromptOpen = true
                            } else {
                                viewModel.toggleTestSubscription()
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
    }

    // Login Required BottomSheet Prompt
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
                        .size(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Theme.color.brand.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🔑",
                        style = Theme.textStyle.display.largeBold18
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(Res.string.login_required_title),
                    style = Theme.textStyle.display.largeBold18,
                    color = Theme.color.surfaces.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(Res.string.login_required_for_subscription_desc),
                    style = Theme.textStyle.body.smallRegular16,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    text = stringResource(Res.string.login),
                    onClick = {
                        isLoginPromptOpen = false
                        onDismiss()
                        onNavigateToLogin?.invoke()
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "إلغاء",
                    style = Theme.textStyle.body.mediumMedium14,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { isLoginPromptOpen = false }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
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
            style = Theme.textStyle.body.mediumMedium14,
            color = Theme.color.surfaces.onSurface
        )
    }
}
