package com.example.ui

import android.net.Uri
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.catalog.ComicCatalog
import com.example.ui.screens.BagScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ComicDetailScreen
import com.example.ui.screens.ComicReaderScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReadingSkillScreen
import com.example.ui.theme.InkPanelTheme
import com.example.ui.viewmodel.InkPanelViewModel
import com.example.ui.viewmodel.ReadingSkillViewModel

object InkPanelRoutes {
    const val DISCOVER = "discover"
    const val CATALOG = "catalog"
    const val LIBRARY = "library"
    const val SKILLS = "skills"
    const val PROFILE = "profile"
    const val BAG = "bag"
    const val DETAIL = "detail/{comicId}"
    const val READER = "reader/{comicId}?issueId={issueId}&pageIndex={pageIndex}"

    fun detail(comicId: String) = "detail/${Uri.encode(comicId)}"

    fun reader(comicId: String, issueId: String? = null, pageIndex: Int = 0): String {
        val base = "reader/${Uri.encode(comicId)}?pageIndex=$pageIndex"
        return if (!issueId.isNullOrBlank()) "$base&issueId=${Uri.encode(issueId)}" else base
    }
}

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topTabs = listOf(
    TopTab(InkPanelRoutes.DISCOVER, "Store", Icons.Filled.Explore, Icons.Outlined.Explore),
    TopTab(InkPanelRoutes.CATALOG, "Browse", Icons.Filled.GridView, Icons.Outlined.GridView),
    TopTab(InkPanelRoutes.LIBRARY, "Library", Icons.Filled.CollectionsBookmark, Icons.Outlined.CollectionsBookmark),
    TopTab(InkPanelRoutes.SKILLS, "Skills", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    TopTab(InkPanelRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun InkPanelApp(
    viewModel: InkPanelViewModel = viewModel(),
    skillViewModel: ReadingSkillViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val skillState by skillViewModel.skillState.collectAsStateWithLifecycle()
    val quizState by skillViewModel.quizState.collectAsStateWithLifecycle()
    val coachTipState by skillViewModel.coachTipState.collectAsStateWithLifecycle()
    val vocabGenState by skillViewModel.vocabGenState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showChrome = currentRoute in topTabs.map { it.route }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    InkPanelTheme(themeMode = uiState.themeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = if (showChrome) WindowInsets.safeDrawing else WindowInsets(0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 2.dp
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(InkPanelRoutes.DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        val badgeCount = if (tab.route == InkPanelRoutes.LIBRARY) uiState.stats.ownedCount else 0
                                        BadgedBox(
                                            badge = {
                                                if (badgeCount > 0 && tab.route == InkPanelRoutes.LIBRARY && !selected) {
                                                    Badge(
                                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                    ) {
                                                        Text(badgeCount.toString())
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showChrome && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(InkPanelRoutes.DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = InkPanelRoutes.DISCOVER,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(InkPanelRoutes.DISCOVER) {
                            DiscoverScreen(
                                uiState = uiState,
                                onComicClick = { id -> navController.navigate(InkPanelRoutes.detail(id)) },
                                onReadClick = { comicId, issueId ->
                                    val savedPage = uiState.libraryEntries[comicId]?.lastPageIndex ?: 0
                                    navController.navigate(InkPanelRoutes.reader(comicId, issueId, savedPage))
                                },
                                onAddToBag = { id -> viewModel.addToBag(id) },
                                onBagClick = { navController.navigate(InkPanelRoutes.BAG) },
                                onSearchClick = {
                                    navController.navigate(InkPanelRoutes.CATALOG) {
                                        popUpTo(InkPanelRoutes.DISCOVER) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onGenreSelect = { genre -> viewModel.setDiscoverGenre(genre) },
                                onBrowseGenre = { genre ->
                                    viewModel.filterByGenre(genre)
                                    navController.navigate(InkPanelRoutes.CATALOG)
                                },
                                onBrowsePublisher = { pub ->
                                    viewModel.filterByPublisher(pub)
                                    navController.navigate(InkPanelRoutes.CATALOG)
                                },
                                onSeeAllCatalog = {
                                    viewModel.resetFilters()
                                    navController.navigate(InkPanelRoutes.CATALOG)
                                }
                            )
                        }

                        composable(InkPanelRoutes.CATALOG) {
                            CatalogScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateSearchQuery,
                                onUpdateFilter = viewModel::updateFilter,
                                onResetFilters = viewModel::resetFilters,
                                onComicClick = { id -> navController.navigate(InkPanelRoutes.detail(id)) },
                                onReadClick = { comicId, issueId ->
                                    val savedPage = uiState.libraryEntries[comicId]?.lastPageIndex ?: 0
                                    navController.navigate(InkPanelRoutes.reader(comicId, issueId, savedPage))
                                },
                                onAddToBag = viewModel::addToBag,
                                onBagClick = { navController.navigate(InkPanelRoutes.BAG) }
                            )
                        }

                        composable(InkPanelRoutes.LIBRARY) {
                            LibraryScreen(
                                uiState = uiState,
                                onComicClick = { id -> navController.navigate(InkPanelRoutes.detail(id)) },
                                onOpenReader = { comicId, issueId, pageIdx ->
                                    navController.navigate(InkPanelRoutes.reader(comicId, issueId, pageIdx))
                                },
                                onAddToBag = viewModel::addToBag,
                                onDeleteBookmark = viewModel::deleteBookmark,
                                onBagClick = { navController.navigate(InkPanelRoutes.BAG) },
                                onBrowseStore = {
                                    navController.navigate(InkPanelRoutes.DISCOVER) {
                                        popUpTo(InkPanelRoutes.DISCOVER) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(InkPanelRoutes.SKILLS) {
                            ReadingSkillScreen(
                                state = skillState,
                                quizState = quizState,
                                coachTipState = coachTipState,
                                vocabGenState = vocabGenState,
                                onSelectComic = skillViewModel::selectComic,
                                onSetDailyGoal = skillViewModel::setDailyPageGoal,
                                onGenerateQuiz = { skillViewModel.generateQuiz() },
                                onSelectQuizAnswer = skillViewModel::selectQuizAnswer,
                                onSubmitQuiz = skillViewModel::submitQuiz,
                                onDismissQuiz = skillViewModel::dismissQuiz,
                                onGenerateVocab = { skillViewModel.generateVocabDeck() },
                                onToggleVocabMastered = skillViewModel::toggleWordMastered,
                                onDeleteVocab = skillViewModel::deleteVocabWord,
                                onRequestCoachTip = { skillViewModel.requestCoachTip() },
                                onOpenReader = { comicId ->
                                    val savedPage = uiState.libraryEntries[comicId]?.lastPageIndex ?: 0
                                    val issueId = uiState.libraryEntries[comicId]?.lastIssueId
                                    navController.navigate(InkPanelRoutes.reader(comicId, issueId, savedPage))
                                }
                            )
                        }

                        composable(InkPanelRoutes.PROFILE) {
                            ProfileScreen(
                                uiState = uiState,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetDefaultVertical = viewModel::setDefaultVerticalScroll,
                                onSetShowHalftone = viewModel::setShowHalftoneTexture,
                                onUpdateReaderName = viewModel::setReaderName
                            )
                        }

                        composable(InkPanelRoutes.BAG) {
                            BagScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onRemoveItem = viewModel::removeFromBag,
                                onClearBag = viewModel::clearBag,
                                onBrowseStore = {
                                    navController.navigate(InkPanelRoutes.DISCOVER) {
                                        popUpTo(InkPanelRoutes.DISCOVER) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                onGoToLibrary = {
                                    navController.navigate(InkPanelRoutes.LIBRARY) {
                                        popUpTo(InkPanelRoutes.DISCOVER) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onComicClick = { id -> navController.navigate(InkPanelRoutes.detail(id)) },
                                onCheckout = { note, onDone -> viewModel.checkoutBag(note, onDone) }
                            )
                        }

                        composable(
                            route = InkPanelRoutes.DETAIL,
                            arguments = listOf(navArgument("comicId") { type = NavType.StringType })
                        ) { entry ->
                            val comicId = entry.arguments?.getString("comicId") ?: ""
                            val comic = ComicCatalog.getById(comicId)
                            if (comic != null) {
                                ComicDetailScreen(
                                    comic = comic,
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onBagClick = { navController.navigate(InkPanelRoutes.BAG) },
                                    onAddToBag = { viewModel.addToBag(comic.id) },
                                    onInstantClaim = { viewModel.instantClaimComic(comic.id) },
                                    onToggleWishlist = { viewModel.toggleWishlist(comic.id) },
                                    onReadIssue = { issueId ->
                                        val savedPage = uiState.libraryEntries[comic.id]?.lastPageIndex ?: 0
                                        navController.navigate(InkPanelRoutes.reader(comic.id, issueId, savedPage))
                                    },
                                    onSimilarClick = { id -> navController.navigate(InkPanelRoutes.detail(id)) },
                                    onSubmitReview = { stars, headline, body ->
                                        viewModel.submitReview(comic.id, stars, headline, body)
                                    }
                                )
                            } else {
                                navController.popBackStack()
                            }
                        }

                        composable(
                            route = InkPanelRoutes.READER,
                            arguments = listOf(
                                navArgument("comicId") { type = NavType.StringType },
                                navArgument("issueId") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                },
                                navArgument("pageIndex") {
                                    type = NavType.IntType
                                    defaultValue = 0
                                }
                            )
                        ) { entry ->
                            val comicId = entry.arguments?.getString("comicId") ?: ""
                            val issueId = entry.arguments?.getString("issueId")
                            val pageIndex = entry.arguments?.getInt("pageIndex") ?: 0
                            val comic = ComicCatalog.getById(comicId)
                            if (comic != null) {
                                ComicReaderScreen(
                                    comic = comic,
                                    initialIssueId = issueId,
                                    initialPageIndex = pageIndex,
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onOpenSkillQuiz = { id ->
                                        skillViewModel.selectComic(id)
                                        navController.navigate(InkPanelRoutes.SKILLS) {
                                            popUpTo(InkPanelRoutes.DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                        }
                                        skillViewModel.generateQuiz(comic)
                                    },
                                    onLogSession = { activeIssueId, durationSec, wordsRead, pagesRead, usedTts ->
                                        skillViewModel.logReadingSession(
                                            comicId = comic.id,
                                            issueId = activeIssueId,
                                            durationSeconds = durationSec,
                                            wordsRead = wordsRead,
                                            pagesRead = pagesRead,
                                            usedReadAloud = usedTts
                                        )
                                    },
                                    onSaveProgress = { activeIssueId, pageIdx, total ->
                                        viewModel.saveReadingProgress(comic.id, activeIssueId, pageIdx, total)
                                    },
                                    onToggleBookmark = { activeIssueId, pageIdx, label ->
                                        viewModel.toggleBookmark(comic.id, activeIssueId, pageIdx, label)
                                    },
                                    onBrightnessChange = viewModel::setReaderBrightness
                                )
                            } else {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}
