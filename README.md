1. ФИО: Раднаева Елизавета Сергеевна  
2. Группа: Б9123-09.03.03пикд

3. Источники данных/событий:
   1. строка поиска (`searchQuery: StateFlow<String>`)
   2. поток действий пользователя (`refreshEvents: SharedFlow<Unit>`)
   3. данные избранного из Room (`repository.getFavoriteIds(): Flow<Set<String>>`) data layer
При изменении любого из этих источников список на экране автоматически пересчитывается и обновляется.

4. Операторы:
   - `combine`
   - `map`
   - `debounce`
   - `distinctUntilChanged`
   - `flatMapLatest`
