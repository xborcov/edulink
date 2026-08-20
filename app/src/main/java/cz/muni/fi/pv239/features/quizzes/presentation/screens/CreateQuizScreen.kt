package cz.muni.fi.pv239.features.quizzes.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
import cz.muni.fi.pv239.features.quizzes.presentation.components.CategoryPickerDialog
import cz.muni.fi.pv239.features.quizzes.presentation.viewmodel.QuizViewModel
import cz.muni.fi.pv239.ui.components.EduLinkTopBarScreen
import cz.muni.fi.pv239.ui.theme.Blue500
import cz.muni.fi.pv239.ui.theme.Blue700
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun CreateQuizScreen(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onQuizSaved: () -> Unit,
    onMenuClick: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val activeQuiz by viewModel.activeQuiz.collectAsState()
    val availableCategories by viewModel.categories.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf(QuizDifficulty.EASY) }
    var questions by remember { mutableStateOf(listOf(DraftQuestion())) }

    LaunchedEffect(activeQuiz) {
        activeQuiz?.let { quiz ->
            title = quiz.title
            description = quiz.description
            categoryId = quiz.category
            difficulty = QuizDifficulty.fromString(quiz.difficulty)
            questions = quiz.questions.map { with(viewModel) { it.toDraftModel() } }
        }
    }

    var showSummary by remember { mutableStateOf(false) }

    if (showSummary) {
        val categoryName = availableCategories.find { it.id == categoryId }?.name ?: categoryId
        QuizSummaryScreen(
            contentPadding = contentPadding,
            title = title,
            description = description,
            category = categoryName,
            difficulty = difficulty,
            questions = questions,
            onEditClick = { showSummary = false },
            onConfirmClick = {
                viewModel.saveQuiz(
                    id = activeQuiz?.id,
                    title = title,
                    description = description,
                    category = categoryId,
                    difficulty = difficulty.name,
                    draftQuestions = questions,
                    onSuccess = onQuizSaved
                )
            },
            onMenuClick = onMenuClick
        )
    } else {
        EduLinkTopBarScreen(
            contentPadding = contentPadding,
            backgroundColor = White,
            showDivider = true,
            onMenuClick = onMenuClick
        ) { bodyPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = bodyPadding,
                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
                        }
                        Text(
                            text = if (activeQuiz == null) stringResource(R.string.quiz_create_title) else stringResource(
                                R.string.quizzes_edit_title
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                    }
                }

                item {
                    QuizBasicInfoSection(
                        title = title,
                        onTitleChange = { title = it },
                        description = description,
                        onDescriptionChange = { description = it },
                        category = categoryId,
                        onCategoryChange = { categoryId = it },
                        difficulty = difficulty,
                        onDifficultyChange = { difficulty = it },
                        categories = availableCategories,
                        onCreateCategory = { name ->
                            viewModel.createCategory(name) { newId ->
                                categoryId = newId
                            }
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.quiz_create_questions_section),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )

                        TextButton(
                            onClick = { questions = questions + DraftQuestion() },
                            colors = ButtonDefaults.textButtonColors(contentColor = Purple500)
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.quiz_create_add_question))
                        }
                    }
                }

                itemsIndexed(questions) { index, question ->
                    QuestionEditCard(
                        index = index,
                        question = question,
                        onQuestionChange = { updated ->
                            questions = questions.toMutableList().apply { set(index, updated) }
                        },
                        onDelete = {
                            if (questions.size > 1) {
                                questions = questions.toMutableList().apply { removeAt(index) }
                            }
                        })
                }

                item {
                    Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
                    Button(
                        onClick = { showSummary = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        enabled = title.isNotBlank() && questions.all { it.isValid() }) {
                        Text(
                            text = stringResource(R.string.quiz_create_save_button),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(EduLinkSpacing.large))
                }
            }
        }
    }
}
