package cz.muni.fi.pv239.features.quizzes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.PlayArrow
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
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
import cz.muni.fi.pv239.ui.components.EduLinkTag
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun MyQuizCard(
    quiz: Quiz,
    onStartClick: () -> Unit = {},
    onEditClick: () -> Unit = {}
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
                    EduLinkTag(
                        text = stringResource(difficulty.labelResId),
                        containerColor = Slate900,
                        contentColor = White
                    )
                }
            }

            Text(
                text = quiz.description,
                style = MaterialTheme.typography.bodyMedium,
                color = cz.muni.fi.pv239.ui.theme.Slate700
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.xSmall))

            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        QuizInfoItem(
                            icon = Icons.Outlined.History,
                            text = stringResource(
                                R.string.quizzes_questions_count,
                                quiz.questionCount
                            )
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        QuizInfoItem(
                            icon = Icons.Rounded.PlayArrow,
                            text = stringResource(
                                R.string.quizzes_attempts_count,
                                quiz.attemptCount
                            )
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        QuizInfoItem(
                            icon = Icons.Outlined.EmojiEvents,
                            text = stringResource(
                                R.string.quizzes_avg_score_label,
                                quiz.averageScore
                            )
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        QuizInfoItem(
                            icon = Icons.Outlined.Edit,
                            text = stringResource(R.string.quizzes_created_at, quiz.createdAt)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(EduLinkSpacing.small))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.quizzes_created_by,
                        stringResource(R.string.quiz_author_you)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500
                )
            }

            Spacer(modifier = Modifier.height(EduLinkSpacing.small))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
            ) {
                OutlinedButton(
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Cloud100),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate900)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.general_update),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Button(
                    onClick = onStartClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp)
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
