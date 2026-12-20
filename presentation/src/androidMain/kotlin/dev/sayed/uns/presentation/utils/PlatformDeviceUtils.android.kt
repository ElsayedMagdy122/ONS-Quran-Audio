package dev.sayed.uns.presentation.utils

import android.os.Build

actual fun getDeviceManufacturer(): String {
    return Build.MANUFACTURER ?: "default"
}
