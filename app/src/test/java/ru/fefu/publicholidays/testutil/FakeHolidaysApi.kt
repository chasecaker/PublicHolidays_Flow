package ru.fefu.publicholidays.testutil

import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.remote.HolidaysApi

class FakeHolidaysApi : HolidaysApi {

    var holidaysResult: List<PublicHolidayDto> = emptyList()
    var holidaysException: Throwable? = null

    override suspend fun getPublicHolidays(
        year: Int,
        countryCode: String
    ): List<PublicHolidayDto> {
        holidaysException?.let { throw it }
        return holidaysResult
    }
}