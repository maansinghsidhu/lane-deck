package com.northfield.lanedeck.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SwimSetDeckEntity::class,
        CssTestEntity::class,
        SwolfLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class LaneDeckDatabase : RoomDatabase() {
    abstract fun dao(): LaneDeckDao

    companion object {
        @Volatile
        private var instance: LaneDeckDatabase? = null

        fun getInstance(context: Context): LaneDeckDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LaneDeckDatabase::class.java,
                    "lanedeck.db",
                ).build().also { instance = it }
            }
        }
    }
}
