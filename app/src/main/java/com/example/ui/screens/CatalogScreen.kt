package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.ComicCatalog
import com.example.data.model.AgeRating
import com.example.data.model.ComicFormat
import com.example.data.model.ComicGenre
import com.example.data.model.LicenseType
import com.example.data.model.SortOption
import com.example.ui.components.ComicCatalogGridCard
import com.example.ui.components.EmptyShelfState
import com.example.ui.theme.LocalInkPanelColors
import com.example.ui.viewmodel.CatalogFilterState
import com.example.ui.viewmodel.StoreUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(
    uiState: StoreUiState,
    onQueryChange: (String) -> Unit,
    onUpdateFilter: ((CatalogFilterState) -> CatalogFilterState) -> Unit,
    onResetFilters: () -> Unit,
    onComicClick: (String) -> Unit,
    onReadClick: (String, String?) -> Unit,
    onAddToBag: (String) -> Unit,
    onBagClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    var showFilterSheet by remember { mutableStateOf(false) }
    val results = uiState.filteredCatalog
    val filter = uiState.filter

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.TopCenter)
        ) {
            // Header + Search Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BROWSE CATALOG",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${results.size} free digital editions • ${filter.sortOption.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.outlineSubtle)
                    ) {
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier.testTag("catalog_filter_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (filter.activeFilterCount > 0) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = Color.White
                                        ) {
                                            Text(filter.activeFilterCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FilterList,
                                    contentDescription = "Filter and sort catalog"
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ext.outlineSubtle
                    )
                )

                // Quick Genre Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComicGenre.entries.forEach { genre ->
                        FilterChip(
                            selected = filter.genre == genre,
                            onClick = { onUpdateFilter { it.copy(genre = genre) } },
                            label = { Text(genre.label, style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                // Active Advanced Filter Pills
                if (filter.publisher != null || filter.licenseType != null || filter.format != null || filter.ageRating != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        filter.publisher?.let { pub ->
                            InputChip(
                                selected = true,
                                onClick = { onUpdateFilter { it.copy(publisher = null) } },
                                label = { Text(pub) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                        filter.licenseType?.let { lic ->
                            InputChip(
                                selected = true,
                                onClick = { onUpdateFilter { it.copy(licenseType = null) } },
                                label = { Text(lic.shortLabel) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                        filter.format?.let { fmt ->
                            InputChip(
                                selected = true,
                                onClick = { onUpdateFilter { it.copy(format = null) } },
                                label = { Text(fmt.label) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                        filter.ageRating?.let { age ->
                            InputChip(
                                selected = true,
                                onClick = { onUpdateFilter { it.copy(ageRating = null) } },
                                label = { Text(age.label) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                        TextButton(
                            onClick = onResetFilters,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Clear All")
                        }
                    }
                }
            }

            if (results.isEmpty()) {
                EmptyShelfState(
                    title = "No matching comics found",
                    subtitle = "Try clearing your search or loosening the genre, license, or publisher filters.",
                    icon = Icons.Filled.SearchOff,
                    ctaLabel = "Reset All Filters",
                    onCtaClick = onResetFilters
                )
            } else {
                val rows = results.chunked(columns)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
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
                                            when {
                                                owned -> onReadClick(comic.id, comic.issues.firstOrNull()?.issueId)
                                                inBag -> onBagClick()
                                                else -> onAddToBag(comic.id)
                                            }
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

    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FILTER & SORT",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    TextButton(
                        onClick = onResetFilters,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Reset")
                    }
                }

                Text("Sort By", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortOption.entries.forEach { opt ->
                        FilterChip(
                            selected = filter.sortOption == opt,
                            onClick = { onUpdateFilter { it.copy(sortOption = opt) } },
                            label = { Text(opt.label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text("License Type", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LicenseType.entries.forEach { lic ->
                        FilterChip(
                            selected = filter.licenseType == lic,
                            onClick = {
                                onUpdateFilter { it.copy(licenseType = if (it.licenseType == lic) null else lic) }
                            },
                            label = { Text(lic.label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text("Publisher Imprint", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComicCatalog.publishers.forEach { pub ->
                        FilterChip(
                            selected = filter.publisher == pub.name,
                            onClick = {
                                onUpdateFilter { it.copy(publisher = if (it.publisher == pub.name) null else pub.name) }
                            },
                            label = { Text(pub.name) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text("Format & Age Rating", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComicFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = filter.format == fmt,
                            onClick = {
                                onUpdateFilter { it.copy(format = if (it.format == fmt) null else fmt) }
                            },
                            label = { Text(fmt.label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                    AgeRating.entries.forEach { age ->
                        FilterChip(
                            selected = filter.ageRating == age,
                            onClick = {
                                onUpdateFilter { it.copy(ageRating = if (it.ageRating == age) null else age) }
                            },
                            label = { Text(age.label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Show ${results.size} Comics", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
