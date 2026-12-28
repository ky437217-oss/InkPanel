package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ComicCatalog
import com.example.ui.components.ComicCatalogGridCard
import com.example.ui.components.ComicCoverArt
import com.example.ui.components.ContinueReadingCard
import com.example.ui.components.EmptyShelfState
import com.example.ui.theme.LocalInkPanelColors
import com.example.ui.viewmodel.StoreUiState

@Composable
fun LibraryScreen(
    uiState: StoreUiState,
    onComicClick: (String) -> Unit,
    onOpenReader: (String, String?, Int) -> Unit,
    onAddToBag: (String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onBagClick: () -> Unit,
    onBrowseStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Owned", "Reading", "Marks", "Wishlist")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val columns = if (maxWidth >= 600.dp) 3 else 2

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MY LIBRARY",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${uiState.stats.ownedCount} claimed • ${uiState.stats.completedCount} completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onBagClick) {
                    BadgedBox(
                        badge = {
                            if (uiState.bagComicIds.isNotEmpty()) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ) {
                                    Text(uiState.bagComicIds.size.toString())
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = "Open Claim Bag")
                    }
                }
            }

            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("library_tab_${title.lowercase()}")
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    if (uiState.ownedComics.isEmpty()) {
                        EmptyShelfState(
                            title = "Your shelf is empty",
                            subtitle = "Claim free graphic novels from the Store to build your offline collection.",
                            icon = Icons.Filled.CollectionsBookmark,
                            ctaLabel = "Browse Store",
                            onCtaClick = onBrowseStore
                        )
                    } else {
                        val rows = uiState.ownedComics.chunked(columns)
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rows.forEach { rowComics ->
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowComics.forEach { comic ->
                                            val entry = uiState.libraryEntries[comic.id]
                                            ComicCatalogGridCard(
                                                comic = comic,
                                                isOwned = true,
                                                inBag = false,
                                                onClick = { onComicClick(comic.id) },
                                                onQuickAction = {
                                                    onOpenReader(
                                                        comic.id,
                                                        entry?.lastIssueId ?: comic.issues.firstOrNull()?.issueId,
                                                        entry?.lastPageIndex ?: 0
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(columns - rowComics.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (uiState.continueReadingComics.isEmpty()) {
                        EmptyShelfState(
                            title = "Nothing in progress",
                            subtitle = "Open any issue to start reading—your exact page saves automatically.",
                            icon = Icons.Filled.MenuBook,
                            ctaLabel = "Browse Store",
                            onCtaClick = onBrowseStore
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.continueReadingComics, key = { it.first.id }) { (comic, entry) ->
                                ContinueReadingCard(
                                    comic = comic,
                                    entry = entry,
                                    onResume = {
                                        onOpenReader(comic.id, entry.lastIssueId, entry.lastPageIndex)
                                    }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    if (uiState.bookmarks.isEmpty()) {
                        EmptyShelfState(
                            title = "No bookmarks saved",
                            subtitle = "Tap the bookmark icon inside the Comic Reader to save favorite panels and scenes.",
                            icon = Icons.Filled.Bookmark
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.bookmarks, key = { it.id }) { bm ->
                                val comic = ComicCatalog.getById(bm.comicId)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onOpenReader(bm.comicId, bm.issueId, bm.pageIndex)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.outlineSubtle)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (comic != null) {
                                            ComicCoverArt(
                                                comic = comic,
                                                showFreeStamp = false,
                                                showTitleOverlay = false,
                                                cornerRadius = 6.dp,
                                                elevation = 2.dp,
                                                modifier = Modifier.width(46.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = comic?.title ?: bm.comicId,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = bm.label,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                            Icon(
                                                Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete bookmark"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    if (uiState.wishlistComics.isEmpty()) {
                        EmptyShelfState(
                            title = "Wishlist is empty",
                            subtitle = "Tap the heart icon on any comic to keep track of editions you want to read later.",
                            icon = Icons.Filled.FavoriteBorder,
                            ctaLabel = "Discover Comics",
                            onCtaClick = onBrowseStore
                        )
                    } else {
                        val rows = uiState.wishlistComics.chunked(columns)
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rows.forEach { rowComics ->
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowComics.forEach { comic ->
                                            val owned = uiState.libraryEntries[comic.id]?.isOwned == true
                                            val inBag = uiState.bagComicIds.contains(comic.id)
                                            ComicCatalogGridCard(
                                                comic = comic,
                                                isOwned = owned,
                                                inBag = inBag,
                                                onClick = { onComicClick(comic.id) },
                                                onQuickAction = {
                                                    if (owned) onOpenReader(comic.id, comic.issues.firstOrNull()?.issueId, 0)
                                                    else onAddToBag(comic.id)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(columns - rowComics.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
