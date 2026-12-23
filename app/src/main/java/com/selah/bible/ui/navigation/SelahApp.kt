package com.selah.bible.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.selah.bible.di.AppContainer
import com.selah.bible.domain.model.UserPreferences
import com.selah.bible.ui.components.AmbientGlassBackdrop
import com.selah.bible.ui.components.GlassBottomBar
import com.selah.bible.ui.components.GlassElevation
import com.selah.bible.ui.components.GlassNavItem
import com.selah.bible.ui.components.GlassSurface
import com.selah.bible.ui.screens.bible.BibleScreen
import com.selah.bible.ui.screens.bible.BibleViewModel
import com.selah.bible.ui.screens.home.HomeScreen
import com.selah.bible.ui.screens.home.HomeViewModel
import com.selah.bible.ui.screens.library.LibraryScreen
import com.selah.bible.ui.screens.library.LibraryViewModel
import com.selah.bible.ui.screens.search.SearchScreen
import com.selah.bible.ui.screens.search.SearchViewModel
import com.selah.bible.ui.screens.settings.SettingsScreen
import com.selah.bible.ui.screens.settings.SettingsViewModel
import com.selah.bible.ui.theme.SelahTheme
import kotlinx.coroutines.launch

@Composable
fun SelahApp(
    container: AppContainer,
    preferences: UserPreferences
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    // Shared ViewModels scoped to the activity navigation host so jumping between screens preserves state smoothly
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(
            bibleRepository = container.bibleRepository,
            libraryRepository = container.libraryRepository,
            preferencesRepository = container.preferencesRepository
        )
    )
    val bibleViewModel: BibleViewModel = viewModel(
        factory = BibleViewModel.Factory(
            bibleRepository = container.bibleRepository,
            libraryRepository = container.libraryRepository,
            preferencesRepository = container.preferencesRepository
        )
    )
    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModel.Factory(
            bibleRepository = container.bibleRepository,
            preferencesRepository = container.preferencesRepository
        )
    )
    val libraryViewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModel.Factory(
            libraryRepository = container.libraryRepository
        )
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            bibleRepository = container.bibleRepository,
            preferencesRepository = container.preferencesRepository
        )
    )

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openPassageInBible: (Int, Int, Int?) -> Unit = { bookNumber, chapter, verse ->
        bibleViewModel.openChapter(bookNumber, chapter, highlightVerse = verse)
        navigateToTab(Routes.BIBLE)
    }

    val navItems = remember {
        listOf(
            GlassNavItem(Routes.HOME, "Home", Icons.Outlined.Home, Icons.Filled.Home),
            GlassNavItem(
                Routes.BIBLE,
                "Bible",
                Icons.AutoMirrored.Outlined.MenuBook,
                Icons.AutoMirrored.Filled.MenuBook
            ),
            GlassNavItem(Routes.SEARCH, "Search", Icons.Outlined.Search, Icons.Filled.Search),
            GlassNavItem(Routes.LIBRARY, "Library", Icons.Outlined.Bookmarks, Icons.Filled.Bookmarks),
            GlassNavItem(Routes.SETTINGS, "Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
        )
    }

    AmbientGlassBackdrop(animate = preferences.smoothGlassAnimations) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                enterTransition = { fadeIn(tween(240)) },
                exitTransition = { fadeOut(tween(180)) },
                popEnterTransition = { fadeIn(tween(240)) },
                popExitTransition = { fadeOut(tween(180)) },
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        viewModel = homeViewModel,
                        readingFont = preferences.readingFont,
                        onOpenChapter = openPassageInBible,
                        onOpenBible = { testament ->
                            if (testament != null && bibleViewModel.uiState.value.hasTranslations) {
                                bibleViewModel.openPicker(testament)
                            }
                            navigateToTab(Routes.BIBLE)
                        },
                        onOpenSearch = { navigateToTab(Routes.SEARCH) },
                        onOpenLibrary = { navigateToTab(Routes.LIBRARY) },
                        onOpenSettingsImport = { navigateToTab(Routes.SETTINGS) },
                        onShowMessage = showMessage
                    )
                }

                composable(Routes.BIBLE) {
                    BibleScreen(
                        viewModel = bibleViewModel,
                        preferences = preferences,
                        onOpenSettingsImport = { navigateToTab(Routes.SETTINGS) },
                        onShowMessage = showMessage
                    )
                }

                composable(Routes.SEARCH) {
                    SearchScreen(
                        viewModel = searchViewModel,
                        readingFont = preferences.readingFont,
                        onOpenResult = { bookNumber, chapter, verse ->
                            openPassageInBible(bookNumber, chapter, verse)
                        },
                        onOpenSettingsImport = { navigateToTab(Routes.SETTINGS) }
                    )
                }

                composable(Routes.LIBRARY) {
                    LibraryScreen(
                        viewModel = libraryViewModel,
                        readingFont = preferences.readingFont,
                        onOpenReference = { bookNumber, chapter, verse ->
                            openPassageInBible(bookNumber, chapter, verse)
                        },
                        onOpenBible = { navigateToTab(Routes.BIBLE) },
                        onShowMessage = showMessage
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        viewModel = settingsViewModel,
                        onShowMessage = showMessage
                    )
                }
            }

            // Frosted Snackbar Toast above bottom navigation
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 104.dp)
            ) { data ->
                val glass = SelahTheme.glass
                GlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    elevation = GlassElevation.ELEVATED,
                    accented = true,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 18.dp,
                        vertical = 12.dp
                    )
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textPrimary
                    )
                }
            }

            // Floating Glass Bottom Navigation Bar
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                GlassBottomBar(
                    items = navItems,
                    selectedRoute = currentRoute,
                    onNavigate = navigateToTab
                )
            }
        }
    }
}
