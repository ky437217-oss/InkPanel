package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "library_entries")
data class LibraryEntryEntity(
    @PrimaryKey val comicId: String,
    val isOwned: Boolean = false,
    val isWishlisted: Boolean = false,
    val claimedAt: Long? = null,
    val orderId: String? = null,
    val lastIssueId: String? = null,
    val lastPageIndex: Int = 0,
    val totalPages: Int = 6,
    val lastReadAt: Long? = null,
    val isCompleted: Boolean = false
)

@Entity(tableName = "bag_items")
data class BagItemEntity(
    @PrimaryKey val comicId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val comicId: String,
    val issueId: String,
    val pageIndex: Int,
    val label: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_receipts")
data class OrderReceiptEntity(
    @PrimaryKey val orderId: String,
    val createdAt: Long,
    val itemCount: Int,
    val totalMsrpSaved: Double,
    val itemsPayload: String,
    val barcodeValue: String,
    val supportNote: String = ""
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val comicId: String,
    val authorName: String,
    val rating: Int,
    val headline: String,
    val body: String,
    val createdAt: Long,
    val isUserSubmitted: Boolean = false
)

@Entity(tableName = "reader_preferences")
data class ReaderPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "LIGHT",
    val defaultVerticalScroll: Boolean = false,
    val showHalftoneTexture: Boolean = true,
    val readerBrightness: Float = 1.0f,
    val readerName: String = "Guest Collector",
    val dailyPageGoal: Int = 5
)

@Entity(tableName = "reading_sessions")
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val comicId: String,
    val issueId: String,
    val durationSeconds: Int,
    val wordsRead: Int,
    val pagesRead: Int,
    val usedReadAloud: Boolean = false,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocab_words")
data class VocabWordEntity(
    @PrimaryKey val word: String,
    val comicId: String,
    val pronunciation: String,
    val definition: String,
    val example: String,
    val isMastered: Boolean = false,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val comicId: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long = System.currentTimeMillis()
)
