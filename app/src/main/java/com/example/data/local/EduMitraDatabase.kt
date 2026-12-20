package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [OfflineLessonEntity::class, CachedProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class EduMitraDatabase : RoomDatabase() {
    abstract fun eduMitraDao(): EduMitraDao

    companion object {
        @Volatile
        private var instance: EduMitraDatabase? = null

        fun getInstance(context: Context): EduMitraDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EduMitraDatabase::class.java,
                    "edumitra_offline.db"
                ).build().also { instance = it }
            }
        }
    }
}
