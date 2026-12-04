package com.musaw.muboxd.ui

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.musaw.muboxd.AppContainer
import com.musaw.muboxd.model.MediaType
import com.musaw.muboxd.ui.detail.DetailViewModel
import com.musaw.muboxd.ui.detail.MovieDetailScreen
import com.musaw.muboxd.ui.detail.ShowDetailScreen
import com.musaw.muboxd.ui.library.LibraryScreen
import com.musaw.muboxd.ui.library.LibraryViewModel
import com.musaw.muboxd.ui.report.ReportScreen
import com.musaw.muboxd.ui.report.ReportViewModel
import com.musaw.muboxd.ui.search.SearchScreen
import com.musaw.muboxd.ui.search.SearchViewModel
import com.musaw.muboxd.ui.theme.Amber
import com.musaw.muboxd.util.vmFactory

object Routes {
    const val MOVIES = "movies"
    const val TV = "tv"
    const val REPORT = "report"
    const val SEARCH = "search?q={q}&r={r}"
    const val MOVIE_DETAIL = "movie/{id}"
    const val SHOW_DETAIL = "show/{id}"

    fun movie(id: Long) = "movie/$id"
    fun show(id: Long) = "show/$id"

    fun search(query: String? = null, noteRating: Int? = null): String =
        if (query.isNullOrBlank()) {
            "search"
        } else {
            "search?q=${Uri.encode(query)}&r=${noteRating?.toString().orEmpty()}"
        }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.MOVIES, "Movies", Icons.Filled.PlayArrow),
    Tab(Routes.TV, "TV", Icons.AutoMirrored.Filled.List),
    Tab(Routes.REPORT, "Report", Icons.Filled.Star),
)

@Composable
fun MuboxdRoot(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val libraryViewModel: LibraryViewModel = viewModel(
        factory = vmFactory { LibraryViewModel(container.repository) },
    )
    val items by libraryViewModel.items.collectAsStateWithLifecycle()

    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateToTab(navController, tab.route, currentRoute) },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Amber,
                                    selectedTextColor = Amber,
                                    indicatorColor = Amber.copy(alpha = 0.14f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.MOVIES,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.MOVIES) {
                LibraryScreen(
                    type = MediaType.MOVIE,
                    items = items,
                    onOpen = { navController.navigate(Routes.movie(it)) },
                    onAdd = { navController.navigate(Routes.search()) },
                )
            }

            composable(Routes.TV) {
                LibraryScreen(
                    type = MediaType.TV,
                    items = items,
                    onOpen = { navController.navigate(Routes.show(it)) },
                    onAdd = { navController.navigate(Routes.search()) },
                )
            }

            composable(Routes.REPORT) {
                val reportViewModel: ReportViewModel = viewModel(
                    factory = vmFactory {
                        ReportViewModel(
                            repository = container.repository,
                            noteRepository = container.noteRepository,
                            draftStore = container.noteDraftStore,
                        )
                    },
                )
                ReportScreen(
                    viewModel = reportViewModel,
                    onOpen = { item ->
                        navController.navigate(
                            if (item.type == MediaType.MOVIE) Routes.movie(item.id) else Routes.show(item.id),
                        )
                    },
                    onSearchNote = { title, rating ->
                        navController.navigate(Routes.search(title, rating))
                    },
                )
            }

            composable(
                route = Routes.SEARCH,
                arguments = listOf(
                    navArgument("q") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument("r") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                ),
            ) { entry ->
                val initialQuery = entry.arguments?.getString("q").orEmpty()
                val noteRating = entry.arguments?.getString("r")?.toIntOrNull()
                val searchViewModel: SearchViewModel = viewModel(
                    factory = vmFactory {
                        SearchViewModel(container.repository, initialQuery, noteRating)
                    },
                )
                SearchScreen(
                    hasCredentials = container.hasCredentials,
                    onBack = { navController.popBackStack() },
                    viewModel = searchViewModel,
                )
            }

            composable(
                route = Routes.MOVIE_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                val detailViewModel: DetailViewModel = viewModel(
                    key = "movie-$id",
                    factory = vmFactory { DetailViewModel(container.repository, id) },
                )
                MovieDetailScreen(
                    viewModel = detailViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.SHOW_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                val detailViewModel: DetailViewModel = viewModel(
                    key = "show-$id",
                    factory = vmFactory { DetailViewModel(container.repository, id) },
                )
                ShowDetailScreen(
                    viewModel = detailViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun navigateToTab(
    navController: NavHostController,
    route: String,
    currentRoute: String?,
) {
    if (route == currentRoute) return
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
