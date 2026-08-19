package com.bhuvana.drivetrack.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bhuvana.drivetrack.model.TripEntity


@Database(
    entities = [TripEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DriveTrackDatabase : RoomDatabase() {

    abstract fun tripDao(): TripDao

    companion object {
        @Volatile
        private var INSTANCE: DriveTrackDatabase? = null

        // Singleton pattern — only one database instance ever exists
        fun getDatabase(context: Context): DriveTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DriveTrackDatabase::class.java,
                    "drivetrack_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}