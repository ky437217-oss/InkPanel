package com.example.data.repository

import com.example.data.catalog.ComicCatalog
import com.example.data.local.BagItemEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.InkPanelDatabase
import com.example.data.local.LibraryEntryEntity
import com.example.data.local.OrderReceiptEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ReaderPreferencesEntity
import com.example.data.local.ReadingSessionEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.VocabWordEntity
import com.example.data.model.ComicBook
import com.example.data.model.OrderReceiptItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.abs

class StoreRepository(private val db: InkPanelDatabase) {

    val allComics: List<ComicBook> = ComicCatalog.comics

    val libraryEntries: Flow<Map<String, LibraryEntryEntity>> =
        db.libraryDao().observeAllEntries().map { list -> list.associateBy { it.comicId } }

    val bagComicIds: Flow<List<String>> =
        db.bagDao().observeBagItems().map { list -> list.map { it.comicId } }

    val bookmarks: Flow<List<BookmarkEntity>> = db.bookmarkDao().observeAllBookmarks()

    val orderReceipts: Flow<List<OrderReceiptEntity>> = db.orderDao().observeOrders()

    val allReviews: Flow<List<ReviewEntity>> = db.reviewDao().observeAllReviews()

    val preferences: Flow<ReaderPreferencesEntity> =
        db.preferencesDao().observePreferences().map { it ?: ReaderPreferencesEntity() }

    val readingSessions: Flow<List<ReadingSessionEntity>> =
        db.readingSkillDao().observeSessions()

    val vocabWords: Flow<List<VocabWordEntity>> =
        db.readingSkillDao().observeVocab()

    val quizAttempts: Flow<List<QuizAttemptEntity>> =
        db.readingSkillDao().observeQuizAttempts()

    fun observeReviewsForComic(comicId: String): Flow<List<ReviewEntity>> =
        db.reviewDao().observeReviewsForComic(comicId)

    suspend fun ensureSeeded() {
        if (db.reviewDao().countReviews() == 0) {
            db.reviewDao().insertReviews(ComicCatalog.seedReviews())
        }
        if (db.preferencesDao().getPreferences() == null) {
            db.preferencesDao().upsertPreferences(ReaderPreferencesEntity())
        }
        // Seed one starter claimed comic in the user's Library so the shelf feels alive immediately.
        if (db.libraryDao().countOwned() == 0) {
            val now = System.currentTimeMillis()
            val starterOrderId = "IP-2026-1004"
            val starterComic = ComicCatalog.getById("solstice_keep")
            if (starterComic != null) {
                db.libraryDao().upsertEntry(
                    LibraryEntryEntity(
                        comicId = starterComic.id,
                        isOwned = true,
                        isWishlisted = false,
                        claimedAt = now - 86_400_000L,
                        orderId = starterOrderId,
                        lastIssueId = starterComic.issues.first().issueId,
                        lastPageIndex = 1,
                        totalPages = starterComic.issues.first().pages.size,
                        lastReadAt = now - 3_600_000L,
                        isCompleted = false
                    )
                )
                db.orderDao().insertOrder(
                    OrderReceiptEntity(
                        orderId = starterOrderId,
                        createdAt = now - 86_400_000L,
                        itemCount = 1,
                        totalMsrpSaved = starterComic.originalMsrp,
                        itemsPayload = serializeReceiptItems(
                            listOf(
                                OrderReceiptItem(
                                    comicId = starterComic.id,
                                    title = starterComic.title,
                                    issueLabel = starterComic.issueLabel,
                                    sku = starterComic.sku,
                                    publisher = starterComic.publisher,
                                    originalMsrp = starterComic.originalMsrp,
                                    licenseShort = starterComic.licenseType.shortLabel
                                )
                            )
                        ),
                        barcodeValue = "97819604203981004",
                        supportNote = "Starter Welcome Shelf"
                    )
                )
            }
        }
    }

    suspend fun addToBag(comicId: String) {
        val existing = db.libraryDao().getEntry(comicId)
        if (existing?.isOwned == true) return
        db.bagDao().addItem(BagItemEntity(comicId = comicId))
    }

    suspend fun removeFromBag(comicId: String) {
        db.bagDao().removeItem(comicId)
    }

    suspend fun clearBag() {
        db.bagDao().clearBag()
    }

    suspend fun toggleWishlist(comicId: String) {
        val existing = db.libraryDao().getEntry(comicId) ?: LibraryEntryEntity(comicId = comicId)
        db.libraryDao().upsertEntry(existing.copy(isWishlisted = !existing.isWishlisted))
    }

    /**
     * Atomically claims all comics in the bag for $0.00, generates a realistic digital receipt,
     * unlocks them in the user's Library, and empties the bag.
     */
    suspend fun checkoutFreeOrder(comicIds: List<String>, supportNote: String): OrderReceiptEntity? {
        val comicsToClaim = comicIds.mapNotNull { ComicCatalog.getById(it) }
        if (comicsToClaim.isEmpty()) return null

        val now = System.currentTimeMillis()
        val numericSuffix = 1000 + abs((now / 1000L).toInt() % 8999)
        val orderId = "IP-2026-$numericSuffix"
        val totalSaved = comicsToClaim.sumOf { it.originalMsrp }

        val items = comicsToClaim.map {
            OrderReceiptItem(
                comicId = it.id,
                title = it.title,
                issueLabel = it.issueLabel,
                sku = it.sku,
                publisher = it.publisher,
                originalMsrp = it.originalMsrp,
                licenseShort = it.licenseType.shortLabel
            )
        }

        val receipt = OrderReceiptEntity(
            orderId = orderId,
            createdAt = now,
            itemCount = items.size,
            totalMsrpSaved = totalSaved,
            itemsPayload = serializeReceiptItems(items),
            barcodeValue = "978196042$numericSuffix${items.size}0",
            supportNote = supportNote.trim()
        )
        db.orderDao().insertOrder(receipt)

        comicsToClaim.forEach { comic ->
            val prev = db.libraryDao().getEntry(comic.id)
            db.libraryDao().upsertEntry(
                (prev ?: LibraryEntryEntity(comicId = comic.id)).copy(
                    isOwned = true,
                    claimedAt = now,
                    orderId = orderId,
                    lastIssueId = prev?.lastIssueId ?: comic.issues.firstOrNull()?.issueId,
                    totalPages = prev?.totalPages ?: (comic.issues.firstOrNull()?.pages?.size ?: 4)
                )
            )
        }

        db.bagDao().clearBag()
        return receipt
    }

