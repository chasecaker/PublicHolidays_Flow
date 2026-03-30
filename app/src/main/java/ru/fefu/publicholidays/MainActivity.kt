package ru.fefu.publicholidays

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import ru.fefu.publicholidays.ui.navigation.HolidaysNavGraph
import ru.fefu.publicholidays.ui.theme.PublicHolidaysTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PublicHolidaysTheme {
                HolidaysNavGraph()
            }
        }
    }
}