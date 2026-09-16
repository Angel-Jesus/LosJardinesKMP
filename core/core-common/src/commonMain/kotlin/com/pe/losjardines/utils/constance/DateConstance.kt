package com.pe.losjardines.utils.constance

import com.pe.losjardines.utils.getDateNow

enum class MonthFilter(val number: Int, val displayName: String) {
    NONE(0, "Seleccionar mes"),
    JANUARY(1, "Enero"),
    FEBRUARY(2, "Febrero"),
    MARCH(3, "Marzo"),
    APRIL(4, "Abril"),
    MAY(5, "Mayo"),
    JUNE(6, "Junio"),
    JULY(7, "Julio"),
    AUGUST(8, "Agosto"),
    SEPTEMBER(9, "Septiembre"),
    OCTOBER(10, "Octubre"),
    NOVEMBER(11, "Noviembre"),
    DECEMBER(12, "Diciembre");

    companion object {
        fun fromNumber(number: Int): MonthFilter? = entries.find { it.number == number }
        fun fromDisplayName(name: String): MonthFilter? = entries.find { it.displayName == name }

        fun getMonthNow(): MonthFilter? {
            val dateNow = getDateNow()
            return fromNumber(dateNow.monthNumber)
        }

        fun getMonthsByYear(year: String): List<String> {
            val dateNow = getDateNow()
            val currentMonth = if(year.isBlank() || year == dateNow.year.toString()) dateNow.monthNumber else DECEMBER.number
            return entries.filter { it.number <= currentMonth && it.number != 0 }.map { it.displayName }

        }
    }
}