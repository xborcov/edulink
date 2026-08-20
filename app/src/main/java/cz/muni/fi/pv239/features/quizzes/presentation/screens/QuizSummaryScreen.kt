package cz.muni.fi.pv239.features.quizzes.presentation.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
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
fun QuizSummaryScreen(
    contentPadding: PaddingValues = PaddingValues(),
    title: String,
    description: String,
    category: String,
    difficulty: QuizDifficulty,
    questions: List<DraftQuestion>,
    onEditClick: () -> Unit,
    onConfirmClick: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            item {
                Text(
                    text = stringResource(R.string.quiz_summary_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
            }

            item {
                SummaryCard(title, category, difficulty, description, questions.size)
            }

            item {
                Text(
                    text = stringResource(R.string.quiz_summary_questions_preview),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
            }

            itemsIndexed(questions) { index, question ->
                QuestionPreviewCard(index, question)
            }

            item {
                Spacer(modifier = Modifier.height(EduLinkSpacing.medium))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                ) {
                    OutlinedButton(
                        onClick = onEditClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate900)
                    ) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.quiz_summary_edit_button),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                    }

                    Button(
                        onClick = onConfirmClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.quiz_create_confirm_button),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(EduLinkSpacing.large))
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    category: String,
    difficulty: QuizDifficulty,
    description: String,
    count: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Cloud100)
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Row(horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelLarge,
                    color = Purple500,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelLarge,
                    color = Slate500
                )
                Text(
                    text = stringResource(difficulty.labelResId),
                    style = MaterialTheme.typography.labelLarge,
                    color = Slate700,
                    fontWeight = FontWeight.Medium
                )
            }
            if (description.isNotBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500
                )
            }
            Text(
                text = stringResource(R.string.quiz_summary_question_count, count),
                style = MaterialTheme.typography.bodySmall,
                color = Slate500
            )
        }
    }
}

@Composable
private fun QuestionPreviewCard(index: Int, question: DraftQuestion) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Cloud100.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            Text(
                text = "${index + 1}. ${question.text}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            question.options.forEachIndexed { optIndex, option ->
                val isCorrect = optIndex == question.correctAnswerIndex
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Outlined.CheckCircle else Icons.Default.Circle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isCorrect) Indigo600 else Slate500
                    )
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isCorrect) Indigo600 else Slate700,
                        fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
