package ru.fefu.publicholidays.ui.navigation

object Routes {
    const val LIST = "holidays_list"
    const val DETAIL = "holiday_detail"
    const val FAVOURITES = "favourites"

    const val ARG_ID = "id"
    const val DETAIL_ROUTE = "$DETAIL/{$ARG_ID}"

    fun detailRoute(id: String) = "$DETAIL/$id"
}
