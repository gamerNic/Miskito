package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        TranslationHistoryEntity::class,
        DictionaryEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MiskitoDatabase : RoomDatabase() {
    abstract fun miskitoDao(): MiskitoDao

    companion object {
        @Volatile
        private var INSTANCE: MiskitoDatabase? = null

        private val seedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): MiskitoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MiskitoDatabase::class.java,
                    "miskito_ai.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            seedScope.launch {
                                INSTANCE?.miskitoDao()?.let { dao ->
                                    if (dao.countDictionaryEntries() == 0) {
                                        dao.insertDictionaryEntries(MiskitoSeedData.initialEntries)
                                    }
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
