package cz.muni.fi.pv239.features.tutoring.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import android.content.Intent
import android.net.Uri
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringRole
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringStatus
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringPostUiModel
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringSessionUiModel
import cz.muni.fi.pv239.ui.components.EduLinkMetadataItem
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.EduLinkTag
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.HeroGradientEnd
import cz.muni.fi.pv239.ui.theme.HeroGradientStart
import cz.muni.fi.pv239.ui.theme.Navy950
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.Purple600
import cz.muni.fi.pv239.ui.theme.Slate500
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun TutoringPostCard(
    post: TutoringPostUiModel,
    modifier: Modifier = Modifier,
    showResponseButtons: Boolean = false,
    isEditable: Boolean = false,
    onReserveClick: (String) -> Unit = {},
    onEditClick: () -> Unit = {}
) {
    TutoringCard(
        header = {
            GenericCardHeader(
                author = post.author,
                initials = post.authorInitials,
                type = post.type,
                price = post.price,
                course = post.course
            )
        },
        content = { PostContent(post) },
        footer = { TimeAndPlace(post.date, post.timeFrom, post.timeTo, post.place, post.isOnline) },
        response = { triggerDialog ->
            if (showResponseButtons) {
                PostInteractionButton(
                    onClick = triggerDialog,
                    imageVector = Icons.Rounded.EditCalendar,
                    text = stringResource(R.string.tutoring_respond),
                )
            }
            if (isEditable) {
                PostInteractionButton(
                    onClick = onEditClick,
                    imageVector = Icons.Rounded.Edit,
                    text = stringResource(R.string.general_update)
                )
            }
        },
        onReserve = onReserveClick,
        modifier = modifier
    )
}

@Composable
fun TutoringSessionCard(
    session: TutoringSessionUiModel,
    onSaveToCalendar: () -> Unit,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCancelDialog by rememberSaveable { mutableStateOf(false) }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(stringResource(R.string.tutoring_cancel_title)) },
            text = { Text(stringResource(R.string.tutoring_cancel_description)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCancel()
                        showCancelDialog = false
                    }
                ) {
                    Text(stringResource(R.string.general_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(stringResource(R.string.general_cancel))
                }
            },
            containerColor = Color.White
        )
    }

    TutoringCard(
        header = {
            val counterpartName = when (session.role) {
                TutoringRole.STUDENT -> session.tutorName
                TutoringRole.TUTOR -> session.studentName
            }
            val initials = counterpartName.split(" ")
                .filter { it.isNotBlank() }
                .mapNotNull { it.firstOrNull() }
                .joinToString("")
                .uppercase()

            GenericCardHeader(
                author = counterpartName,
                initials = initials,
                type = when (session.role) {
                    TutoringRole.STUDENT -> TutoringPostType.REQUEST
                    TutoringRole.TUTOR -> TutoringPostType.OFFER
                },
                price = session.price,
                course = session.course
            ) {
                val label = if (session.role == TutoringRole.TUTOR) {
                    stringResource(R.string.tutoring_role_student_label)
                } else {
                    stringResource(R.string.tutoring_role_tutor_label)
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = Purple600,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        content = { SessionContent(session) },
        footer = { TimeAndPlace(session.date, session.timeFrom, session.timeTo, session.place, session.isOnline) },
        response = { _ ->
            if (session.status == TutoringStatus.SCHEDULED) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                    ) {
                        PostInteractionButton(
                            onClick = onSaveToCalendar,
                            imageVector = Icons.Rounded.CalendarMonth,
                            text = stringResource(R.string.tutoring_save_to_calendar),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { showCancelDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.general_cancel),
                                modifier = Modifier.padding(start = EduLinkSpacing.small)
                            )
                        }
                    }
                    val hasStarted = session.date?.isBefore(LocalDate.now()) == true ||
                            (session.date?.isEqual(LocalDate.now()) == true && session.timeFrom?.isBefore(LocalTime.now()) == true)

                    if (hasStarted) {
                        Spacer(modifier = Modifier.height(EduLinkSpacing.small))
                        EduLinkPrimaryButton(
                            onClick = onComplete,
                            icon = Icons.Outlined.CheckCircleOutline,
                            text = stringResource(R.string.tutoring_complete_title),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                val statusLabel = when (session.status) {
                    TutoringStatus.COMPLETED -> stringResource(R.string.tutoring_status_completed)
                    else -> ""
                }
                if (statusLabel.isNotBlank()) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (session.status == TutoringStatus.COMPLETED) Purple600 else Slate500,
                        modifier = Modifier.padding(top = EduLinkSpacing.small)
                    )
                }
            }
        },
        modifier = modifier
    )
}

