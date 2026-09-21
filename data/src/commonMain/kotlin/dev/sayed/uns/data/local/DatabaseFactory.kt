package dev.sayed.uns.data.local

import androidx.room.RoomDatabase

expect class DatabaseFactory {
    fun create(): RoomDatabase.Builder<UnsDatabase>
}
