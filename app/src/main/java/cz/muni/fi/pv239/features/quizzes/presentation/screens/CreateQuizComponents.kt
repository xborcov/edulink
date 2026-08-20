package cz.muni.fi.pv239.features.quizzes.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
import cz.muni.fi.pv239.features.quizzes.presentation.components.CategoryPickerDialog
import cz.muni.fi.pv239.ui.theme.*

@Composable
fun QuizBasicInfoSection(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    difficulty: QuizDifficulty,
    onDifficultyChange: (QuizDifficulty) -> Unit,
    categories: List<QuizCategory>,
    onCreateCategory: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Cloud100)
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Text(
                text = stringResource(R.string.quiz_create_basic_info),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.quiz_create_name_label)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            CategorySelector(
                selectedCategory = category,
                onCategorySelected = onCategoryChange,
                categories = categories,
                onCreateCategory = onCreateCategory
            )

            DifficultySelector(
                selectedDifficulty = difficulty, 
                onDifficultySelected = onDifficultyChange
            )

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text(stringResource(R.string.quiz_create_desc_label)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )
        }
    }
}

@Composable
private fun CategorySelector(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    categories: List<QuizCategory>,
    onCreateCategory: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val selectedCategoryName =
        categories.find { it.id == selectedCategory }?.name ?: selectedCategory

    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
        Text(
            text = stringResource(R.string.quiz_create_category_label),
            style = MaterialTheme.typography.labelLarge,
            color = Slate500
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedCategoryName,
                onValueChange = { },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.ArrowDropDown,
                        contentDescription = null
                    )
                }
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showPicker = true }
            )
        }
    }

    if (showPicker) {
        CategoryPickerDialog(
            categories = categories,
            selectedCategoryIds = setOf(selectedCategory),
            onCategoryToggle = {
                onCategorySelected(it)
                showPicker = false
            },
            onDismiss = { showPicker = false },
            onCreateCategory = { name ->
                onCreateCategory(name)
                showPicker = false
            }
        )
    }
}

@Composable
private fun DifficultySelector(
    selectedDifficulty: QuizDifficulty, 
    onDifficultySelected: (QuizDifficulty) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
        Text(
            text = stringResource(R.string.quiz_create_difficulty_label),
            style = MaterialTheme.typography.labelLarge,
            color = Slate500
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            QuizDifficulty.entries.forEach { difficulty ->
                FilterChip(
                    selected = selectedDifficulty == difficulty,
                    onClick = { onDifficultySelected(difficulty) },
                    label = { Text(stringResource(difficulty.labelResId)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Purple500, selectedLabelColor = White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedDifficulty == difficulty,
                        borderColor = Cloud100,
                        selectedBorderColor = Purple500
                    )
                )
            }
        }
    }
}

@Composable
fun QuestionEditCard(
    index: Int,
    question: DraftQuestion,
    onQuestionChange: (DraftQuestion) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Cloud100)
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.quiz_create_question_label, index + 1),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = Slate500)
                }
            }

            OutlinedTextField(
                value = question.text,
                onValueChange = { onQuestionChange(question.copy(text = it)) },
                label = { Text(stringResource(R.string.quiz_create_question_text_label)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            question.options.forEachIndexed { optIndex, option ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RadioButton(
                        selected = question.correctAnswerIndex == optIndex,
                        onClick = { onQuestionChange(question.copy(correctAnswerIndex = optIndex)) },
                        colors = RadioButtonDefaults.colors(selectedColor = Purple500)
                    )
                    OutlinedTextField(
                        value = option,
                        onValueChange = { newVal ->
                            val newOptions =
                                question.options.toMutableList().apply { set(optIndex, newVal) }
                            onQuestionChange(question.copy(options = newOptions))
                        },
                        label = {
                            Text(
                                stringResource(
                                    R.string.quiz_create_option_label, optIndex + 1
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = if (optIndex == question.options.size - 1) {
                                if (question.options.size < 6) ImeAction.Done else ImeAction.Next
                            } else {
                                ImeAction.Next
                            }
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (question.options.size < 6 && option.isNotBlank()) {
                                    val newOptions = question.options + ""
                                    onQuestionChange(question.copy(options = newOptions))
                                }
                            }
                        )
                    )
                    if (question.options.size > 2) {
                        IconButton(onClick = {
                            val newOptions =
                                question.options.toMutableList().apply { removeAt(optIndex) }
                            val newCorrectIndex = when {
                                question.correctAnswerIndex == optIndex -> 0
                                question.correctAnswerIndex > optIndex -> question.correctAnswerIndex - 1
                                else -> question.correctAnswerIndex
                            }
                            onQuestionChange(
                                question.copy(
                                    options = newOptions,
                                    correctAnswerIndex = newCorrectIndex
                                )
                            )
                        }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = Slate500,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (question.options.size < 6) {
                TextButton(
                    onClick = {
                        val newOptions = question.options + ""
                        onQuestionChange(question.copy(options = newOptions))
                    },
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.textButtonColors(contentColor = Purple500)
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.quiz_create_add_option))
                }
            }
        }
    }
}

data class DraftQuestion(
    val text: String = "",
    val options: List<String> = listOf("", ""),
    val correctAnswerIndex: Int = 0
) {
    fun isValid() = text.isNotBlank() && options.size >= 2 && options.all { it.isNotBlank() }
}
