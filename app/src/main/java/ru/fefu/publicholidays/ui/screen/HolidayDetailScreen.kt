package ru.fefu.publicholidays.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.fefu.publicholidays.ui.state.HolidayDetailUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayDetailScreen(
    state: HolidayDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали праздника") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    titleContentColor = MaterialTheme.colorScheme.onSecondary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                is HolidayDetailUiState.Loading -> {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }

                is HolidayDetailUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ошибка: ${state.message}")
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onRetry) {
                            Text("Перезагрузить")
                        }
                    }
                }

                is HolidayDetailUiState.NotFound -> {
                    Text("Праздник не найден")
                }

                is HolidayDetailUiState.Success -> {
                    val h = state.holiday
                    val scopeText = if (h.global) {
                        "Отмечается по всей стране"
                    } else {
                        "Региональный праздник"
                    }

                    val dateTypeText = if (h.fixed) {
                        "Фиксированная дата"
                    } else {
                        "Плавающая дата"
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = h.name,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(Modifier.height(8.dp))

                        Text("Местное название: ${h.localName}")
                        Text(
                            text = "Дата: ${h.date}",
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(scopeText, style = MaterialTheme.typography.bodyMedium)
                        Text(dateTypeText, style = MaterialTheme.typography.bodyMedium)

                        Spacer(Modifier.height(8.dp))

                        Text("Страна: ${h.countryCode}")
                    }
                }
            }
        }
    }
}