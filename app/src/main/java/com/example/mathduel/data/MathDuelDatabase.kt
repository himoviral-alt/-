package com.example.mathduel.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MatchRecord::class], version = 1, exportSchema = false)
abstract class MathDuelDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile
        private var INSTANCE: MathDuelDatabase? = null

        fun getDatabase(context: Context): MathDuelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MathDuelDatabase::class.java,
                    "math_duel_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
