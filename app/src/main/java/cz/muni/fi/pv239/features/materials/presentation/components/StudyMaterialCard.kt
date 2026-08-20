package cz.muni.fi.pv239.features.materials.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.materials.presentation.model.StudyMaterialUiModel
import cz.muni.fi.pv239.ui.components.EduLinkMetadataItem
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Navy950
import cz.muni.fi.pv239.ui.theme.Rose100
import cz.muni.fi.pv239.ui.theme.Rose400
import cz.muni.fi.pv239.ui.theme.Slate700

@Composable
fun StudyMaterialCard(
    material: StudyMaterialUiModel,
    onDownloadClick: (StudyMaterialUiModel) -> Unit = {},
    onPreviewClick: (StudyMaterialUiModel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = { onPreviewClick(material) },
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                Surface(
                    color = Rose100,
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(EduLinkSpacing.small)
                            .size(22.dp),
                        tint = Rose400
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                ) {
                    Text(
                        text = material.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = material.course,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = material.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = material.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EduLinkMetadataItem(
                            icon = Icons.Outlined.Description,
                            text = material.fileFormat
                        )
                        EduLinkMetadataItem(
                            icon = Icons.Outlined.Schedule,
                            text = material.updatedAt
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
                    ) {
                        Button(
                            onClick = { onDownloadClick(material) },
                            modifier = Modifier.weight(1f),
                            enabled = material.isFileAvailable,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Navy950,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                disabledContainerColor = Cloud200,
                                disabledContentColor = Slate700
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (material.isFileAvailable) {
                                        R.string.materials_download
                                    } else {
                                        R.string.materials_download_unavailable
                                    }
                                ),
                                modifier = Modifier.padding(start = EduLinkSpacing.small)
                            )
                        }
                        OutlinedButton(
                            onClick = { onPreviewClick(material) },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, Cloud200)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.materials_preview),
                                modifier = Modifier.padding(start = EduLinkSpacing.small)
                            )
                        }
                    }
                    if (!material.isFileAvailable) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Slate700
                            )
                            Text(
                                text = stringResource(R.string.materials_download_unavailable_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate700
                            )
                        }
                    }
                }
            }
        }
    }
}
