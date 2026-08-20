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
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Rose100
import cz.muni.fi.pv239.ui.theme.Rose400

@Composable
fun MaterialUploadFileSection(
    fileName: String?,
    fileType: String?,
    errorMessage: String?,
    onPickFile: () -> Unit,
    onScanDocument: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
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
            Text(
                text = stringResource(R.string.materials_create_file_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (fileName != null) {
                SelectedFileCard(
                    fileName = fileName,
                    fileType = fileType
                )
            } else {
                Text(
                    text = stringResource(R.string.materials_create_no_file),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                EduLinkPrimaryButton(
                    text = stringResource(
                        if (fileName == null) {
                            R.string.materials_create_pick_file
                        } else {
                            R.string.materials_create_change_file
                        }
                    ),
                    onClick = onPickFile,
                    icon = Icons.Rounded.UploadFile,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
                EduLinkPrimaryButton(
                    text = stringResource(R.string.materials_create_scan_document),
                    onClick = onScanDocument,
                    icon = Icons.Rounded.PhotoCamera,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SelectedFileCard(
    fileName: String,
    fileType: String?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(EduLinkSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Rose100,
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = Rose400,
                    modifier = Modifier
                        .padding(EduLinkSpacing.small)
                        .size(22.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)) {
                Text(
                    text = stringResource(R.string.materials_create_file_selected),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                fileType?.let {
                    Text(
                        text = "${stringResource(R.string.materials_create_file_type)}: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
