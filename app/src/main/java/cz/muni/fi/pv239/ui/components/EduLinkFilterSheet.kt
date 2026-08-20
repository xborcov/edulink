package cz.muni.fi.pv239.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.ui.theme.Blue500
import cz.muni.fi.pv239.ui.theme.Blue700
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate700
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White

@Immutable
data class EduLinkFilterGroup(
    val id: String,
    val title: String,
    val options: List<EduLinkFilterOption>
)

@Immutable
data class EduLinkFilterOption(
    val id: String,
    val label: String
)

@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun EduLinkFilterSheet(
    title: String,
    groups: List<EduLinkFilterGroup>,
    selectedOptionIds: Map<String, Set<String>>,
    applyText: String,
    clearText: String,
    closeContentDescription: String,
    onOptionClick: (groupId: String, optionId: String) -> Unit,
    onClearClick: () -> Unit,
    onApplyClick: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val hasSelection = selectedOptionIds.values.any { it.isNotEmpty() }

    EduLinkFilterSheet(
        title = title,
        subtitle = subtitle,
        applyText = applyText,
        clearText = clearText,
        hasSelection = hasSelection,
        closeContentDescription = closeContentDescription,
        onClearClick = onClearClick,
        onApplyClick = onApplyClick,
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) {
        groups.forEach { group ->
            EduLinkFilterGroupContent(
                group = group,
                selectedOptionIds = selectedOptionIds[group.id].orEmpty(),
                onOptionClick = { optionId -> onOptionClick(group.id, optionId) }
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun EduLinkFilterSheet(
    title: String,
    applyText: String,
    clearText: String,
    hasSelection: Boolean,
    onClearClick: () -> Unit,
    onApplyClick: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    closeContentDescription: String = "",
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        containerColor = White,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = EduLinkSpacing.large)
                .padding(bottom = EduLinkSpacing.xxLarge),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.large)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate700
                        )
                    }
                }

                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = closeContentDescription,
                        tint = Slate500
                    )
                }
            }

            content()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                OutlinedButton(
                    onClick = onClearClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    enabled = hasSelection,
                    border = BorderStroke(1.dp, Cloud200),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = clearText)
                }
                EduLinkPrimaryButton(
                    text = applyText,
                    onClick = onApplyClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EduLinkFilterGroupContent(
    group: EduLinkFilterGroup,
    selectedOptionIds: Set<String>,
    onOptionClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
    ) {
        Text(
            text = group.title,
            style = MaterialTheme.typography.titleMedium,
            color = Slate900
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            group.options.forEach { option ->
                EduLinkFilterOptionChip(
                    text = option.label,
                    selected = option.id in selectedOptionIds,
                    onClick = { onOptionClick(option.id) }
                )
            }
        }
    }
}

@Composable
fun EduLinkFilterOptionChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (selected) Blue700 else Slate700

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) Blue500.copy(alpha = 0.12f) else Cloud100,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Blue500.copy(alpha = 0.45f) else Cloud200
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = EduLinkSpacing.medium, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Blue700
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
        }
    }
}
