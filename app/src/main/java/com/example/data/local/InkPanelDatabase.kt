package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LibraryEntryEntity::class,
        BagItemEntity::class,
        BookmarkEntity::class,
        OrderReceiptEntity::class,
        ReviewEntity::class,
        ReaderPreferencesEntity::class,
        ReadingSessionEntity::class,
        VocabWordEntity::class,
        QuizAttemptEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class InkPanelDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
    abstract fun bagDao(): BagDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun orderDao(): OrderDao
    abstract fun reviewDao(): ReviewDao
    abstract fun preferencesDao(): PreferencesDao
    abstract fun readingSkillDao(): ReadingSkillDao

    companion object {
        @Volatile
        private var INSTANCE: InkPanelDatabase? = null

        fun getInstance(context: Context): InkPanelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InkPanelDatabase::class.java,
                    "inkpanel_store.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
