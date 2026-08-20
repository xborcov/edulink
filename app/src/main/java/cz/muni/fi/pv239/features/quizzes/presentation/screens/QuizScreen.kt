package cz.muni.fi.pv239.features.quizzes.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.QuestionAnswer
import cz.muni.fi.pv239.features.quizzes.data.model.QuizAttempt
import cz.muni.fi.pv239.features.quizzes.presentation.components.QuizOptionItem
import cz.muni.fi.pv239.features.quizzes.presentation.viewmodel.QuizViewModel
import cz.muni.fi.pv239.ui.components.EduLinkEmptyState
import cz.muni.fi.pv239.ui.components.EduLinkTopBarScreen
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate700
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(
    quizId: String,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onMenuClick: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val quiz by viewModel.activeQuiz.collectAsState()
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.errorMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(quizId) {
        viewModel.startQuiz(quizId)
        isLoading = false
    }

    if (isLoading) {
        return
    }

    val currentQuiz = quiz ?: return
    val questions = currentQuiz.questions

    if (questions.isEmpty()) {
        EduLinkEmptyState(
            title = stringResource(R.string.quizzes_empty_questions_title),
            description = stringResource(R.string.quizzes_empty_questions_desc),
            actionLabel = stringResource(R.string.general_back),
            onActionClick = onBackClick,
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var correctAnswersCount by remember { mutableIntStateOf(0) }
    var allAnswers by remember { mutableStateOf(listOf<QuestionAnswer>()) }
    var timeSpentSeconds by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    val currentQuestion = questions[currentQuestionIndex]

    LaunchedEffect(isFinished) {
        while (!isFinished) {
            delay(1000)
            timeSpentSeconds++
        }
    }

    if (isFinished) {
        val result = remember {
            QuizAttempt(
                quizId = quizId,
                quizTitle = currentQuiz.title,
                score = correctAnswersCount,
                maxScore = questions.size,
                scorePercentage = (correctAnswersCount * 100) / questions.size,
                timeSpentSeconds = timeSpentSeconds,
                answers = allAnswers
            )
        }

        LaunchedEffect(Unit) {
            viewModel.saveQuizResult(result)
        }

        QuizResultScreen(
            result = result,
            contentPadding = contentPadding,
            onFinishClick = onBackClick,
            onMenuClick = onMenuClick
        )
        return
    }

    EduLinkTopBarScreen(
        contentPadding = contentPadding,
        backgroundColor = White,
        showDivider = true,
        onMenuClick = onMenuClick
    ) { bodyPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bodyPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(EduLinkSpacing.medium),
                    verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
                ) {
                    QuizHeader(
                        currentQuestionIndex = currentQuestionIndex,
                        totalQuestions = questions.size
                    )

                    LinearProgressIndicator(
                        progress = { (currentQuestionIndex + 1).toFloat() / questions.size },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = Slate900,
                        trackColor = Cloud100,
                        strokeCap = StrokeCap.Round
                    )

                    Text(
                        text = currentQuestion.text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        modifier = Modifier.padding(vertical = EduLinkSpacing.small)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
                        currentQuestion.options.forEachIndexed { index, option ->
                            QuizOptionItem(
                                text = option,
                                isSelected = selectedOptionIndex == index,
                                onClick = { selectedOptionIndex = index }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(EduLinkSpacing.medium))

                    Button(
                        onClick = {
                            val isCorrect =
                                selectedOptionIndex == currentQuestion.correctAnswerIndex
                            if (isCorrect) {
                                correctAnswersCount++
                            }

                            selectedOptionIndex?.let { index ->
                                allAnswers = allAnswers + QuestionAnswer(
                                    questionText = currentQuestion.text,
                                    selectedAnswer = currentQuestion.options[index],
                                    correctAnswer = currentQuestion.options[currentQuestion.correctAnswerIndex],
                                    isCorrect = isCorrect
                                )
                            }

                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                                selectedOptionIndex = null
                            } else {
                                isFinished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                        shape = RoundedCornerShape(12.dp),
                        enabled = selectedOptionIndex != null
                    ) {
                        Text(
                            text = if (currentQuestionIndex < questions.size - 1) stringResource(R.string.quiz_next_button) else stringResource(
                                R.string.quiz_finish_button
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onBackClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Cloud100),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate900)
                    ) {
                        Text(
                            text = stringResource(R.string.quiz_exit_button),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizHeader(
    currentQuestionIndex: Int,
    totalQuestions: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = Slate900,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.quiz_question_progress,
                    currentQuestionIndex + 1,
                    totalQuestions
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = White,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Slate500
            )
            Text(
                text = "15:30",
                style = MaterialTheme.typography.bodySmall,
                color = Slate700
            )
        }
    }
}
