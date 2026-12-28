package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_entries")
    fun observeAllEntries(): Flow<List<LibraryEntryEntity>>

    @Query("SELECT * FROM library_entries WHERE comicId = :comicId LIMIT 1")
    suspend fun getEntry(comicId: String): LibraryEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: LibraryEntryEntity)

    @Query("SELECT COUNT(*) FROM library_entries WHERE isOwned = 1")
    suspend fun countOwned(): Int

    @Query("SELECT COUNT(*) FROM library_entries WHERE isCompleted = 1")
    suspend fun countCompleted(): Int
}

@Dao
interface BagDao {
    @Query("SELECT * FROM bag_items ORDER BY addedAt DESC")
    fun observeBagItems(): Flow<List<BagItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addItem(item: BagItemEntity)

    @Query("DELETE FROM bag_items WHERE comicId = :comicId")
    suspend fun removeItem(comicId: String)

    @Query("DELETE FROM bag_items")
    suspend fun clearBag()
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE comicId = :comicId AND issueId = :issueId AND pageIndex = :pageIndex LIMIT 1")
    suspend fun findBookmark(comicId: String, issueId: String, pageIndex: Int): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Long)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM order_receipts ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderReceiptEntity>>

    @Query("SELECT * FROM order_receipts WHERE orderId = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): OrderReceiptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderReceiptEntity)
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeAllReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE comicId = :comicId ORDER BY createdAt DESC")
    fun observeReviewsForComic(comicId: String): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)

    @Query("SELECT COUNT(*) FROM reviews")
    suspend fun countReviews(): Int
}

@Dao
interface PreferencesDao {
    @Query("SELECT * FROM reader_preferences WHERE id = 1")
    fun observePreferences(): Flow<ReaderPreferencesEntity?>

    @Query("SELECT * FROM reader_preferences WHERE id = 1")
    suspend fun getPreferences(): ReaderPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: ReaderPreferencesEntity)
}

@Dao
interface ReadingSkillDao {
    @Query("SELECT * FROM reading_sessions ORDER BY completedAt DESC")
    fun observeSessions(): Flow<List<ReadingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ReadingSessionEntity)

    @Query("SELECT COUNT(*) FROM reading_sessions")
    suspend fun countSessions(): Int

    @Query("SELECT * FROM vocab_words ORDER BY savedAt DESC")
    fun observeVocab(): Flow<List<VocabWordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabWords(words: List<VocabWordEntity>)

    @Query("UPDATE vocab_words SET isMastered = :mastered WHERE word = :word")
    suspend fun setWordMastered(word: String, mastered: Boolean)

    @Query("DELETE FROM vocab_words WHERE word = :word")
    suspend fun deleteVocabWord(word: String)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAt DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)
}
