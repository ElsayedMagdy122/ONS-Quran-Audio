package dev.sayed.uns.presentation.screens.subscription

import androidx.compose.runtime.Composable

@Composable
expect fun rememberSubscriptionLauncher(viewModel: SubscriptionViewModel): () -> Unit
