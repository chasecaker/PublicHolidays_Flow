package ru.fefu.publicholidays.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collect
import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.repository.HolidaysRepository
import ru.fefu.publicholidays.ui.model.HolidayUi
import ru.fefu.publicholidays.ui.state.FavouriteHolidaysUiState
import ru.fefu.publicholidays.ui.state.HolidaysUiState
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class HolidaysViewModel @Inject constructor(
    private val repository: HolidaysRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    val query: StateFlow<String> = searchQuery

    private val refreshEvents = MutableSharedFlow<Unit>(
        replay = 1,
        extraBufferCapacity = 1
    )

    private val holidaySource: Flow<HolidaySourceState> = refreshEvents
        .flatMapLatest {
            flow {
                emit(HolidaySourceState.Loading)

                val holidays = repository.getHolidays(
                    year = 2026,
                    countryCode = "RU"
                ).map { it.toUi() }

                emit(HolidaySourceState.Data(holidays))
            }.catch { e ->
                emit(HolidaySourceState.Error(e.message ?: "Unknown error"))
            }
        }

    private val debouncedQuery: Flow<String> = searchQuery
        .map { it.trim() }
        .distinctUntilChanged()
        .debounce { query ->
            if (query.isEmpty()) 0L else 300L
        }

    val uiState: StateFlow<HolidaysUiState> = combine(
        holidaySource,
        debouncedQuery,
        repository.getFavoriteIds()
    ) { sourceState, query, favoriteIds ->
        when (sourceState) {
            is HolidaySourceState.Loading -> HolidaysUiState.Loading

            is HolidaySourceState.Error -> HolidaysUiState.Error(sourceState.message)

            is HolidaySourceState.Data -> {
                val filtered = if (query.isEmpty()) {
                    sourceState.data
                } else {
                    sourceState.data.filter { holiday ->
                        holiday.name.contains(query, ignoreCase = true) ||
                                holiday.localName.contains(query, ignoreCase = true) ||
                                holiday.date.contains(query, ignoreCase = true)
                    }
                }

                if (sourceState.data.isEmpty()) {
                    HolidaysUiState.Empty
                } else {
                    HolidaysUiState.Success(
                        data = filtered,
                        favourites = favoriteIds
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HolidaysUiState.Loading
    )

    var favouritesUiState by mutableStateOf<FavouriteHolidaysUiState>(FavouriteHolidaysUiState.Loading)
        private set

    init {
        observeFavouriteHolidays()
    }

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun refresh() {
        refreshEvents.tryEmit(Unit)
    }

    fun loadHolidays() {
        refresh()
    }

    private fun observeFavouriteHolidays() {
        viewModelScope.launch {
            try {
                repository.getFavoriteHolidays().collect { favourites ->
                    val favouriteUi = favourites.map { it.toUi() }

                    favouritesUiState = if (favouriteUi.isEmpty()) {
                        FavouriteHolidaysUiState.Empty
                    } else {
                        FavouriteHolidaysUiState.Success(favouriteUi)
                    }
                }
            } catch (e: Exception) {
                favouritesUiState = FavouriteHolidaysUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun toggleFavourite(date: String) {
        val current = uiState.value
        if (current !is HolidaysUiState.Success) return

        val holidayUi = current.data.firstOrNull { it.date == date } ?: return

        viewModelScope.launch {
            repository.toggleFavorite(holidayUi.toDto())
        }
    }

    fun removeFromFavourites(date: String) {
        val current = favouritesUiState
        if (current !is FavouriteHolidaysUiState.Success) return

        val holidayUi = current.data.firstOrNull { it.date == date } ?: return

        viewModelScope.launch {
            repository.removeFromFavorites(holidayUi.toDto())
        }
    }

    private fun PublicHolidayDto.toUi(): HolidayUi {
        return HolidayUi(
            id = "$date|$countryCode|$name",
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global,
            types = types
        )
    }

    private fun HolidayUi.toDto(): PublicHolidayDto {
        return PublicHolidayDto(
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global,
            counties = null,
            launchYear = null,
            types = types
        )
    }

    private sealed interface HolidaySourceState {
        data object Loading : HolidaySourceState
        data class Data(val data: List<HolidayUi>) : HolidaySourceState
        data class Error(val message: String) : HolidaySourceState
    }
}