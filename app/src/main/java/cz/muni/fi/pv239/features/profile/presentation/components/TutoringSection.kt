package cz.muni.fi.pv239.features.profile.presentation.components

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.tutoring.presentation.components.TutoringSessionCard
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringSessionUiModel
import cz.muni.fi.pv239.ui.components.EduLinkEmptyState
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@Composable
fun TutoringSection(
    onSaveSessionToCalendar: (String, Context) -> Unit,
    onCancelSession: (String) -> Unit,
    onCompleteSession: (String) -> Unit,
    sessions: List<TutoringSessionUiModel>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Cloud200)
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Text(
                text = stringResource(R.string.profile_my_tutoring),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.Black
            )
            Text(
                text = stringResource(R.string.profile_my_planned_tutoring),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )

            val context = LocalContext.current
            if (sessions.isNotEmpty()) {
                sessions.forEach { session ->
                    TutoringSessionCard(
                        session = session,
                        onSaveToCalendar = { onSaveSessionToCalendar(session.id, context) },
                        onCancel = { onCancelSession(session.id) },
                        onComplete = { onCompleteSession(session.id) }
                    )
                }
            } else {
                EduLinkEmptyState(
                    title = stringResource(R.string.tutoring_no_sessions_title),
                    description = "",
                    actionLabel = null,
                    onActionClick = { }
                )
            }
        }
    }
}
