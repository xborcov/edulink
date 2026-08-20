package cz.muni.fi.pv239.features.tutoring.presentation.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.theme.Indigo600
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.White
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Calendar


@Composable
fun TimePickerFieldToModal(
    title: String,
    selectedTime: Pair<Int, Int>?,
    onTimeSelected: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: @Composable (() -> Unit)? = null
) {
    var showModal by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = selectedTime?.let { "%02d:%02d".format(it.first, it.second) } ?: "",
        onValueChange = { },
        label = { Text(title) },
        placeholder = { Text(stringResource(R.string.tutoring_time_label)) },
        trailingIcon = {
            Icon(Icons.Default.AccessTime, contentDescription = stringResource(R.string.tutoring_select_time))
        },
        isError = isError,
        supportingText = supportingText,
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(selectedTime) {
                awaitEachGesture {
                    // Modifier.clickable doesn't work for text fields, so we use Modifier.pointerInput
                    // in the Initial pass to observe events before the text field consumes them
                    // in the Main pass.
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (upEvent != null) {
                        showModal = true
                    }
                }
            }
    )

    if (showModal) {
        TimePickerModal(
            selectedTime = selectedTime,
            onTimeSelected = onTimeSelected,
            onDismiss = { showModal = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerModal(
    selectedTime: Pair<Int, Int>?,
    onTimeSelected: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val calendar = Calendar.getInstance()
    val time = selectedTime ?: (calendar.get(Calendar.HOUR_OF_DAY) to calendar.get(Calendar.MINUTE))
    val timePickerState = rememberTimePickerState(
        initialHour = time.first,
        initialMinute = time.second
    )

    TimePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onTimeSelected(timePickerState.hour, timePickerState.minute)
                onDismiss()
            }) {
                Text(stringResource(R.string.general_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.general_cancel))
            }
        },
        title = { Text(stringResource(R.string.tutoring_select_time)) }
    ) {
        TimePicker(
            state = timePickerState,
            colors = TimePickerDefaults.colors().copy(
                containerColor = White,
                clockDialColor = Purple500.copy(alpha = 0.05f),
                timeSelectorSelectedContainerColor = Purple500.copy(alpha = 0.05f),
                timeSelectorUnselectedContainerColor = Indigo600.copy(alpha = 0.1f)
            )
        )
    }
}