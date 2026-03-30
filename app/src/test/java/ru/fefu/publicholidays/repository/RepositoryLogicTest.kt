package ru.fefu.publicholidays.repository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.repository.HolidaysRepository
import ru.fefu.publicholidays.testutil.FakeFavoriteHolidayDao
import ru.fefu.publicholidays.testutil.FakeHolidaysApi
import ru.fefu.publicholidays.testutil.TestData
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoryLogicTest {

    @Test
    fun favoriteHolidaysFlow_emitsFullSequence_whenAddAndRemove() = runTest {
        val repository = HolidaysRepository(
            api = FakeHolidaysApi(),
            favoriteHolidayDao = FakeFavoriteHolidayDao()
        )

        val emissions = mutableListOf<List<PublicHolidayDto>>()

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.getFavoriteHolidays()
                .take(4)
                .toList(emissions)
        }

        repository.addToFavorites(TestData.newYearDto)
        repository.addToFavorites(TestData.christmasDto)
        repository.removeFromFavorites(TestData.newYearDto)

        collectJob.join()

        assertEquals(4, emissions.size)

        assertEquals(0, emissions[0].size)

        assertEquals(1, emissions[1].size)
        assertEquals("2026-01-01", emissions[1][0].date)

        assertEquals(2, emissions[2].size)
        assertEquals("2026-01-01", emissions[2][0].date)
        assertEquals("2026-01-07", emissions[2][1].date)

        assertEquals(1, emissions[3].size)
        assertEquals("2026-01-07", emissions[3][0].date)
    }
    @Test
    fun favoriteHolidaysFlow_whenSameHolidayAddedTwice_neverEmitsDuplicateItems() = runTest {
        val repository = HolidaysRepository(
            api = FakeHolidaysApi(),
            favoriteHolidayDao = FakeFavoriteHolidayDao()
        )

        repository.addToFavorites(TestData.newYearDto)
        repository.addToFavorites(TestData.newYearDto)

        val favorites = repository.getFavoriteHolidays().first()

        assertEquals(1, favorites.size)
        assertEquals("2026-01-01", favorites[0].date)
        assertEquals("New Year's Day", favorites[0].name)
    }
}