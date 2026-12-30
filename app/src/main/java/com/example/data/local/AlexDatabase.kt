package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuoteEntity::class,
        ComplimentEntity::class,
        ConversationTipEntity::class,
        ChatHistoryEntity::class,
        FavouriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlexDatabase : RoomDatabase() {
    abstract fun alexDao(): AlexDao

    companion object {
        @Volatile
        private var INSTANCE: AlexDatabase? = null

        fun getInstance(context: Context): AlexDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlexDatabase::class.java,
                    "alex_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
