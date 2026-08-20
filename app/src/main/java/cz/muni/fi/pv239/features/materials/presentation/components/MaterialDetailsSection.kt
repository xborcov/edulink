package cz.muni.fi.pv239.features.materials.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialDetailsSection(
    title: String,
    onTitleChange: (String) -> Unit,
    titleError: String?,
    course: String,
    onCourseChange: (String) -> Unit,
    courseError: String?,
    category: String?,
    onCategoryChange: (String) -> Unit,
    categoryError: String?,
    categories: List<String>,
    description: String,
    onDescriptionChange: (String) -> Unit,
    uploaderFaculty: String,
    onUploaderFacultyChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var isCategoryExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Text(
                text = stringResource(R.string.materials_create_details_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.materials_create_name_label)) },
                enabled = enabled,
                isError = titleError != null,
                supportingText = titleError?.let { { Text(it) } }
            )

            OutlinedTextField(
                value = course,
                onValueChange = onCourseChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.materials_create_course_label)) },
                enabled = enabled,
                isError = courseError != null,
                supportingText = courseError?.let { { Text(it) } }
            )

            OutlinedTextField(
                value = uploaderFaculty,
                onValueChange = onUploaderFacultyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.materials_create_school_label)) },
                placeholder = { Text(stringResource(R.string.materials_create_school_placeholder)) },
                enabled = enabled
            )

            ExposedDropdownMenuBox(
                expanded = isCategoryExpanded,
                onExpandedChange = {
                    if (enabled) {
                        isCategoryExpanded = !isCategoryExpanded
                    }
                }
            ) {
                OutlinedTextField(
                    value = category.orEmpty(),
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = enabled
                        ),
                    readOnly = true,
                    enabled = enabled,
                    isError = categoryError != null,
                    label = { Text(stringResource(R.string.materials_create_category_label)) },
                    supportingText = categoryError?.let { { Text(it) } },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryExpanded)
                    }
                )

                ExposedDropdownMenu(
                    expanded = isCategoryExpanded,
                    onDismissRequest = { isCategoryExpanded = false }
                ) {
                    categories.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                onCategoryChange(item)
                                isCategoryExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.materials_create_desc_label)) },
                enabled = enabled,
                minLines = 4
            )
        }
    }
}
