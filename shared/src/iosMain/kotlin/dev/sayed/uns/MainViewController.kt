package dev.sayed.uns

import androidx.compose.ui.window.ComposeUIViewController
import dev.sayed.uns.di.initKoin
import platform.UIKit.UIViewController

fun createMainViewController(): UIViewController = ComposeUIViewController {
    App()
}

// Called from Swift
fun startKoin() {
    initKoin()
}
