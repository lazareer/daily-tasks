package com.lazareer.ai.dailytasks.ktx

import kotlinx.datetime.LocalDate

fun LocalDate.lengthOfMonth(): Int =
    when (this.monthNumber) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(this.year)) 29 else 28
        else -> throw IllegalArgumentException("Invalid month: ${this.monthNumber}")
    }

private fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)