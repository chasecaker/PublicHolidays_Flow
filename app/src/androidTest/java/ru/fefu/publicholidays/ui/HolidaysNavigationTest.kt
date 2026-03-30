package ru.fefu.publicholidays.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.junit.Rule
import org.junit.Test
import ru.fefu.publicholidays.ui.model.HolidayUi
import ru.fefu.publicholidays.ui.screen.HolidayDetailScreen
import ru.fefu.publicholidays.ui.screen.HolidaysListScreen
import ru.fefu.publicholidays.ui.state.HolidayDetailUiState
import ru.fefu.publicholidays.ui.state.HolidaysUiState

class HolidaysNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun listItemClick_opensDetailScreenForCorrectHoliday() {
        val holiday = HolidayUi(
            id = "2026-01-01|RU|New Year's Day",
            date = "2026-01-01",
            localName = "Новый год",
            name = "New Year's Day",
            countryCode = "RU",
            fixed = true,
            global = true,
            types = listOf("Public")
        )

        composeTestRule.setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "list"
                ) {
                    composable("list") {
                        HolidaysListScreen(
                            state = HolidaysUiState.Success(
                                data = listOf(holiday),
                                favourites = emptySet()
                            ),
                            query = "",
                            onQueryChange = {},
                            onItemClick = { id -> navController.navigate("detail/$id") },
                            onOpenFavourites = {},
                            onRetry = {},
                            onToggleFavourite = {},
                            onLoad = {}
                        )
                    }

                    composable(
                        route = "detail/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("id").orEmpty()
                        val detailState = if (id == holiday.date) {
                            HolidayDetailUiState.Success(holiday)
                        } else {
                            HolidayDetailUiState.NotFound
                        }

                        HolidayDetailScreen(
                            state = detailState,
                            onBack = {},
                            onRetry = {}
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("New Year's Day").performClick()

        composeTestRule.onNodeWithText("Детали праздника").assertIsDisplayed()
        composeTestRule.onNodeWithText("Местное название: Новый год").assertIsDisplayed()
        composeTestRule.onNodeWithText("Дата: 2026-01-01").assertIsDisplayed()
    }
}