package ru.fefu.publicholidays.viewmodel

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ru.fefu.publicholidays.data.repository.HolidaysRepository
import ru.fefu.publicholidays.testutil.FakeFavoriteHolidayDao
import ru.fefu.publicholidays.testutil.FakeHolidaysApi
import ru.fefu.publicholidays.testutil.MainDispatcherRule
import ru.fefu.publicholidays.ui.state.HolidayDetailUiState
import ru.fefu.publicholidays.ui.viewmodel.HolidayDetailViewModel
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import ru.fefu.publicholidays.testutil.TestData

@OptIn(ExperimentalCoroutinesApi::class)
class HolidayDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun init_whenArgIdIsMissing_setsNotFoundState() {
        val api = FakeHolidaysApi()
        val dao = FakeFavoriteHolidayDao()
        val repository = HolidaysRepository(api, dao)
        val savedStateHandle = SavedStateHandle()

        val viewModel = HolidayDetailViewModel(repository, savedStateHandle)

        assertTrue(viewModel.uiState is HolidayDetailUiState.NotFound)
    }
    @Test
    fun loadHoliday_whenRepositoryReturnsData_setsSuccessState() = runTest {
        val api = FakeHolidaysApi().apply {
            holidaysResult = listOf(TestData.newYearDto, TestData.christmasDto)
        }
        val dao = FakeFavoriteHolidayDao()
        val repository = HolidaysRepository(api, dao)
        val savedStateHandle = SavedStateHandle(
            mapOf(ru.fefu.publicholidays.ui.navigation.Routes.ARG_ID to "2026-01-01")
        )

        val viewModel = HolidayDetailViewModel(repository, savedStateHandle)

        viewModel.loadHoliday("2026-01-01")

        advanceUntilIdle()

        val state = viewModel.uiState
        assertTrue(state is HolidayDetailUiState.Success)

        state as HolidayDetailUiState.Success
        assertEquals("New Year's Day", state.holiday.name)
        assertEquals("2026-01-01", state.holiday.date)
        assertEquals("2026-01-01|RU|New Year's Day", state.holiday.id)
    }
    @Test
    fun loadHoliday_whenRepositoryThrows_setsErrorState() = runTest {
        val api = FakeHolidaysApi().apply {
            holidaysException = RuntimeException("Detail error")
        }
        val dao = FakeFavoriteHolidayDao()
        val repository = HolidaysRepository(api, dao)
        val savedStateHandle = SavedStateHandle(
            mapOf(ru.fefu.publicholidays.ui.navigation.Routes.ARG_ID to "2026-01-01")
        )

        val viewModel = HolidayDetailViewModel(repository, savedStateHandle)

        viewModel.loadHoliday("2026-01-01")

        advanceUntilIdle()

        val state = viewModel.uiState
        assertTrue(state is HolidayDetailUiState.Error)

        state as HolidayDetailUiState.Error
        assertEquals("Detail error", state.message)
    }
}