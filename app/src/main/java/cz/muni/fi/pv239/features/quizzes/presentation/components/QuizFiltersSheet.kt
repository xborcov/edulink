package cz.muni.fi.pv239.features.quizzes.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
import cz.muni.fi.pv239.ui.components.EduLinkFilterGroup
import cz.muni.fi.pv239.ui.components.EduLinkFilterGroupContent
import cz.muni.fi.pv239.ui.components.EduLinkFilterOption
import cz.muni.fi.pv239.ui.components.EduLinkFilterSheet
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate900

@Composable
fun QuizFilterSheet(
    categories: List<QuizCategory>,
    selectedDifficulty: QuizDifficulty?,
    selectedCategoryIds: Set<String>,
    onDifficultySelect: (QuizDifficulty?) -> Unit,
    onCategoryToggle: (String) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val difficultyGroup = EduLinkFilterGroup(
        id = "difficulty",
        title = stringResource(R.string.quizzes_filter_difficulty),
        options = QuizDifficulty.entries.map {
            EduLinkFilterOption(it.name, stringResource(it.labelResId))
        }
    )

    EduLinkFilterSheet(
        title = stringResource(R.string.quizzes_filter_title),
        applyText = stringResource(R.string.common_apply),
        clearText = stringResource(R.string.common_clear),
        hasSelection = selectedDifficulty != null || selectedCategoryIds.isNotEmpty(),
        onClearClick = {
            onClearFilters()
            onDismiss()
        },
        onApplyClick = onDismiss,
        onDismissRequest = onDismiss,
        closeContentDescription = stringResource(R.string.common_close)
    ) {
        EduLinkFilterGroupContent(
            group = difficultyGroup,
            selectedOptionIds = setOfNotNull(selectedDifficulty?.name),
            onOptionClick = { optionId: String ->
                val newDifficulty = QuizDifficulty.valueOf(optionId)
                if (selectedDifficulty == newDifficulty) {
                    onDifficultySelect(null)
                } else {
                    onDifficultySelect(newDifficulty)
                }
            }
        )

        CategoryFilterPicker(
            categories = categories,
            selectedCategoryIds = selectedCategoryIds,
            onCategoryToggle = onCategoryToggle,
            onClearCategories = {
            }
        )
    }
}

@Composable
private fun CategoryFilterPicker(
    categories: List<QuizCategory>,
    selectedCategoryIds: Set<String>,
    onCategoryToggle: (String) -> Unit,
    onClearCategories: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedCategoryName = if (selectedCategoryIds.isEmpty()) {
        stringResource(R.string.quizzes_filter_all)
    } else if (selectedCategoryIds.size == 1) {
        categories.find { it.id == selectedCategoryIds.first() }?.name ?: ""
    } else {
        "${selectedCategoryIds.size}"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
    ) {
        Text(
            text = stringResource(R.string.quiz_create_category_label).split("(")[0].trim(),
            style = MaterialTheme.typography.titleMedium,
            color = Slate900
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedCategoryName,
                onValueChange = { },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = {
                    Icon(Icons.Outlined.Category, contentDescription = null, tint = Slate500)
                },
                trailingIcon = {
                    Icon(Icons.Outlined.ArrowDropDown, contentDescription = null, tint = Slate500)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Cloud200,
                    unfocusedBorderColor = Cloud200
                )
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showDialog = true }
            )
        }
    }

    if (showDialog) {
        CategoryPickerDialog(
            categories = categories,
            selectedCategoryIds = selectedCategoryIds,
            onCategoryToggle = onCategoryToggle,
            onClearCategories = onClearCategories,
            onDismiss = { showDialog = false }
        )
    }
}
