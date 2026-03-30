package ru.fefu.publicholidays.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.fefu.publicholidays.ui.screen.FavouritesScreen
import ru.fefu.publicholidays.ui.screen.HolidayDetailScreen
import ru.fefu.publicholidays.ui.screen.HolidaysListScreen
import ru.fefu.publicholidays.ui.viewmodel.HolidayDetailViewModel
import ru.fefu.publicholidays.ui.viewmodel.HolidaysViewModel

@Composable
fun HolidaysNavGraph() {
    val navController = rememberNavController()
    val holidaysViewModel: HolidaysViewModel = hiltViewModel()

    val listState by holidaysViewModel.uiState.collectAsStateWithLifecycle()
    val query by holidaysViewModel.query.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST
    ) {
        composable(Routes.LIST) {
            HolidaysListScreen(
                state = listState,
                query = query,
                onQueryChange = holidaysViewModel::onSearchQueryChange,
                onItemClick = { id -> navController.navigate(Routes.detailRoute(id)) },
                onOpenFavourites = { navController.navigate(Routes.FAVOURITES) },
                onRetry = holidaysViewModel::refresh,
                onToggleFavourite = holidaysViewModel::toggleFavourite,
                onLoad = holidaysViewModel::loadHolidays
            )
        }

        composable(Routes.FAVOURITES) {
            FavouritesScreen(
                state = holidaysViewModel.favouritesUiState,
                onBack = { navController.popBackStack() },
                onItemClick = { id -> navController.navigate(Routes.detailRoute(id)) },
                onRemoveFavourite = holidaysViewModel::removeFromFavourites
            )
        }

        composable(
            route = Routes.DETAIL_ROUTE,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.StringType })
        ) {
            val detailViewModel: HolidayDetailViewModel = hiltViewModel()

            HolidayDetailScreen(
                state = detailViewModel.uiState,
                onBack = { navController.popBackStack() },
                onRetry = { detailViewModel.loadHoliday() }
            )
        }
    }
}