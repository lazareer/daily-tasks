package com.lazareer.ai.dailytasks.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lazareer.ai.dailytasks.ktx.lengthOfMonth
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

@Composable
fun DatePickerRow(
    label: String,
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit
) {
    val currentYear = Clock.System.todayIn(TimeZone.currentSystemDefault()).year
    val years = (currentYear - 2..currentYear + 2).toList() // or another range
    val months = (1..12).toList()
    val days = (1..date.lengthOfMonth()).toList()

    var expandedYear by remember { mutableStateOf(false) }
    var expandedMonth by remember { mutableStateOf(false) }
    var expandedDay by remember { mutableStateOf(false) }

    var selectedYear by remember { mutableStateOf(date.year) }
    var selectedMonth by remember { mutableStateOf(date.monthNumber) }
    var selectedDay by remember { mutableStateOf(date.dayOfMonth) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label)
        Spacer(Modifier.width(8.dp))
        // Year
        Box { /* DropDownMenu for year, updates selectedYear */ }
        // Month
        Box { /* DropDownMenu for month, updates selectedMonth */ }
        // Day
        Box { /* DropDownMenu for day, updates selectedDay */ }
    }

    // When any component changes, update LocalDate
    onDateChange(LocalDate(selectedYear, selectedMonth, selectedDay))
}
