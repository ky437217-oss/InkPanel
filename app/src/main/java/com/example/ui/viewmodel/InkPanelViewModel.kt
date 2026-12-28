package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.ComicCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.InkPanelDatabase
import com.example.data.local.LibraryEntryEntity
import com.example.data.local.OrderReceiptEntity
import com.example.data.local.ReaderPreferencesEntity
import com.example.data.local.ReviewEntity
import com.example.data.model.AgeRating
import com.example.data.model.ComicBook
import com.example.data.model.ComicFormat
import com.example.data.model.ComicGenre
import com.example.data.model.LicenseType
import com.example.data.model.SortOption
import com.example.data.repository.StoreRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogFilterState(
    val query: String = "",
    val genre: ComicGenre = ComicGenre.ALL,
    val publisher: String? = null,
    val licenseType: LicenseType? = null,
    val format: ComicFormat? = null,
    val ageRating: AgeRating? = null,
    val sortOption: SortOption = SortOption.POPULAR
) {
    val activeFilterCount: Int
        get() = listOfNotNull(
            publisher,
            licenseType,
            format,
            ageRating
        ).size + if (genre != ComicGenre.ALL) 1 else 0
}

data class ReaderStats(
    val ownedCount: Int = 0,
    val completedCount: Int = 0,
    val pagesRead: Int = 0,
    val wishlistCount: Int = 0,
    val bookmarkCount: Int = 0,
    val userReviewCount: Int = 0,
    val totalMsrpSaved: Double = 0.0
)

data class StoreUiState(
    val allComics: List<ComicBook> = ComicCatalog.comics,
    val discoverGenre: ComicGenre = ComicGenre.ALL,
    val filter: CatalogFilterState = CatalogFilterState(),
    val libraryEntries: Map<String, LibraryEntryEntity> = emptyMap(),
    val bagComicIds: List<String> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val orderReceipts: List<OrderReceiptEntity> = emptyList(),
    val allReviews: List<ReviewEntity> = emptyList(),
    val preferences: ReaderPreferencesEntity = ReaderPreferencesEntity(),
    val latestReceipt: OrderReceiptEntity? = null
) {
    val themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(preferences.themeMode) }.getOrDefault(ThemeMode.LIGHT)

    val bagComics: List<ComicBook>
        get() = bagComicIds.mapNotNull { ComicCatalog.getById(it) }

    val bagOriginalTotal: Double
        get() = bagComics.sumOf { it.originalMsrp }

    val ownedComics: List<ComicBook>
        get() = allComics.filter { libraryEntries[it.id]?.isOwned == true }

    val continueReadingComics: List<Pair<ComicBook, LibraryEntryEntity>>
        get() = libraryEntries.values
            .filter { it.isOwned && it.lastReadAt != null }
            .sortedByDescending { it.lastReadAt ?: 0L }
            .mapNotNull { entry -> ComicCatalog.getById(entry.comicId)?.let { it to entry } }

    val wishlistComics: List<ComicBook>
        get() = allComics.filter { libraryEntries[it.id]?.isWishlisted == true }

    val stats: ReaderStats
        get() {
            val owned = libraryEntries.values.filter { it.isOwned }
            val savedFromOrders = orderReceipts.sumOf { it.totalMsrpSaved }
            val pagesRead = owned.sumOf { entry ->
                if (entry.lastReadAt != null) (entry.lastPageIndex + 1).coerceAtMost(entry.totalPages) else 0
            }
            return ReaderStats(
                ownedCount = owned.size,
                completedCount = owned.count { it.isCompleted },
                pagesRead = pagesRead,
                wishlistCount = libraryEntries.values.count { it.isWishlisted },
                bookmarkCount = bookmarks.size,
                userReviewCount = allReviews.count { it.isUserSubmitted },
                totalMsrpSaved = savedFromOrders
            )
        }

    val filteredCatalog: List<ComicBook>
        get() {
            val q = filter.query.trim().lowercase()
            return allComics.filter { comic ->
                val matchesQuery = q.isEmpty() ||
                    comic.title.lowercase().contains(q) ||
                    comic.subtitle.lowercase().contains(q) ||
                    comic.writer.lowercase().contains(q) ||
                    comic.artist.lowercase().contains(q) ||
                    comic.publisher.lowercase().contains(q) ||
                    comic.tags.any { it.lowercase().contains(q) }
                val matchesGenre = filter.genre == ComicGenre.ALL || comic.genre == filter.genre
                val matchesPublisher = filter.publisher == null || comic.publisher == filter.publisher
                val matchesLicense = filter.licenseType == null || comic.licenseType == filter.licenseType
                val matchesFormat = filter.format == null || comic.format == filter.format
                val matchesAge = filter.ageRating == null || comic.ageRating == filter.ageRating
                matchesQuery && matchesGenre && matchesPublisher && matchesLicense && matchesFormat && matchesAge
            }.let { list ->
                when (filter.sortOption) {
                    SortOption.POPULAR -> list.sortedByDescending { it.popularityScore }
                    SortOption.RATING -> list.sortedByDescending { it.rating }
                    SortOption.NEWEST -> list.sortedWith(
                        compareByDescending<ComicBook> { it.isNewRelease }
                            .thenByDescending { it.releaseDate }
                    )
                    SortOption.PAGES -> list.sortedByDescending { it.pageCount }
                    SortOption.TITLE_AZ -> list.sortedBy { it.title }
                }
            }
        }
}

class InkPanelViewModel(application: Application) : AndroidViewModel(application) {

