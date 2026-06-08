package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LegalConsultation::class, SavedTemplate::class], version = 1, exportSchema = false)
abstract class MizanDatabase : RoomDatabase() {
    abstract fun mizanDao(): MizanDao

    companion object {
        @Volatile
        private var INSTANCE: MizanDatabase? = null

        fun getDatabase(context: Context): MizanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MizanDatabase::class.java,
                    "mizan_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
