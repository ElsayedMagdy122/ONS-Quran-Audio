package dev.sayed.uns.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

actual class DatabaseFactory(private val context: Context) {
    actual fun create(): RoomDatabase.Builder<UnsDatabase> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath("uns_database.db")
        return Room.databaseBuilder<UnsDatabase>(
            context = appContext,
            name = dbFile.absolutePath
        ).fallbackToDestructiveMigration()
    }
}
