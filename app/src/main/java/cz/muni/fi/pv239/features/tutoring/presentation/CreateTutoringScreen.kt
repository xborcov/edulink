package cz.muni.fi.pv239.features.tutoring.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPost
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.features.tutoring.presentation.components.DatePickerFieldToModal
import cz.muni.fi.pv239.features.tutoring.presentation.components.PriceSlider
import cz.muni.fi.pv239.features.tutoring.presentation.components.TimePickerFieldToModal
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringFormState
import cz.muni.fi.pv239.features.tutoring.presentation.viewmodel.TutoringViewModel
import cz.muni.fi.pv239.features.tutoring.presentation.viewmodel.toMessage
import cz.muni.fi.pv239.ui.components.EduLinkLazyTopBarScreen
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.EdulinkDialog
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.EduLinkTheme
import cz.muni.fi.pv239.ui.theme.Indigo600
import cz.muni.fi.pv239.ui.theme.Slate500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTutoringScreen(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {},
    type: TutoringPostType = TutoringPostType.OFFER,
    viewModel: TutoringViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val post = uiState.selectedPost

    var formState by remember { mutableStateOf(TutoringFormState(type = type)) }

    LaunchedEffect(post) {
        post?.let { formState = TutoringPost.toFormState(it) }
    }

    val errors = uiState.formErrors

    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        EdulinkDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                viewModel.deletePost()
                showDeleteDialog = false
                onSuccess()
            },
            resourceId = R.string.tutoring_delete_confirmation,
            title = stringResource(R.string.general_confirm),
        )
    }

    EduLinkLazyTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        onMenuClick = onMenuClick
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)) {
                Text(
                    text = if (post != null) {
                        when (formState.type) {
                            TutoringPostType.OFFER -> stringResource(R.string.tutoring_edit_offer)
                            TutoringPostType.REQUEST -> stringResource(R.string.tutoring_edit_request)
                        }
                    } else {
                        when (formState.type) {
                            TutoringPostType.OFFER -> stringResource(R.string.tutoring_offering_tutoring)
                            TutoringPostType.REQUEST -> stringResource(R.string.tutoring_seeking_tutoring)
                        }
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = { formState = formState.copy(type = formState.type.toggle()) },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = when (formState.type) {
                            TutoringPostType.OFFER -> stringResource(R.string.tutoring_switch_to_request)
                            TutoringPostType.REQUEST -> stringResource(R.string.tutoring_switch_to_offer)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = Indigo600
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = formState.course,
                onValueChange = {
                    formState = formState.copy(course = it)
                    viewModel.updateFormErrors(formState)
                },
                label = { Text(stringResource(R.string.tutoring_course_label)) },
                modifier = Modifier.fillMaxWidth(),
                isError = errors.courseError != null,
                supportingText = { errors.courseError?.let { Text(it.toMessage()) } },
                singleLine = true,
            )
        }

        item {
            PriceSlider(
                priceValue = formState.price,
                onValueChange = { formState = formState.copy(price = it) },
                type = formState.type
            )
        }

        item {
            OutlinedTextField(
                value = formState.description,
                onValueChange = {
                    formState = formState.copy(description = it)
                    viewModel.updateFormErrors(formState)
                },
                label = { Text(stringResource(R.string.tutoring_desc_label)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                isError = errors.descriptionError != null,
                supportingText = { errors.descriptionError?.let { Text(it.toMessage()) } },
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = formState.place,
                        onValueChange = {
                            formState = formState.copy(place = it)
                            viewModel.updateFormErrors(formState)
                        },
                        label = { Text(stringResource(R.string.tutoring_place_label)) },
                        enabled = !formState.isOnline,
                        modifier = Modifier.weight(1f),
                        isError = errors.placeError != null,
                        supportingText = { errors.placeError?.let { Text(it.toMessage()) } },
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = formState.isOnline,
                            onCheckedChange = { formState = formState.copy(isOnline = it) }
                        )
                        Text(stringResource(R.string.tutoring_online_label), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            DatePickerFieldToModal(
                selectedDate = formState.dateMillis,
                onDateSelected = {
                    formState = formState.copy(dateMillis = it)
                    viewModel.updateFormErrors(formState)
                },
                isError = errors.dateError != null,
                supportingText = { errors.dateError?.let { Text(it.toMessage()) } },
            )
        }

        item {
            TimePickerFieldToModal(
                title = stringResource(R.string.tutoring_time_from_label),
                selectedTime = formState.timeFrom,
                onTimeSelected = {
                    h, m -> formState = formState.copy(timeFrom = h to m)
                    viewModel.updateFormErrors(formState)
                },
                isError = errors.timeError != null,
                supportingText = { errors.timeError?.let { Text(it.toMessage()) } },
            )
        }

        item {
            TimePickerFieldToModal(
                title = stringResource(R.string.tutoring_time_to_label),
                selectedTime = formState.timeTo,
                onTimeSelected = {
                    h, m -> formState = formState.copy(timeTo = h to m)
                    viewModel.updateFormErrors(formState)
                },
                isError = errors.timeError != null,
                supportingText = { errors.timeError?.let { Text(it.toMessage()) } },
            )
        }

        item {
            Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
            EduLinkPrimaryButton(
                text = if (post != null) stringResource(R.string.general_update) else stringResource(R.string.tutoring_create),
                onClick = {
                    viewModel.save(
                        formState,
                        onSuccess = onSuccess
                    )
                }
            )

            TextButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.general_cancel),
                    color = Slate500
                )
            }

            if (post != null) {
                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.general_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateTutoringScreenPreview() {
    EduLinkTheme {
        CreateTutoringScreen(
            contentPadding = PaddingValues(),
            onBackClick = {},
            onSuccess = {}
        )
    }
}
