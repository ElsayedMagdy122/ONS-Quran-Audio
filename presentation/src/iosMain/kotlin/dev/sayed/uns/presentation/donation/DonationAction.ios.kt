package dev.sayed.uns.presentation.donation

import androidx.compose.runtime.Composable

@Composable
actual fun rememberDonationLauncher(viewModel: DonationViewModel): (String, Int) -> Unit {
    return { _, _ -> }
}