@Composable
private fun GenericCardHeader(
    author: String,
    initials: String,
    type: TutoringPostType,
    price: Float,
    course: String,
    modifier: Modifier = Modifier,
    extraMetadata: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
        verticalAlignment = Alignment.Top
    ) {
        AuthorAvatar(initials = initials, type = type)
        Column(modifier = Modifier.weight(1f)) {
            Author(author)
            extraMetadata()
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            Text(
                text = stringResource(R.string.tutoring_price_per_hour, price.toInt()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Purple600
            )
            EduLinkTag(text = course)
        }
    }
}

@Composable
private fun Author(name: String) {
    Text(
        text = name,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Navy950
    )
}

@Composable
private fun SessionContent(session: TutoringSessionUiModel) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
        if (session.description.isNotBlank()) {
            Text(
                text = session.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (session.contactEmail != null) {
            Row(
                modifier = Modifier.clickable {
                    try {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:${session.contactEmail}")
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // No email app available
                    }
                },
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Purple600
                )
                Text(
                    text = session.contactEmail,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = TextDecoration.Underline
                    ),
                    color = Purple600
                )
            }
        }
    }
}

@Composable
private fun TutoringCard(
    header: @Composable () -> Unit,
    content: @Composable () -> Unit,
    footer: @Composable () -> Unit,
    response: @Composable (triggerDialog: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    onReserve: (String) -> Unit = {},
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    if (showDialog) {
        BookingDialog(
            onDismiss = { showDialog = false },
            onConfirm = { notes ->
                showDialog = false
                onReserve(notes)
            }
        )
    }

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
            header()
            content()
            footer()
            response { showDialog = true }
        }
    }
}

@Composable
private fun AuthorAvatar(
    initials: String,
    type: TutoringPostType,
) {
    val colors = when (type) {
        TutoringPostType.OFFER -> listOf(HeroGradientStart, HeroGradientEnd)
        TutoringPostType.REQUEST -> listOf(Purple500, Purple600)
    }

    Box(
        modifier = Modifier
            .size(48.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = colors
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PostContent(post: TutoringPostUiModel) {
    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)) {
        Text(
            text = post.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (post.type == TutoringPostType.OFFER) 2 else Int.MAX_VALUE
        )
    }
}

@Composable
private fun TimeAndPlace(
    date: LocalDate?,
    timeFrom: LocalTime?,
    timeTo: LocalTime?,
    place: String,
    isOnline: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EduLinkMetadataItem(
            icon = if (isOnline) Icons.Outlined.Videocam else Icons.Outlined.LocationOn,
            text = place
        )
        if (date != null) {
            Spacer(modifier = Modifier.width(EduLinkSpacing.medium))
            EduLinkMetadataItem(
                icon = Icons.Outlined.CalendarMonth,
                text = "${date.dayOfMonth}. ${date.monthValue}. ${date.year}"
            )
            Spacer(modifier = Modifier.width(EduLinkSpacing.medium))
        }
        if (timeFrom == null || timeTo == null) return
        Spacer(modifier = Modifier.width(EduLinkSpacing.medium))
        EduLinkMetadataItem(
            icon = Icons.Outlined.Schedule,
            text = "%d:%02d - %d:%02d".format(
                timeFrom.hour, timeFrom.minute,
                timeTo.hour, timeTo.minute
            )
        )
    }

}


@Composable
private fun PostInteractionButton(
    onClick: () -> Unit,
    imageVector: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = Navy950,
        contentColor = MaterialTheme.colorScheme.onPrimary
    )
) {
    Button(
        onClick = onClick,
        colors = colors,
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            modifier = Modifier.padding(start = EduLinkSpacing.small),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
