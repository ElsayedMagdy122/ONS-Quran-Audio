package dev.sayed.uns.presentation.donation

import androidx.compose.runtime.Composable

@Composable
expect fun rememberDonationLauncher(viewModel: DonationViewModel): (String, Int) -> Unit
