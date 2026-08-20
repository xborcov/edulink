package cz.muni.fi.pv239.features.tutoring.presentation.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringFormState
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TutoringFormValidator @Inject constructor() {

    fun validate(form: TutoringFormState): TutoringFormErrors {

        val nowDate = LocalDate.now()
        val nowTimeMinutes = LocalTime.now().let {
            toMinutes(it.hour to it.minute)
        }

        val date = form.dateMillis?.let {
            Instant.ofEpochMilli(it)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        }

        return TutoringFormErrors(
            courseError = if (form.course.isBlank()) {
                TutoringValidationError.CourseRequired
            } else null,

            descriptionError = if (form.description.length < 10) {
                TutoringValidationError.DescriptionTooShort
            } else null,

            placeError = if (!form.isOnline && form.place.isBlank()) {
                TutoringValidationError.PlaceRequired
            } else null,

            dateError = when {
                form.dateMillis == null ->
                    TutoringValidationError.DateMissing

                date?.isBefore(nowDate) == true ->
                    TutoringValidationError.InvalidDate

                else -> null
            },

            timeError = when {
                form.timeFrom == null || form.timeTo == null ->
                    TutoringValidationError.TimeMissing

                toMinutes(form.timeFrom) >= toMinutes(form.timeTo) ->
                    TutoringValidationError.InvalidTimeRange

                date?.isEqual(nowDate) == true &&
                        toMinutes(form.timeFrom) <= nowTimeMinutes ->
                    TutoringValidationError.InvalidTimeRange

                else -> null
            }
        )
    }
    private fun toMinutes(time: Pair<Int, Int>): Int {
        return time.first * 60 + time.second
    }
}

data class TutoringFormErrors(
    val courseError: TutoringValidationError? = null,
    val descriptionError: TutoringValidationError? = null,
    val placeError: TutoringValidationError? = null,
    val dateError: TutoringValidationError? = null,
    val timeError: TutoringValidationError? = null
) {
    val isValid = listOf(
        courseError,
        descriptionError,
        placeError,
        dateError,
        timeError
    ).all { it == null }
}

sealed class TutoringValidationError {
    object CourseRequired : TutoringValidationError()
    object DescriptionTooShort : TutoringValidationError()
    object PlaceRequired : TutoringValidationError()
    object DateMissing : TutoringValidationError()
    object InvalidDate : TutoringValidationError()
    object TimeMissing : TutoringValidationError()
    object InvalidTimeRange : TutoringValidationError()
}

@Composable
fun TutoringValidationError.toMessage(): String {
    return when (this) {
        TutoringValidationError.CourseRequired ->
            stringResource(R.string.tutoring_error_course_required)

        TutoringValidationError.DescriptionTooShort ->
            stringResource(R.string.tutoring_error_description_short)

        TutoringValidationError.PlaceRequired ->
            stringResource(R.string.tutoring_error_place_required)

        TutoringValidationError.DateMissing ->
            stringResource(R.string.tutoring_error_date_missing)

        TutoringValidationError.InvalidDate ->
            stringResource(R.string.tutoring_error_date_invalid)

        TutoringValidationError.TimeMissing ->
            stringResource(R.string.tutoring_error_time_missing)

        TutoringValidationError.InvalidTimeRange ->
            stringResource(R.string.tutoring_error_time_invalid)
    }
}