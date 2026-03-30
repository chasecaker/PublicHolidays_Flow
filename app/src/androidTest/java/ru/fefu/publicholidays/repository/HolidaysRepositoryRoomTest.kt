package ru.fefu.publicholidays.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.fefu.publicholidays.data.local.AppDatabase
import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.remote.HolidaysApi
import ru.fefu.publicholidays.data.repository.HolidaysRepository

@RunWith(AndroidJUnit4::class)
class HolidaysRepositoryRoomTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: HolidaysRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        repository = HolidaysRepository(
            api = FakeHolidaysApi(),
            favoriteHolidayDao = database.favoriteHolidayDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addSameFavoriteTwice_keepsOnlyOneRecord() = runBlocking {
        val holiday = PublicHolidayDto(
            date = "2026-01-01",
            localName = "Новый год",
            name = "New Year's Day",
            countryCode = "RU",
            fixed = true,
            global = true,
            counties = null,
            launchYear = null,
            types = listOf("Public")
        )

        repository.addToFavorites(holiday)
        repository.addToFavorites(holiday)

        val favorites = repository.getFavoriteHolidays().first()

        assertEquals(1, favorites.size)
        assertEquals("2026-01-01", favorites.first().date)
        assertEquals("New Year's Day", favorites.first().name)
    }

    private class FakeHolidaysApi : HolidaysApi {
        override suspend fun getPublicHolidays(
            year: Int,
            countryCode: String
        ): List<PublicHolidayDto> {
            return emptyList()
        }
    }
    @Test
    fun addFavorite_thenReadBack_returnsSameHoliday() = runBlocking {
        val holiday = PublicHolidayDto(
            date = "2026-01-07",
            localName = "Рождество Христово",
            name = "Orthodox Christmas Day",
            countryCode = "RU",
            fixed = true,
            global = true,
            counties = null,
            launchYear = null,
            types = listOf("Public")
        )

        repository.addToFavorites(holiday)

        val favorites = repository.getFavoriteHolidays().first()

        assertEquals(1, favorites.size)

        val saved = favorites.first()
        assertEquals("2026-01-07", saved.date)
        assertEquals("Рождество Христово", saved.localName)
        assertEquals("Orthodox Christmas Day", saved.name)
        assertEquals("RU", saved.countryCode)
        assertEquals(true, saved.fixed)
        assertEquals(true, saved.global)
    }
}