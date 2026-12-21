package com.example.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        ContactEntity::class,
        PocketEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PokoDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun contactDao(): ContactDao
    abstract fun pocketDao(): PocketDao

    companion object {
        @Volatile
        private var INSTANCE: PokoDatabase? = null

        fun getInstance(context: Context): PokoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PokoDatabase::class.java,
                    "poko_demo.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
