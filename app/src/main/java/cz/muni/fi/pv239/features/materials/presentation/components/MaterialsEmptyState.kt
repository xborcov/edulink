package cz.muni.fi.pv239.features.materials.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.Slate700

@Composable
fun MaterialsEmptyState(
    isSearchResult: Boolean,
    onClearSearch: () -> Unit,
    onUploadMaterial: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.xLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = MaterialTheme.shapes.medium,
                color = Purple500.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = Purple500
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)
            ) {
                Text(
                    text = stringResource(
                        if (isSearchResult) {
                            R.string.materials_empty_search_title
                        } else {
                            R.string.materials_empty_title
                        }
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(
                        if (isSearchResult) {
                            R.string.materials_empty_search_subtitle
                        } else {
                            R.string.materials_empty_subtitle
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate700,
                    textAlign = TextAlign.Center
                )
            }

            OutlinedButton(
                onClick = if (isSearchResult) onClearSearch else onUploadMaterial,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Cloud200)
            ) {
                Text(
                    text = stringResource(
                        if (isSearchResult) {
                            R.string.materials_empty_clear_search
                        } else {
                            R.string.materials_upload
                        }
                    )
                )
            }
        }
    }
}
