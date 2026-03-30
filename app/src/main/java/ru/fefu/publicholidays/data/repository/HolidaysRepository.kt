package ru.fefu.publicholidays.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.fefu.publicholidays.data.local.FavoriteHolidayDao
import ru.fefu.publicholidays.data.local.FavoriteHolidayEntity
import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.remote.HolidaysApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HolidaysRepository @Inject constructor(
    private val api: HolidaysApi,
    private val favoriteHolidayDao: FavoriteHolidayDao
) {

    suspend fun getHolidays(year: Int, countryCode: String): List<PublicHolidayDto> {
        return api.getPublicHolidays(year, countryCode)
    }

    suspend fun getHolidayByDate(
        date: String,
        year: Int,
        countryCode: String
    ): PublicHolidayDto? {
        return api.getPublicHolidays(year, countryCode)
            .firstOrNull { it.date == date }
    }

    fun getFavoriteHolidays(): Flow<List<PublicHolidayDto>> {
        return favoriteHolidayDao.getAllFavorites().map { favorites ->
            favorites.map { entity -> entity.toDto() }
        }
    }

    fun getFavoriteIds(): Flow<Set<String>> {
        return favoriteHolidayDao.getAllFavoriteIds().map { ids ->
            ids.toSet()
        }
    }

    suspend fun isFavorite(holiday: PublicHolidayDto): Boolean {
        return favoriteHolidayDao.isFavorite(holiday.toFavoriteId())
    }

    suspend fun addToFavorites(holiday: PublicHolidayDto) {
        favoriteHolidayDao.insertFavorite(holiday.toEntity())
    }

    suspend fun removeFromFavorites(holiday: PublicHolidayDto) {
        favoriteHolidayDao.deleteFavoriteById(holiday.toFavoriteId())
    }

    suspend fun toggleFavorite(holiday: PublicHolidayDto) {
        val favoriteId = holiday.toFavoriteId()

        if (favoriteHolidayDao.isFavorite(favoriteId)) {
            favoriteHolidayDao.deleteFavoriteById(favoriteId)
        } else {
            favoriteHolidayDao.insertFavorite(holiday.toEntity())
        }
    }

    private fun PublicHolidayDto.toEntity(): FavoriteHolidayEntity {
        return FavoriteHolidayEntity(
            favoriteId = toFavoriteId(),
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global
        )
    }

    private fun FavoriteHolidayEntity.toDto(): PublicHolidayDto {
        return PublicHolidayDto(
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global,
            counties = null,
            launchYear = null,
            types = emptyList()
        )
    }

    private fun PublicHolidayDto.toFavoriteId(): String {
        return "$date|$countryCode|$name"
    }
}