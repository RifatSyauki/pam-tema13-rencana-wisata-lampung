package org.pam_tema13_rencana_wisata_lampung.project

enum class PlanValidationError {
    TITLE_REQUIRED,
    DATE_INVALID,
    DESTINATION_REQUIRED,
}

object PlanValidation {
    fun validate(title: String, date: String, destinationExists: Boolean): PlanValidationError? {
        if (title.isBlank()) return PlanValidationError.TITLE_REQUIRED
        if (!isValidDate(date)) return PlanValidationError.DATE_INVALID
        if (!destinationExists) return PlanValidationError.DESTINATION_REQUIRED
        return null
    }

    fun isValidDate(value: String): Boolean {
        if (!value.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) return false
        val (year, month, day) = value.split('-').map(String::toInt)
        if (month !in 1..12) return false
        val leapYear = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
        val daysInMonth = when (month) {
            2 -> if (leapYear) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
        return day in 1..daysInMonth
    }
}
