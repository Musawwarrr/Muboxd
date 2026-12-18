package com.musaw.muboxd.ui

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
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
import com.musaw.muboxd.R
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
import com.musaw.muboxd.ui.theme.HairlineSoft
import com.musaw.muboxd.ui.theme.TextMuted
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

private data class Tab(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int,
)

private val tabs = listOf(
    Tab(Routes.MOVIES, "Movies", R.drawable.ic_movies),
    Tab(Routes.TV, "TV", R.drawable.ic_tv),
    Tab(Routes.REPORT, "Report", R.drawable.ic_report),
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
                MuboxdBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { route -> navigateToTab(navController, route, currentRoute) },
                )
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

@Composable
private fun MuboxdBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
    ) {
        HorizontalDivider(thickness = 1.dp, color = HairlineSoft)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val tint by animateColorAsState(
                    targetValue = if (selected) Amber else TextMuted,
                    animationSpec = tween(durationMillis = 180),
                    label = "tabTint",
                )
                val indicator by animateColorAsState(
                    targetValue = if (selected) Amber else Color.Transparent,
                    animationSpec = tween(durationMillis = 180),
                    label = "tabIndicator",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onSelect(tab.route) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        painter = painterResource(tab.iconRes),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(23.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = tint,
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(indicator),
                    )
                }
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