    suspend fun instantClaimComic(comicId: String): OrderReceiptEntity? {
        return checkoutFreeOrder(listOf(comicId), "Instant Single-Issue Claim")
    }

    suspend fun saveReadingProgress(
        comicId: String,
        issueId: String,
        pageIndex: Int,
        totalPages: Int
    ) {
        val prev = db.libraryDao().getEntry(comicId) ?: LibraryEntryEntity(comicId = comicId)
        val now = System.currentTimeMillis()
        val completed = pageIndex >= totalPages - 1
        db.libraryDao().upsertEntry(
            prev.copy(
                isOwned = true,
                claimedAt = prev.claimedAt ?: now,
                lastIssueId = issueId,
                lastPageIndex = pageIndex.coerceIn(0, (totalPages - 1).coerceAtLeast(0)),
                totalPages = totalPages.coerceAtLeast(1),
                lastReadAt = now,
                isCompleted = prev.isCompleted || completed
            )
        )
    }

    suspend fun toggleBookmark(
        comicId: String,
        issueId: String,
        pageIndex: Int,
        label: String
    ): Boolean {
        val existing = db.bookmarkDao().findBookmark(comicId, issueId, pageIndex)
        return if (existing != null) {
            db.bookmarkDao().deleteBookmark(existing.id)
            false
        } else {
            db.bookmarkDao().insertBookmark(
                BookmarkEntity(
                    comicId = comicId,
                    issueId = issueId,
                    pageIndex = pageIndex,
                    label = label
                )
            )
            true
        }
    }

    suspend fun deleteBookmark(id: Long) {
        db.bookmarkDao().deleteBookmark(id)
    }

    suspend fun submitReview(
        comicId: String,
        authorName: String,
        rating: Int,
        headline: String,
        body: String
    ) {
        db.reviewDao().insertReview(
            ReviewEntity(
                comicId = comicId,
                authorName = authorName.ifBlank { "InkPanel Reader" },
                rating = rating.coerceIn(1, 5),
                headline = headline.trim().ifBlank { "Great free edition" },
                body = body.trim(),
                createdAt = System.currentTimeMillis(),
                isUserSubmitted = true
            )
        )
    }

    suspend fun updatePreferences(transform: (ReaderPreferencesEntity) -> ReaderPreferencesEntity) {
        val current = db.preferencesDao().getPreferences() ?: ReaderPreferencesEntity()
        db.preferencesDao().upsertPreferences(transform(current))
    }

    suspend fun logReadingSession(
        comicId: String,
        issueId: String,
        durationSeconds: Int,
        wordsRead: Int,
        pagesRead: Int,
        usedReadAloud: Boolean
    ) {
        if (durationSeconds < 3 || pagesRead <= 0) return
        db.readingSkillDao().insertSession(
            ReadingSessionEntity(
                comicId = comicId,
                issueId = issueId,
                durationSeconds = durationSeconds,
                wordsRead = wordsRead.coerceAtLeast(10),
                pagesRead = pagesRead,
                usedReadAloud = usedReadAloud
            )
        )
    }

    suspend fun saveVocabWords(words: List<VocabWordEntity>) {
        db.readingSkillDao().insertVocabWords(words)
    }

    suspend fun setVocabMastered(word: String, mastered: Boolean) {
        db.readingSkillDao().setWordMastered(word, mastered)
    }

    suspend fun deleteVocabWord(word: String) {
        db.readingSkillDao().deleteVocabWord(word)
    }

    suspend fun recordQuizAttempt(comicId: String, score: Int, totalQuestions: Int) {
        db.readingSkillDao().insertQuizAttempt(
            QuizAttemptEntity(
                comicId = comicId,
                score = score,
                totalQuestions = totalQuestions
            )
        )
    }

    companion object {
        fun serializeReceiptItems(items: List<OrderReceiptItem>): String {
            return items.joinToString(";;") { item ->
                listOf(
                    item.comicId,
                    item.title.replace("|", " "),
                    item.issueLabel.replace("|", " "),
                    item.sku,
                    item.publisher.replace("|", " "),
                    String.format(java.util.Locale.US, "%.2f", item.originalMsrp),
                    item.licenseShort
                ).joinToString("|")
            }
        }

        fun deserializeReceiptItems(payload: String): List<OrderReceiptItem> {
            if (payload.isBlank()) return emptyList()
            return payload.split(";;").mapNotNull { row ->
                val parts = row.split("|")
                if (parts.size < 7) return@mapNotNull null
                OrderReceiptItem(
                    comicId = parts[0],
                    title = parts[1],
                    issueLabel = parts[2],
                    sku = parts[3],
                    publisher = parts[4],
                    originalMsrp = parts[5].toDoubleOrNull() ?: 0.0,
                    licenseShort = parts[6]
                )
            }
        }
    }
}
