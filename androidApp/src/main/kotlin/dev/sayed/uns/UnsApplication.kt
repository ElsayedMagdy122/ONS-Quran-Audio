package dev.sayed.uns

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import dev.sayed.uns.di.initKoin
import org.koin.android.ext.koin.androidContext

class UnsApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidContext(this@UnsApplication)
        }

        try {
            FirebaseMessaging.getInstance().subscribeToTopic("all")
        } catch (_: Throwable) {
        }
    }
}
