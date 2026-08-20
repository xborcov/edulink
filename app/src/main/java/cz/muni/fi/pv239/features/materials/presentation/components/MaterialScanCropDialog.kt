package cz.muni.fi.pv239.features.materials.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.materials.domain.ScannedImageBitmapDecoder
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropSelection
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Navy950
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun MaterialScanCropDialog(
    page: ScannedMaterialPage,
    isSaving: Boolean,
    errorMessage: String?,
    onCancel: () -> Unit,
    onConfirm: (ScanCropSelection) -> Unit,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(page.originalFile.absolutePath) {
        ScannedImageBitmapDecoder.decode(
            file = page.originalFile,
            maxWidth = MAX_PREVIEW_BITMAP_SIZE,
            maxHeight = MAX_PREVIEW_BITMAP_SIZE
        )
    }
    var cropSelection by remember(page.originalFile.absolutePath, page.version) {
        mutableStateOf(page.cropSelection ?: DefaultScanCropSelection)
    }
    DisposableEffect(bitmap) {
        onDispose {
            bitmap?.recycle()
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isSaving) onCancel()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !isSaving,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = Navy950
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(EduLinkSpacing.large),
                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                MaterialScanCropHeader(
                    isSaving = isSaving,
                    onCancel = onCancel
                )

                if (bitmap != null) {
                    ScanCropEditor(
                        bitmap = bitmap,
                        cropSelection = cropSelection,
                        onCropSelectionChange = { cropSelection = it },
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                MaterialScanCropFooter(
                    canConfirm = bitmap != null,
                    isSaving = isSaving,
                    errorMessage = errorMessage,
                    onReset = { cropSelection = DefaultScanCropSelection },
                    onConfirm = { onConfirm(cropSelection) }
                )
            }
        }
    }
}

@Composable
private fun MaterialScanCropHeader(
    isSaving: Boolean,
    onCancel: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onCancel,
            enabled = !isSaving
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(R.string.general_cancel),
                tint = White
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.materials_create_scan_crop_title),
                style = MaterialTheme.typography.titleLarge,
                color = White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.materials_create_scan_crop_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun MaterialScanCropFooter(
    canConfirm: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onReset: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)) {
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onReset,
                enabled = !isSaving
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.materials_create_scan_crop_reset),
                    modifier = Modifier.padding(start = EduLinkSpacing.xSmall)
                )
            }
            EduLinkPrimaryButton(
                text = stringResource(R.string.materials_create_scan_crop_confirm),
                onClick = onConfirm,
                icon = Icons.Rounded.Check,
                enabled = canConfirm && !isSaving,
                isLoading = isSaving,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private const val MAX_PREVIEW_BITMAP_SIZE = 1600
