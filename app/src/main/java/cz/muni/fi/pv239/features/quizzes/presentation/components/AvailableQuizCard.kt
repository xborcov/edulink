package cz.muni.fi.pv239.features.quizzes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
import cz.muni.fi.pv239.ui.components.EduLinkTag
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate700
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun AvailableQuizCard(
    quiz: Quiz,
    onStartClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Cloud100)
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            Text(
                text = quiz.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            Row(horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
                EduLinkTag(text = quiz.category)
                if (quiz.difficulty.isNotBlank()) {
                    val difficulty = QuizDifficulty.fromString(quiz.difficulty)
                    EduLinkTag(text = stringResource(difficulty.labelResId))
                }
            }

            Text(
                text = quiz.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate700
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.xSmall))

            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)) {
                QuizInfoItem(
                    icon = Icons.Outlined.History,
                    text = stringResource(R.string.quizzes_questions_count, quiz.questionCount)
                )
                QuizInfoItem(
                    icon = Icons.Outlined.Timer,
                    text = stringResource(R.string.quizzes_duration, quiz.durationMinutes)
                )
                QuizInfoItem(
                    icon = Icons.Rounded.PlayArrow,
                    text = stringResource(R.string.quizzes_attempts_count, quiz.attemptCount)
                )
                QuizInfoItem(
                    icon = Icons.Outlined.EmojiEvents,
                    text = stringResource(R.string.quizzes_avg_score_label, quiz.averageScore)
                )
            }

            Spacer(modifier = Modifier.height(EduLinkSpacing.small))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.quizzes_created_by, quiz.creatorName),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500
                )

                Button(
                    onClick = onStartClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.quizzes_start_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}