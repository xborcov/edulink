package cz.muni.fi.pv239.features.materials.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@Composable
fun MaterialScanSection(
    pages: List<ScannedMaterialPage>,
    errorMessage: String?,
    isCreatingPdf: Boolean,
    enabled: Boolean,
    onRemovePage: (ScannedMaterialPage) -> Unit,
    onEditPage: (ScannedMaterialPage) -> Unit,
    onReorderPages: (fromIndex: Int, toIndex: Int) -> Unit,
    onAddPage: () -> Unit,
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
                text = stringResource(R.string.materials_create_scan_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.materials_create_scan_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = pluralStringResource(
                    R.plurals.materials_create_scan_count,
                    pages.size,
                    pages.size
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            ScannedPagesGrid(
                pages = pages,
                enabled = enabled && !isCreatingPdf,
                onEditPage = onEditPage,
                onRemovePage = onRemovePage,
                onReorderPages = onReorderPages
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            EduLinkPrimaryButton(
                text = stringResource(R.string.materials_create_scan_add_page),
                onClick = onAddPage,
                icon = Icons.Rounded.PhotoCamera,
                enabled = enabled && !isCreatingPdf
            )
        }
    }
}
