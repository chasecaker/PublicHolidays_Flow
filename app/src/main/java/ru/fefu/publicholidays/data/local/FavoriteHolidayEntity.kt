package ru.fefu.publicholidays.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_holidays")
data class FavoriteHolidayEntity(
    @PrimaryKey
    val favoriteId: String,
    val date: String,
    val localName: String,
    val name: String,
    val countryCode: String,
    val fixed: Boolean,
    val global: Boolean
)