package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.catalog.ComicCatalog
import com.example.data.model.ComicBook
import com.example.data.model.ComicGenre
import com.example.data.model.PublisherInfo
import com.example.ui.components.ComicCatalogGridCard
import com.example.ui.components.ComicShelfCard
import com.example.ui.components.ContinueReadingCard
import com.example.ui.components.RatingBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrendingRankRow
import com.example.ui.components.drawHalftoneDots
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.ComicVermilion
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalInkPanelColors
import com.example.ui.viewmodel.StoreUiState
import java.util.Locale

@Composable
fun DiscoverScreen(
    uiState: StoreUiState,
    onComicClick: (String) -> Unit,
    onReadClick: (String, String?) -> Unit,
    onAddToBag: (String) -> Unit,
    onBagClick: () -> Unit,
    onSearchClick: () -> Unit,
    onGenreSelect: (ComicGenre) -> Unit,
    onBrowseGenre: (ComicGenre) -> Unit,
    onBrowsePublisher: (String) -> Unit,
    onSeeAllCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featured = uiState.allComics.firstOrNull { it.isFeatured } ?: uiState.allComics.first()
    val filteredByGenre = if (uiState.discoverGenre == ComicGenre.ALL) {
        uiState.allComics.filter { it.isNewRelease }
    } else {
        uiState.allComics.filter { it.genre == uiState.discoverGenre }
    }
    val staffPicks = uiState.allComics.filter { it.isStaffPick }
    val trending = uiState.allComics
        .filter { it.isTrending }
        .sortedBy { it.trendRank ?: 99 }
    val latestResume = uiState.continueReadingComics.firstOrNull()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val gridColumns = if (maxWidth >= 600.dp) 3 else 2

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Editorial Masthead Top Bar
            item {
                StoreMastheadBar(
                    bagCount = uiState.bagComicIds.size,
                    onSearchClick = onSearchClick,
                    onBagClick = onBagClick
                )
            }

            // Hero Graphic Novel Showcase
            item {
                val owned = uiState.libraryEntries[featured.id]?.isOwned == true
                val inBag = uiState.bagComicIds.contains(featured.id)
                FeaturedHeroBanner(
                    comic = featured,
                    isOwned = owned,
                    inBag = inBag,
                    onOpenDetail = { onComicClick(featured.id) },
                    onPrimaryClick = {
                        if (owned) onReadClick(featured.id, featured.issues.firstOrNull()?.issueId)
                        else onAddToBag(featured.id)
                    },
                    onSecondaryClick = {
                        onReadClick(featured.id, featured.issues.firstOrNull()?.issueId)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Store Value Strip
            item {
                StorePromiseStrip(modifier = Modifier.padding(horizontal = 16.dp))
            }

            // Continue Reading Card (when user has started a comic)
            if (latestResume != null) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(title = "Jump Back In")
                        ContinueReadingCard(
                            comic = latestResume.first,
                            entry = latestResume.second,
                            onResume = {
                                onReadClick(latestResume.first.id, latestResume.second.lastIssueId)
                            }
                        )
                    }
                }
            }

            // Genre Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComicGenre.entries.forEach { genre ->
                        val selected = uiState.discoverGenre == genre
                        FilterChip(
                            selected = selected,
                            onClick = { onGenreSelect(genre) },
                            label = {
                                Text(
                                    text = genre.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("discover_genre_${genre.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                }
            }

            // Staff Picks Horizontal Comic Rack
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Editor's Spotlight",
                        actionLabel = "See All",
                        onActionClick = onSeeAllCatalog,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(staffPicks, key = { it.id }) { comic ->
                            ComicShelfCard(
                                comic = comic,
                                isOwned = uiState.libraryEntries[comic.id]?.isOwned == true,
                                inBag = uiState.bagComicIds.contains(comic.id),
                                onClick = { onComicClick(comic.id) }
                            )
                        }
                    }
                }
            }

            // Top Trending Free Chart
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "Trending Free Now",
                        actionLabel = "Full Chart",
                        onActionClick = onSeeAllCatalog
                    )
                    trending.forEachIndexed { idx, comic ->
                        val owned = uiState.libraryEntries[comic.id]?.isOwned == true
                        val inBag = uiState.bagComicIds.contains(comic.id)
                        TrendingRankRow(
                            rank = idx + 1,
                            comic = comic,
                            isOwned = owned,
                            inBag = inBag,
                            onClick = { onComicClick(comic.id) },
                            onActionClick = {
                                when {
                                    owned -> onReadClick(comic.id, comic.issues.firstOrNull()?.issueId)
                                    inBag -> onBagClick()
                                    else -> onAddToBag(comic.id)
                                }
                            }
                        )
                    }
                }
            }

            // Imprints / Publishers Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Featured Imprints",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(ComicCatalog.publishers, key = { it.name }) { pub ->
                            PublisherCard(
                                info = pub,
                                onClick = { onBrowsePublisher(pub.name) }
                            )
                        }
                    }
                }
            }

            // New This Week / Selected Genre Grid
            item {
                val sectionTitle = if (uiState.discoverGenre == ComicGenre.ALL) {
                    "New Free Releases"
                } else {
                    "${uiState.discoverGenre.label} Rack"
                }
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = sectionTitle,
                        actionLabel = "Browse",
                        onActionClick = { onBrowseGenre(uiState.discoverGenre) }
                    )
                    val rows = filteredByGenre.chunked(gridColumns)
                    rows.forEach { rowComics ->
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
                                        when {
                                            owned -> onReadClick(comic.id, comic.issues.firstOrNull()?.issueId)
                                            inBag -> onBagClick()
                                            else -> onAddToBag(comic.id)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(gridColumns - rowComics.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreMastheadBar(
    bagCount: Int,
    onSearchClick: () -> Unit,
    onBagClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Crisp InkPanel geometric mark
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val bolt = Path().apply {
                        moveTo(size.width * 0.58f, size.height * 0.05f)
                        lineTo(size.width * 0.16f, size.height * 0.56f)
                        lineTo(size.width * 0.48f, size.height * 0.56f)
                        lineTo(size.width * 0.36f, size.height * 0.96f)
                        lineTo(size.width * 0.84f, size.height * 0.42f)
                        lineTo(size.width * 0.52f, size.height * 0.42f)
                        close()
                    }
                    drawPath(bolt, color = ComicVermilion)
                }
            }
            Column {
                Text(
                    text = "INKPANEL",
                    fontFamily = BebasNeueFamily,
                    fontSize = 26.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 1.4.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "FREE DIGITAL COMIC STORE",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag("discover_search_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search comic store",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(
                onClick = onBagClick,
                modifier = Modifier.testTag("discover_bag_button")
            ) {
                BadgedBox(
                    badge = {
                        if (bagCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = bagCount.toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = "Open Claim Bag",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    comic: ComicBook,
    isOwned: Boolean,
    inBag: Boolean,
    onOpenDetail: () -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    val previewPainter = if (LocalInspectionMode.current && comic.coverResId != null) {
        painterResource(comic.coverResId)
    } else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0E121B))
            .clickable(onClick = onOpenDetail)
            .testTag("hero_banner_card")
    ) {
        if (comic.coverResId != null) {
            AsyncImage(
                model = comic.coverResId,
                contentDescription = "${comic.title} featured banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Halftone print sheen
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawHalftoneDots(
                color = Color.White.copy(alpha = 0.04f),
                step = size.width / 24f,
                radius = 1.6f,
                maxY = size.height * 0.5f
            )
        }

        // Dramatic cinema scrim for razor-sharp typography
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.35f),
                        0.38f to Color.Black.copy(alpha = 0.10f),
                        0.62f to Color(0xFF0D0F16).copy(alpha = 0.80f),
                        1f to Color(0xFF0B0C12).copy(alpha = 0.96f)
                    )
                )
        )

        // Top editorial badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xE6141418),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "FEATURED DEBUT  •  ${comic.issueLabel.uppercase()}",
                    color = Color(0xFFFBF6EA),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
            Surface(
                color = ComicVermilion,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "100% FREE",
                    color = Color.White,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }

        // Bottom hero info & action buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = comic.genre.label.uppercase(),
                        color = Color(0xFF7CE8F0),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                RatingBadge(rating = comic.rating)
                Text(
                    text = "•  ${comic.pageCount} pages  •  ${comic.readCountLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5D2CA)
                )
            }

            Text(
                text = comic.title.uppercase(),
                fontFamily = BebasNeueFamily,
                fontSize = 38.sp,
                lineHeight = 36.sp,
                letterSpacing = 0.8.sp,
                color = Color(0xFFFFFDF8),
                maxLines = 2
            )

            Text(
                text = comic.synopsis,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE0DCD2),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "$%.2f", comic.originalMsrp),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp,
                    color = Color(0xFFA7A3AE),
                    textDecoration = TextDecoration.LineThrough
                )
                Text(
                    text = "$0.00  •  ${comic.licenseType.label}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5EE8A6)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("hero_primary_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOwned) ext.freeGreen else ComicVermilion,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (isOwned) Icons.Filled.MenuBook else Icons.Filled.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isOwned -> "Read Issue #1"
                            inBag -> "In Claim Bag"
                            else -> "Claim Free"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onSecondaryClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_preview_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Preview #1", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun StorePromiseStrip(modifier: Modifier = Modifier) {
    val ext = LocalInkPanelColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ext.outlineSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(ext.freeGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = ext.freeGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Always Free • Public Domain & Creator Editions",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Claim any digital issue for $0.00 with an instant receipt and read offline anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PublisherCard(
    info: PublisherInfo,
    onClick: () -> Unit
) {
    val ext = LocalInkPanelColors.current
    Surface(
        modifier = Modifier
            .width(172.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("publisher_card_${info.name}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.outlineSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(info.accentHex))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = info.name.split(" ").take(2).joinToString("") { it.first().toString() },
                    fontFamily = BebasNeueFamily,
                    fontSize = 19.sp,
                    color = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${info.tagline} • ${info.titleCount} free",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
