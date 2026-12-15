package dev.sayed.uns.presentation.screens.subscription

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberSubscriptionLauncher(viewModel: SubscriptionViewModel): () -> Unit {
    val context = LocalContext.current
    return {
        val activity = context as? Activity
        if (activity != null) {
            viewModel.subscribe(activity)
        }
    }
}
