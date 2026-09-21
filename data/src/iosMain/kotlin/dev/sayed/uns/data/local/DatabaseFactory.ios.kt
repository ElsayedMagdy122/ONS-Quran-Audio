package dev.sayed.uns.data.local

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import platform.Foundation.NSHomeDirectory

actual class DatabaseFactory {
    actual fun create(): RoomDatabase.Builder<UnsDatabase> {
        val dbFilePath = NSHomeDirectory() + "/Documents/uns_database.db"
        return Room.databaseBuilder<UnsDatabase>(
            name = dbFilePath
        )
    }
}