    private val database = InkPanelDatabase.getInstance(application)
    private val repository = StoreRepository(database)

    private val discoverGenre = MutableStateFlow(ComicGenre.ALL)
    private val filterState = MutableStateFlow(CatalogFilterState())
    private val latestReceipt = MutableStateFlow<OrderReceiptEntity?>(null)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<StoreUiState> = combine(
        combine(discoverGenre, filterState, latestReceipt) { genre, filter, receipt ->
            Triple(genre, filter, receipt)
        },
        combine(
            repository.libraryEntries,
            repository.bagComicIds,
            repository.bookmarks
        ) { lib, bag, marks ->
            Triple(lib, bag, marks)
        },
        combine(
            repository.orderReceipts,
            repository.allReviews,
            repository.preferences
        ) { orders, reviews, prefs ->
            Triple(orders, reviews, prefs)
        }
    ) { (genre, filter, receipt), (lib, bag, marks), (orders, reviews, prefs) ->
        StoreUiState(
            allComics = repository.allComics,
            discoverGenre = genre,
            filter = filter,
            libraryEntries = lib,
            bagComicIds = bag,
            bookmarks = marks,
            orderReceipts = orders,
            allReviews = reviews,
            preferences = prefs,
            latestReceipt = receipt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StoreUiState()
    )

    fun setDiscoverGenre(genre: ComicGenre) {
        discoverGenre.value = genre
    }

    fun updateSearchQuery(query: String) {
        filterState.value = filterState.value.copy(query = query)
    }

    fun updateFilter(transform: (CatalogFilterState) -> CatalogFilterState) {
        filterState.value = transform(filterState.value)
    }

    fun resetFilters() {
        filterState.value = CatalogFilterState()
    }

    fun filterByPublisher(publisher: String) {
        filterState.value = CatalogFilterState(publisher = publisher)
    }

    fun filterByGenre(genre: ComicGenre) {
        filterState.value = CatalogFilterState(genre = genre)
    }

    fun addToBag(comicId: String) {
        viewModelScope.launch {
            val comic = ComicCatalog.getById(comicId) ?: return@launch
            if (uiState.value.libraryEntries[comicId]?.isOwned == true) {
                _toastMessage.tryEmit("Already in your Library")
                return@launch
            }
            repository.addToBag(comicId)
            _toastMessage.tryEmit("Added \"${comic.title}\" to Claim Bag")
        }
    }

    fun removeFromBag(comicId: String) {
        viewModelScope.launch {
            repository.removeFromBag(comicId)
        }
    }

    fun clearBag() {
        viewModelScope.launch {
            repository.clearBag()
            _toastMessage.tryEmit("Claim Bag cleared")
        }
    }

    fun toggleWishlist(comicId: String) {
        viewModelScope.launch {
            val wasWishlisted = uiState.value.libraryEntries[comicId]?.isWishlisted == true
            repository.toggleWishlist(comicId)
            _toastMessage.tryEmit(if (wasWishlisted) "Removed from Wishlist" else "Saved to Wishlist")
        }
    }

    fun checkoutBag(supportNote: String, onComplete: (OrderReceiptEntity) -> Unit) {
        val ids = uiState.value.bagComicIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            val receipt = repository.checkoutFreeOrder(ids, supportNote)
            if (receipt != null) {
                latestReceipt.value = receipt
                _toastMessage.tryEmit("Order ${receipt.orderId} claimed • \$0.00")
                onComplete(receipt)
            }
        }
    }

    fun instantClaimComic(comicId: String, onComplete: (OrderReceiptEntity?) -> Unit = {}) {
        viewModelScope.launch {
            val receipt = repository.instantClaimComic(comicId)
            if (receipt != null) {
                latestReceipt.value = receipt
                _toastMessage.tryEmit("Added to Library • Receipt ${receipt.orderId}")
            }
            onComplete(receipt)
        }
    }

    fun clearLatestReceipt() {
        latestReceipt.value = null
    }

    fun saveReadingProgress(comicId: String, issueId: String, pageIndex: Int, totalPages: Int) {
        viewModelScope.launch {
            repository.saveReadingProgress(comicId, issueId, pageIndex, totalPages)
        }
    }

    fun toggleBookmark(comicId: String, issueId: String, pageIndex: Int, label: String) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(comicId, issueId, pageIndex, label)
            _toastMessage.tryEmit(if (added) "Page ${pageIndex + 1} bookmarked" else "Bookmark removed")
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
            _toastMessage.tryEmit("Bookmark removed")
        }
    }

    fun submitReview(comicId: String, rating: Int, headline: String, body: String) {
        viewModelScope.launch {
            val author = uiState.value.preferences.readerName
            repository.submitReview(comicId, author, rating, headline, body)
            _toastMessage.tryEmit("Review posted. Thanks for reading!")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(themeMode = mode.name) }
        }
    }

    fun setDefaultVerticalScroll(vertical: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(defaultVerticalScroll = vertical) }
        }
    }

    fun setShowHalftoneTexture(show: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(showHalftoneTexture = show) }
        }
    }

    fun setReaderBrightness(brightness: Float) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(readerBrightness = brightness.coerceIn(0.35f, 1f)) }
        }
    }

    fun setReaderName(name: String) {
        val clean = name.trim().ifBlank { "Guest Collector" }
        viewModelScope.launch {
            repository.updatePreferences { it.copy(readerName = clean) }
            _toastMessage.tryEmit("Reader profile updated")
        }
    }
}
