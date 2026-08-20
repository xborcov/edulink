package cz.muni.fi.pv239.features.quizzes.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.QuestionAnswer
import cz.muni.fi.pv239.features.quizzes.data.model.QuizAttempt
import cz.muni.fi.pv239.ui.components.EduLinkTopBarScreen
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Indigo600
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate700
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun QuizResultScreen(
    result: QuizAttempt,
    contentPadding: PaddingValues = PaddingValues(),
    onFinishClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    EduLinkTopBarScreen(
        contentPadding = contentPadding,
        backgroundColor = White,
        showDivider = true,
        onMenuClick = onMenuClick
    ) { bodyPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = bodyPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            item {
                Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
                ResultHeroSection(result)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
                ) {
                    ResultStatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.CheckCircle,
                        value = "${result.correctAnswers}/${result.totalQuestions}",
                        label = stringResource(R.string.quiz_result_correct),
                        color = Color(0xFF4CAF50)
                    )
                    ResultStatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Timer,
                        value = result.formattedTime,
                        label = stringResource(R.string.quiz_result_time),
                        color = Purple500
                    )
                }
            }

            if (result.answers.isNotEmpty()) {
                quizAnswersContent(result.answers)
            }

            item {
                Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
                Button(
                    onClick = onFinishClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quiz_result_back_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(EduLinkSpacing.large))
            }
        }
    }
}

private fun LazyListScope.quizAnswersContent(answers: List<QuestionAnswer>) {
    item {
        Text(
            text = stringResource(R.string.quiz_result_all_answers_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Slate900,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = EduLinkSpacing.medium)
        )
    }

    val (correct, incorrect) = answers.partition { it.isCorrect }

    if (incorrect.isNotEmpty()) {
        item {
            SectionHeader(
                stringResource(R.string.quiz_result_incorrect_section), Color.Red
            )
        }
        items(incorrect) { answer ->
            AnswerCard(answer)
        }
    }

    if (correct.isNotEmpty()) {
        item {
            SectionHeader(
                stringResource(R.string.quiz_result_correct_section), Color(0xFF4CAF50)
            )
        }
        items(correct) { answer ->
            AnswerCard(answer)
        }
    }
}

@Composable
private fun ResultHeroSection(result: QuizAttempt) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Purple500.copy(alpha = 0.1f), Indigo600.copy(alpha = 0.1f)
                            )
                        ), CircleShape
                    ), contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Purple500
                    )
                    Text(
                        text = "${result.scorePercentage}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = stringResource(R.string.quiz_result_score_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (result.scorePercentage >= 50) stringResource(R.string.quiz_result_success) else stringResource(
                    R.string.quiz_result_failure
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = result.quizTitle,
                style = MaterialTheme.typography.bodyLarge,
                color = Slate500
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = EduLinkSpacing.small, bottom = EduLinkSpacing.xSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Slate500
        )
    }
}

@Composable
private fun AnswerCard(answer: QuestionAnswer) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, if (answer.isCorrect) Color(0xFF4CAF50).copy(alpha = 0.3f) else Cloud100
        )
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = answer.questionText,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (answer.isCorrect) Icons.Outlined.CheckCircle else Icons.Outlined.Close,
                    contentDescription = null,
                    tint = if (answer.isCorrect) Color(0xFF4CAF50) else Color.Red,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (!answer.isCorrect) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(
                            R.string.quiz_result_your_answer, answer.selectedAnswer
                        ), style = MaterialTheme.typography.bodyMedium, color = Slate700
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (answer.isCorrect) stringResource(
                        R.string.quiz_result_correct_answer,
                        answer.selectedAnswer
                    )
                    else stringResource(R.string.quiz_result_correct_answer, answer.correctAnswer),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4CAF50)
                )
            }
        }
    }
}

@Composable
private fun ResultStatCard(
    modifier: Modifier = Modifier, icon: ImageVector, value: String, label: String, color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Cloud100.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = label, style = MaterialTheme.typography.bodySmall, color = Slate500
            )
        }
    }
}


