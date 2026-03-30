package ru.fefu.publicholidays.testutil

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ru.fefu.publicholidays.data.local.FavoriteHolidayDao
import ru.fefu.publicholidays.data.local.FavoriteHolidayEntity

class FakeFavoriteHolidayDao : FavoriteHolidayDao {

    private val favoritesFlow = MutableStateFlow<List<FavoriteHolidayEntity>>(emptyList())

    override fun getAllFavorites(): Flow<List<FavoriteHolidayEntity>> {
        return favoritesFlow
    }

    override fun getAllFavoriteIds(): Flow<List<String>> {
        return favoritesFlow.map { favorites ->
            favorites.map { it.favoriteId }
        }
    }

    override suspend fun insertFavorite(holiday: FavoriteHolidayEntity) {
        val current = favoritesFlow.value.toMutableList()
        val index = current.indexOfFirst { it.favoriteId == holiday.favoriteId }

        if (index >= 0) {
            current[index] = holiday
        } else {
            current.add(holiday)
        }

        favoritesFlow.value = current.sortedBy { it.date }
    }

    override suspend fun deleteFavoriteById(favoriteId: String) {
        favoritesFlow.value = favoritesFlow.value.filterNot { it.favoriteId == favoriteId }
    }

    override suspend fun isFavorite(favoriteId: String): Boolean {
        return favoritesFlow.value.any { it.favoriteId == favoriteId }
    }
}