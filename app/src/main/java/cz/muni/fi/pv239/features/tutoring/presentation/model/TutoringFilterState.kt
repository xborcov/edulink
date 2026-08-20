package cz.muni.fi.pv239.features.tutoring.presentation.model

import java.time.LocalDate

data class TutoringFilterState (
    val course: String? = null,
    val place: String? = null,
    val dateFrom: LocalDate? = null,
    val dateTo: LocalDate? = null,
    val isOnline: Boolean = false,
) {
    fun activeCount() : Int {
        var count = 0
        if (!course.isNullOrBlank()) count++
        if (!place.isNullOrBlank()) count++
        if (dateFrom != null) count++
        if (dateTo != null) count++
        if (isOnline) count++

        return count
    }
}