package cz.muni.fi.pv239.features.tutoring.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringFilterState
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringUiState
import cz.muni.fi.pv239.features.tutoring.presentation.utils.toEpochMillis
import cz.muni.fi.pv239.features.tutoring.presentation.utils.toLocalDate
import cz.muni.fi.pv239.ui.components.EduLinkFilterSheet
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Slate900

@Composable
fun TutoringFilterSheet(
    uiState: TutoringUiState,
    onApplyFilters: (TutoringFilterState) -> Unit,
    onDismiss: () -> Unit
) {
    var course by remember { mutableStateOf(uiState.filters.course ?: "") }
    var place by remember { mutableStateOf(uiState.filters.place ?: "") }
    var isOnline by remember { mutableStateOf(uiState.filters.isOnline) }
    var dateFromMillis by remember { mutableStateOf(uiState.filters.dateFrom?.toEpochMillis()) }
    var dateToMillis by remember { mutableStateOf(uiState.filters.dateTo?.toEpochMillis()) }

    val hasSelection = course.isNotEmpty() || place.isNotEmpty() || isOnline || dateFromMillis != null || dateToMillis != null

    EduLinkFilterSheet(
        title = stringResource(R.string.tutoring_filtering_title),
        applyText = stringResource(R.string.filters_apply),
        clearText = stringResource(R.string.filters_clear),
        hasSelection = hasSelection,
        closeContentDescription = stringResource(R.string.general_close),
        onClearClick = {
            course = ""
            place = ""
            isOnline = false
            dateFromMillis = null
            dateToMillis = null
        },
        onApplyClick = {
            onApplyFilters(
                TutoringFilterState(
                    course = course.takeIf { it.isNotBlank() }?.trimEnd(),
                    place = place.takeIf { it.isNotBlank() }?.trimEnd(),
                    isOnline = isOnline,
                    dateFrom = dateFromMillis?.toLocalDate(),
                    dateTo = dateToMillis?.toLocalDate()
                )
            )
            onDismiss()
        },
        onDismissRequest = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.large)) {
            OutlinedTextField(
                value = course,
                onValueChange = { course = it },
                label = { Text(stringResource(R.string.tutoring_course_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = place,
                        onValueChange = { place = it },
                        label = { Text(stringResource(R.string.tutoring_place_label)) },
                        modifier = Modifier.weight(1f),
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isOnline,
                            onCheckedChange = { isOnline = it }
                        )
                        Text(
                            stringResource(R.string.tutoring_online_label),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
                Text(
                    text = stringResource(R.string.tutoring_filtering_date_range_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate900
                )

                Row(horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
                    DatePickerFieldToModal(
                        selectedDate = dateFromMillis,
                        onDateSelected = { dateFromMillis = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.tutoring_date_from_label)) }
                    )
                    DatePickerFieldToModal(
                        selectedDate = dateToMillis,
                        onDateSelected = { dateToMillis = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.tutoring_date_to_label)) }
                    )
                }
            }
        }
    }
}

