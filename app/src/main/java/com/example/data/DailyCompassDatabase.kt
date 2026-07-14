package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Habit::class, DailyRecord::class], version = 1, exportSchema = false)
abstract class DailyCompassDatabase : RoomDatabase() {
    abstract fun dao(): DailyCompassDao

    companion object {
        @Volatile
        private var INSTANCE: DailyCompassDatabase? = null

        fun getDatabase(context: Context): DailyCompassDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DailyCompassDatabase::class.java,
                    "daily_compass_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
