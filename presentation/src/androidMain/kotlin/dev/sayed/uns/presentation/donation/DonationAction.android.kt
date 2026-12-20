package dev.sayed.uns.presentation.donation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberDonationLauncher(viewModel: DonationViewModel): (String, Int) -> Unit {
    val context = LocalContext.current
    return { productId, quantity ->
        val activity = context as? Activity
        if (activity != null) {
            viewModel.donate(activity, productId, quantity)
        }
    }
}
