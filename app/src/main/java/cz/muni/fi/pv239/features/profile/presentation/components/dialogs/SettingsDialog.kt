package cz.muni.fi.pv239.features.profile.presentation.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.core.firebase.awaitResult
import cz.muni.fi.pv239.ui.components.EduLinkPasswordField
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.rememberEduLinkSubmissionState
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@Composable
fun SettingsDialog(
    onDismissRequest: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val focusManager = LocalFocusManager.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }
    val submissionState = rememberEduLinkSubmissionState()

    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showReAuthDialog by remember { mutableStateOf(false) }
    var onReAuthSuccess by remember { mutableStateOf<(() -> Unit)?>(null) }

    val unknownError = stringResource(R.string.auth_error_unknown)
    val weakPasswordError = stringResource(R.string.auth_error_weak_password)
    val passwordMismatchError = stringResource(R.string.auth_error_passwords_dont_match)
    val invalidEmailError = stringResource(R.string.auth_error_invalid_email)
    val networkError = stringResource(R.string.auth_error_network)
    val successMessage = stringResource(R.string.settings_update_success)
    val emptyFieldsError = stringResource(R.string.settings_error_empty_fields)
    val isFormEnabled = !submissionState.isSubmitting

    fun requiresRecentLogin(exception: Exception?): Boolean {
        return exception is FirebaseAuthRecentLoginRequiredException ||
            (exception as? FirebaseAuthException)?.errorCode == "ERROR_REQUIRES_RECENT_LOGIN"
    }

    fun resolveErrorMessage(exception: Exception?): String {
        return when (exception) {
            is FirebaseAuthWeakPasswordException -> weakPasswordError
            is FirebaseAuthInvalidCredentialsException -> invalidEmailError
            is FirebaseNetworkException -> networkError
            else -> exception?.localizedMessage ?: unknownError
        }
    }

    fun handleSave() {
        error = null
        success = null

        when {
            email.isEmpty() && password.isEmpty() -> {
                error = emptyFieldsError
            }
            password.isNotEmpty() && password != confirmPassword -> {
                error = passwordMismatchError
            }
            else -> {
                val currentUser = user ?: return
                submissionState.submit(action = "save") {
                    try {
                        val tasks = mutableListOf<Task<*>>()
                        if (email.isNotEmpty()) tasks.add(currentUser.verifyBeforeUpdateEmail(email))
                        if (password.isNotEmpty()) tasks.add(currentUser.updatePassword(password))

                        val completedTasks = Tasks.whenAllComplete(tasks).awaitResult()
                        val failedTask = completedTasks.firstOrNull { !it.isSuccessful }

                        if (failedTask == null) {
                            success = successMessage
                            email = ""
                            password = ""
                            confirmPassword = ""
                            focusManager.clearFocus()
                        } else {
                            val exception = failedTask.exception
                            if (requiresRecentLogin(exception)) {
                                onReAuthSuccess = {
                                    error = null
                                    handleSave()
                                }
                                showReAuthDialog = true
                            } else {
                                error = resolveErrorMessage(exception)
                            }
                        }
                    } catch (exception: Exception) {
                        error = resolveErrorMessage(exception)
                    }
                }
            }
        }
    }

    fun handleDelete() {
        val currentUser = user ?: return

        error = null
        success = null
        showDeleteConfirmation = false

        submissionState.submit(action = "delete") {
            try {
                currentUser.delete().awaitResult()
                onDismissRequest()
                auth.signOut()
            } catch (exception: Exception) {
                if (requiresRecentLogin(exception)) {
                    onReAuthSuccess = { handleDelete() }
                    showReAuthDialog = true
                } else {
                    error = resolveErrorMessage(exception)
                }
            }
        }
    }

    Dialog(onDismissRequest = if (submissionState.isSubmitting) ({}) else onDismissRequest) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(EduLinkSpacing.large)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                SettingsEmailSection(
                    email = email,
                    onEmailChange = {
                        email = it
                        error = null
                        success = null
                    },
                    enabled = isFormEnabled,
                    focusManager = focusManager
                )

                HorizontalDivider()

                SettingsPasswordSection(
                    password = password,
                    onPasswordChange = {
                        password = it
                        error = null
                        success = null
                    },
                    confirmPassword = confirmPassword,
                    onConfirmPasswordChange = {
                        confirmPassword = it
                        error = null
                        success = null
                    },
                    enabled = isFormEnabled,
                    focusManager = focusManager,
                    onDone = { handleSave() }
                )

                if (error != null || success != null) {
                    Text(
                        text = error ?: success ?: "",
                        color = if (error != null) MaterialTheme.colorScheme.error else Color(0xFF4CAF50),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                SettingsActions(
                    isBusy = submissionState.isSubmitting,
                    isSaveLoading = submissionState.isSubmitting("save"),
                    isDeleteLoading = submissionState.isSubmitting("delete"),
                    onSave = { handleSave() },
                    onDeleteClick = { showDeleteConfirmation = true },
                    onCancel = onDismissRequest
                )
            }
        }
    }

    if (showDeleteConfirmation) {
        DeleteConfirmationDialog(
            onConfirm = { handleDelete() },
            onDismiss = { showDeleteConfirmation = false }
        )
    }

    if (showReAuthDialog) {
        ReAuthDialog(
            onDismiss = { showReAuthDialog = false },
            onSuccess = {
                showReAuthDialog = false
                onReAuthSuccess?.invoke()
            }
        )
    }
}

@Composable
private fun SettingsEmailSection(
    email: String,
    onEmailChange: (String) -> Unit,
    enabled: Boolean,
    focusManager: FocusManager
) {
    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
        Text(
            text = stringResource(R.string.settings_email_section),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(R.string.auth_email_label)) },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentType = ContentType.NewUsername + ContentType.EmailAddress
                },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            singleLine = true,
            enabled = enabled
        )
    }
}

@Composable
private fun SettingsPasswordSection(
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    enabled: Boolean,
    focusManager: FocusManager,
    onDone: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
        Text(
            text = stringResource(R.string.settings_password_section),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth()
        )
        EduLinkPasswordField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.auth_password_label)) },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentType = ContentType.NewPassword },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            singleLine = true,
            enabled = enabled
        )
        EduLinkPasswordField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text(stringResource(R.string.auth_confirm_password_label)) },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentType = ContentType.NewPassword },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            singleLine = true,
            enabled = enabled
        )
    }
}

@Composable
private fun SettingsActions(
    isBusy: Boolean,
    isSaveLoading: Boolean,
    isDeleteLoading: Boolean,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EduLinkPrimaryButton(
            text = stringResource(R.string.settings_save_button),
            onClick = onSave,
            enabled = !isBusy,
            isLoading = isSaveLoading
        )

        Button(
            onClick = onDeleteClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            shape = MaterialTheme.shapes.medium,
            enabled = !isBusy
        ) {
            if (isDeleteLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.settings_delete_account_button), color = Color.White)
            }
        }

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isBusy
        ) {
            Text(stringResource(R.string.settings_cancel_button))
        }
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_delete_account_button)) },
        text = { Text(stringResource(R.string.settings_delete_account_confirmation)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.settings_delete_confirm_button), color = Color.Red)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_cancel_button))
            }
        }
    )
}
