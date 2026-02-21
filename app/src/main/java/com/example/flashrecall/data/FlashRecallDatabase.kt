package com.example.flashrecall.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Photo::class, Tag::class, Comment::class], version = 4, exportSchema = false)
@TypeConverters(value = [Converters::class])
abstract class FlashRecallDatabase : RoomDatabase() {
    abstract fun photoDao(): PhotoDao
    abstract fun commentDao(): CommentDao

    companion object {
        @Volatile private var INSTANCE: FlashRecallDatabase? = null

        fun getDatabase(context: Context): FlashRecallDatabase {
            return INSTANCE
                    ?: synchronized(this) {
                        val instance =
                                Room.databaseBuilder(
                                                context.applicationContext,
                                                FlashRecallDatabase::class.java,
                                                "flash_recall_database"
                                        )
                                        .fallbackToDestructiveMigration()
                                        .build()
                        INSTANCE = instance
                        instance
                    }
        }
    }
}
