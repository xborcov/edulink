package cz.muni.fi.pv239.features.profile.presentation.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.core.firebase.awaitResult
import cz.muni.fi.pv239.ui.components.EduLinkPasswordField
import cz.muni.fi.pv239.ui.components.rememberEduLinkSubmissionState
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@Composable
fun ReAuthDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val submissionState = rememberEduLinkSubmissionState()

    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val focusManager = LocalFocusManager.current

    val unknownError = stringResource(R.string.auth_error_unknown)
    val networkError = stringResource(R.string.auth_error_network)
    val invalidCredentialsError = stringResource(R.string.auth_error_invalid_credentials)
    val isFormEnabled = !submissionState.isSubmitting

    val handleReAuth: () -> Unit = {
        if (password.isNotEmpty() && user != null) {
            error = null
            submissionState.submit(action = "reauth") {
                try {
                    val credential = EmailAuthProvider.getCredential(user.email ?: "", password)
                    user.reauthenticate(credential).awaitResult()
                    onSuccess()
                } catch (exception: Exception) {
                    error = when (exception) {
                        is FirebaseAuthInvalidCredentialsException -> invalidCredentialsError
                        is FirebaseNetworkException -> networkError
                        else -> exception.localizedMessage ?: unknownError
                    }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = if (submissionState.isSubmitting) ({}) else onDismiss,
        title = { Text(stringResource(R.string.settings_reauth_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
                Text(stringResource(R.string.settings_reauth_description))
                EduLinkPasswordField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    label = { Text(stringResource(R.string.auth_password_label)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentType = ContentType.Password },
                    singleLine = true,
                    enabled = isFormEnabled,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            handleReAuth()
                        }
                    )
                )
                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = handleReAuth,
                enabled = isFormEnabled && password.isNotEmpty()
            ) {
                if (submissionState.isSubmitting("reauth")) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.settings_reauth_button))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = isFormEnabled
            ) {
                Text(stringResource(R.string.settings_cancel_button))
            }
        }
    )
}
