package ru.fefu.publicholidays.viewmodel

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ru.fefu.publicholidays.data.repository.HolidaysRepository
import ru.fefu.publicholidays.testutil.FakeFavoriteHolidayDao
import ru.fefu.publicholidays.testutil.FakeHolidaysApi
import ru.fefu.publicholidays.testutil.MainDispatcherRule
import ru.fefu.publicholidays.testutil.TestData
import ru.fefu.publicholidays.ui.state.FavouriteHolidaysUiState
import ru.fefu.publicholidays.ui.state.HolidaysUiState
import ru.fefu.publicholidays.ui.viewmodel.HolidaysViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class HolidaysViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadHolidays_whenRepositoryReturnsData_setsSuccessState() = runTest {
        val api = FakeHolidaysApi().apply {
            holidaysResult = TestData.holidaysDto
        }
        val dao = FakeFavoriteHolidayDao()
        val repository = HolidaysRepository(api, dao)
        val viewModel = HolidaysViewModel(repository)

        viewModel.loadHolidays()

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HolidaysUiState.Success)

        state as HolidaysUiState.Success
        assertEquals(2, state.data.size)
        assertEquals("New Year's Day", state.data[0].name)
        assertEquals("2026-01-01|RU|New Year's Day", state.data[0].id)
        assertTrue(state.favourites.isEmpty())

        assertTrue(viewModel.favouritesUiState is FavouriteHolidaysUiState.Empty)
    }
    @Test
    fun loadHolidays_whenRepositoryThrows_setsErrorState() = runTest {
        val api = FakeHolidaysApi().apply {
            holidaysException = RuntimeException("Network error")
        }
        val dao = FakeFavoriteHolidayDao()
        val repository = HolidaysRepository(api, dao)
        val viewModel = HolidaysViewModel(repository)

        viewModel.loadHolidays()

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HolidaysUiState.Error)

        state as HolidaysUiState.Error
        assertEquals("Network error", state.message)
    }
    @Test
    fun loadHolidays_whenRepositoryReturnsEmptyList_setsEmptyState() = runTest {
        val api = FakeHolidaysApi().apply {
            holidaysResult = emptyList()
        }
        val dao = FakeFavoriteHolidayDao()
        val repository = HolidaysRepository(api, dao)
        val viewModel = HolidaysViewModel(repository)

        viewModel.loadHolidays()

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is HolidaysUiState.Empty)
    }
    @Test
    fun loadHolidays_afterErrorAndRetry_changesStateFromErrorToSuccess() = runTest {
        val api = FakeHolidaysApi().apply {
            holidaysException = RuntimeException("Network error")
        }
        val dao = FakeFavoriteHolidayDao()
        val repository = HolidaysRepository(api, dao)
        val viewModel = HolidaysViewModel(repository)

        viewModel.loadHolidays()
        advanceUntilIdle()

        val firstState = viewModel.uiState.value
        assertTrue(firstState is HolidaysUiState.Error)

        api.holidaysException = null
        api.holidaysResult = TestData.holidaysDto

        viewModel.loadHolidays()

        val loadingState = viewModel.uiState.value
        assertTrue(loadingState is HolidaysUiState.Loading)

        advanceUntilIdle()

        val finalState = viewModel.uiState.value
        assertTrue(finalState is HolidaysUiState.Success)

        finalState as HolidaysUiState.Success
        assertEquals(2, finalState.data.size)
        assertEquals("New Year's Day", finalState.data[0].name)
    }
}