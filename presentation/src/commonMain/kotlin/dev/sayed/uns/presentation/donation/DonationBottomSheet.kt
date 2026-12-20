package dev.sayed.uns.presentation.donation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.DonationProduct
import dev.sayed.uns.billing.DonationPromptAction
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.*

@Composable
fun DonationBottomSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    viewModel: DonationViewModel
) {
    val products by viewModel.products.collectAsState()
    val isConnected by viewModel.isBillingConnected.collectAsState()
    val launchDonation = rememberDonationLauncher(viewModel)
    
    var selectedProduct by remember { mutableStateOf<DonationProduct?>(null) }
    var message by remember { mutableStateOf<Pair<String, BillingMessageType>?>(null) }

    val successMsg = stringResource(Res.string.donation_success)
    val processingErrorMsg = stringResource(Res.string.donation_processing_error)
    val pendingMsg = stringResource(Res.string.donation_pending)
    val generalErrorMsg = stringResource(Res.string.donation_error)

    LaunchedEffect(viewModel.events) {
        viewModel.events.collectLatest { event ->
            message = when (event) {
                is BillingEvent.Success -> successMsg to BillingMessageType.SUCCESS
                BillingEvent.ProcessingError -> processingErrorMsg to BillingMessageType.ERROR
                BillingEvent.Pending -> pendingMsg to BillingMessageType.WARNING
                BillingEvent.UserCancelled -> null
                BillingEvent.NotSupported -> generalErrorMsg to BillingMessageType.WARNING
                BillingEvent.GeneralError -> generalErrorMsg to BillingMessageType.ERROR
            }
        }
    }

    LaunchedEffect(products) {
        if (selectedProduct == null && products.isNotEmpty()) {
            selectedProduct = products.first()
        }
    }

    val isProductsEmpty = products.isEmpty()
    val isActionNeeded = !isConnected || isProductsEmpty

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
            // Header Title & Description
            Text(
                text = stringResource(Res.string.donation_title),
                style = Theme.textStyle.display.largeBold18,
                color = Theme.color.surfaces.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.donation_description),
                style = Theme.textStyle.body.smallRegular16,
                color = Theme.color.surfaces.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (!isConnected) {
                Text(
                    text = stringResource(Res.string.connecting_to_play_store),
                    style = Theme.textStyle.body.smallRegular10,
                    color = Theme.color.surfaces.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (isProductsEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(Res.string.no_donation_packages),
                        style = Theme.textStyle.body.smallRegular16,
                        color = Theme.color.surfaces.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = stringResource(Res.string.select_donation_package),
                        style = Theme.textStyle.title.largeBold16,
                        color = Theme.color.surfaces.onSurface,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    products.chunked(3).forEach { rowProducts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowProducts.forEach { product ->
                                val isSelected = selectedProduct?.id == product.id
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) Theme.color.brand.primary
                                            else Theme.color.surfaces.surfaceVariant
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) Theme.color.brand.onPrimary.copy(alpha = 0.6f) else Color.Transparent,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { selectedProduct = product }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = product.price,
                                            style = Theme.textStyle.title.largeBold16,
                                            color = if (isSelected) Theme.color.brand.onPrimary else Theme.color.surfaces.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = product.title,
                                            style = Theme.textStyle.body.smallRegular10,
                                            color = if (isSelected) Theme.color.brand.onPrimary.copy(alpha = 0.85f) else Theme.color.surfaces.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowProducts.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            message?.let { (msg, type) ->
                val bgColor = when (type) {
                    BillingMessageType.SUCCESS -> Theme.color.system.success.copy(alpha = 0.15f)
                    BillingMessageType.WARNING -> Theme.color.system.warning.copy(alpha = 0.15f)
                    BillingMessageType.ERROR -> Theme.color.system.errorContainer
                }
                val textColor = when (type) {
                    BillingMessageType.SUCCESS -> Theme.color.system.success
                    BillingMessageType.WARNING -> Theme.color.system.warning
                    BillingMessageType.ERROR -> Theme.color.system.onErrorContainer
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = msg,
                        style = Theme.textStyle.body.smallRegular16,
                        color = textColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Single unified bottom action button
            Button(
                onClick = {
                    if (isActionNeeded) {
                        viewModel.refresh()
                    } else {
                        selectedProduct?.let { product ->
                            launchDonation(product.id, 1)
                        }
                    }
                },
                isEnabled = if (isActionNeeded) true else (selectedProduct != null),
                text = if (isActionNeeded) stringResource(Res.string.update_retry) else stringResource(Res.string.donate_now)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Secondary user choices (Maybe Later & Not Now)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.donation_remind_later),
                    style = Theme.textStyle.body.mediumMedium14,
                    color = Theme.color.surfaces.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            viewModel.onUserChoice(DonationPromptAction.LATER)
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )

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
                    text = stringResource(Res.string.donation_not_now),
                    style = Theme.textStyle.body.mediumMedium14,
                    color = Theme.color.surfaces.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            viewModel.onUserChoice(DonationPromptAction.NOT_NOW)
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private enum class BillingMessageType {
    SUCCESS,
    WARNING,
    ERROR
}
