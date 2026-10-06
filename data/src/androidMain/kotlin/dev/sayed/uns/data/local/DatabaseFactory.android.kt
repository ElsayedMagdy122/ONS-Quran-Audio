package dev.sayed.uns.data.datasources.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

actual class DatabaseFactory : KoinComponent {
    private val context: Context by inject()

    actual fun create(): RoomDatabase.Builder<UnsDatabase> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath("uns_database.db")
        return Room.databaseBuilder<UnsDatabase>(
            context = appContext,
            name = dbFile.absolutePath
        ).fallbackToDestructiveMigration()
    }
}
