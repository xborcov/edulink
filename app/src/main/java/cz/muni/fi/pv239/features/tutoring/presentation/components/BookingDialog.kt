package cz.muni.fi.pv239.features.tutoring.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@Composable
fun BookingDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var message by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tutoring_reserve_tutoring)) },
        text = {
            Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
                Text(
                    text = stringResource(R.string.tutoring_message),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.tutoring_message_placeholder)) },
                    minLines = 3
                )
            }
            Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
        },
        containerColor = Color.White,
        confirmButton = {
            TextButton(onClick = { onConfirm(message) }) {
                Text(stringResource(R.string.tutoring_reserve))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.general_cancel))
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}