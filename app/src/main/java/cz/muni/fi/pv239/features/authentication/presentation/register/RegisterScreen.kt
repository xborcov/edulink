package cz.muni.fi.pv239.features.authentication.presentation.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.core.firebase.awaitResult
import cz.muni.fi.pv239.ui.components.EduLinkPasswordField
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.EduLinkTopBarScreen
import cz.muni.fi.pv239.ui.components.rememberEduLinkSubmissionState
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.EduLinkTheme

@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onMenuClick: () -> Unit = {},
) {
    val auth = remember {
        FirebaseAuth.getInstance().apply {
            useAppLanguage()
            firebaseAuthSettings.forceRecaptchaFlowForTesting(true) // TEMPORARY
        }
    }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val submissionState = rememberEduLinkSubmissionState()
    val isFormEnabled = !submissionState.isSubmitting

    val weakPasswordError = stringResource(R.string.auth_error_weak_password)
    val passwordMismatchError = stringResource(R.string.auth_password_mismatch_error)
    val invalidEmailError = stringResource(R.string.auth_error_invalid_email)
    val userCollisionError = stringResource(R.string.auth_error_user_collision)
    val unknownError = stringResource(R.string.auth_error_unknown)

    EduLinkTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        horizontalPadding = EduLinkSpacing.large,
        onMenuClick = onMenuClick
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(EduLinkSpacing.xxxLarge))

            Text(
                text = stringResource(R.string.auth_register_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.large))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    error = null
                },
                label = { Text(stringResource(R.string.auth_name_label)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.medium))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    error = null
                },
                label = { Text(stringResource(R.string.auth_email_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentType = ContentType.NewUsername + ContentType.EmailAddress
                    },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.medium))

            EduLinkPasswordField(
                value = password,
                onValueChange = {
                    password = it
                    error = null
                },
                label = { Text(stringResource(R.string.auth_password_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentType = ContentType.NewPassword },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.medium))

            EduLinkPasswordField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    error = null
                },
                label = { Text(stringResource(R.string.auth_confirm_password_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentType = ContentType.NewPassword },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = isFormEnabled
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.large))

            EduLinkPrimaryButton(
                text = stringResource(R.string.auth_register_button),
                enabled = name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && confirmPassword.isNotBlank(),
                isLoading = submissionState.isSubmitting,
                onClick = {
                    error = null
                    if (password != confirmPassword) {
                        error = passwordMismatchError
                        return@EduLinkPrimaryButton
                    }

                    submissionState.submit {
                        try {
                            val result = auth.createUserWithEmailAndPassword(email, password).awaitResult()
                            result.user?.updateProfile(userProfileChangeRequest {
                                displayName = name
                            })?.awaitResult()
                            onRegisterSuccess()
                        } catch (exception: Exception) {
                            error = when (exception) {
                                is FirebaseAuthWeakPasswordException -> weakPasswordError
                                is FirebaseAuthInvalidCredentialsException -> invalidEmailError
                                is FirebaseAuthUserCollisionException -> userCollisionError
                                else -> unknownError
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.medium))

            TextButton(
                onClick = onNavigateToLogin,
                enabled = isFormEnabled
            ) {
                Text(stringResource(R.string.auth_has_account))
            }

            error?.let {
                Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    EduLinkTheme {
        RegisterScreen(
            contentPadding = PaddingValues(),
            onRegisterSuccess = {},
            onNavigateToLogin = {}
        )
    }
}
