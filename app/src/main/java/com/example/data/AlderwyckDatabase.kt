package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WizardProfileEntity::class,
        HouseStandingEntity::class,
        SpellProgressEntity::class,
        QuestProgressEntity::class,
        DuelHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlderwyckDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var instance: AlderwyckDatabase? = null

        fun getInstance(context: Context): AlderwyckDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlderwyckDatabase::class.java,
                    "alderwyck_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
