package com.topfive.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Task::class],
    version = 1,
    exportSchema = false
)
abstract class TopFiveDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile private var INSTANCE: TopFiveDatabase? = null

        fun get(context: Context): TopFiveDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TopFiveDatabase::class.java,
                    "topfive.db"
                )
                    // NOTE: no fallbackToDestructiveMigration — the user's task history must
                    // survive future schema changes. Add explicit Migration objects instead.
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
