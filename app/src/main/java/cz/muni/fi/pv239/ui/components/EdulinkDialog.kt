package cz.muni.fi.pv239.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import cz.muni.fi.pv239.R

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EdulinkErrorDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    title: String,
    resourceId: Int,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(stringResource(resourceId)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.general_ok))
            }
        },
        containerColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EdulinkDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    title: String,
    resourceId: Int,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(stringResource(resourceId)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.general_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.general_cancel))
            }
        },
        containerColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    )
}