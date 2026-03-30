package ru.fefu.publicholidays.testutil

import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.ui.model.HolidayUi

object TestData {

    val newYearDto = PublicHolidayDto(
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

    val christmasDto = PublicHolidayDto(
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

    val newYearUi = HolidayUi(
        id = "2026-01-01|RU|New Year's Day",
        date = "2026-01-01",
        localName = "Новый год",
        name = "New Year's Day",
        countryCode = "RU",
        fixed = true,
        global = true,
        types = listOf("Public")
    )

    val christmasUi = HolidayUi(
        id = "2026-01-07|RU|Orthodox Christmas Day",
        date = "2026-01-07",
        localName = "Рождество Христово",
        name = "Orthodox Christmas Day",
        countryCode = "RU",
        fixed = true,
        global = true,
        types = listOf("Public")
    )

    val holidaysDto = listOf(newYearDto, christmasDto)
    val holidaysUi = listOf(newYearUi, christmasUi)
}