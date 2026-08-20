package cz.muni.fi.pv239.features.materials.presentation

import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.materials.presentation.mock.MaterialsMockDataProvider
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialPreviewUiModel
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialPreviewUiState
import cz.muni.fi.pv239.ui.components.EduLinkLazyTopBarScreen
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.EduLinkTag
import cz.muni.fi.pv239.ui.theme.Cloud50
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.EduLinkTheme
import cz.muni.fi.pv239.ui.theme.HeroGradientEnd
import cz.muni.fi.pv239.ui.theme.HeroGradientStart
import cz.muni.fi.pv239.ui.theme.Navy950
import cz.muni.fi.pv239.ui.theme.Rose100
import cz.muni.fi.pv239.ui.theme.Rose400
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.White
import dagger.hilt.android.internal.lifecycle.HiltViewModelFactory

@Composable
fun MaterialPreviewScreen(
    materialId: String,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    viewModel: MaterialPreviewViewModel = materialPreviewViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var isDeleteDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(materialId) {
        viewModel.loadMaterial(materialId)
    }

    val fileNotAvailableText = stringResource(R.string.materials_file_not_available)
    val deleteFailedText = stringResource(R.string.materials_delete_failed)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                MaterialPreviewUiEvent.FileNotAvailable ->
                    Toast.makeText(context, fileNotAvailableText, Toast.LENGTH_SHORT).show()
                MaterialPreviewUiEvent.Deleted -> {
                    isDeleteDialogVisible = false
                    onBackClick()
                }
                MaterialPreviewUiEvent.DeleteFailed -> {
                    isDeleteDialogVisible = false
                    Toast.makeText(context, deleteFailedText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    MaterialPreviewRouteContent(
        contentPadding = contentPadding,
        modifier = modifier,
        uiState = uiState,
        onBackClick = onBackClick,
        onDownloadClick = { id -> viewModel.onDownload(context, id) },
        onEditClick = onEditClick,
        onDeleteClick = { isDeleteDialogVisible = true },
        onMenuClick = onMenuClick
    )

    if (isDeleteDialogVisible) {
        DeleteMaterialDialog(
            isDeleting = uiState.isDeleting,
            onConfirm = viewModel::onDelete,
            onDismiss = { if (!uiState.isDeleting) isDeleteDialogVisible = false }
        )
    }
}

@Composable
private fun DeleteMaterialDialog(
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.materials_delete_confirm_title)) },
        text = { Text(stringResource(R.string.materials_delete_confirm_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isDeleting) {
                Text(stringResource(R.string.materials_delete_confirm_yes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) {
                Text(stringResource(R.string.materials_delete_confirm_no))
            }
        }
    )
}

@Composable
private fun materialPreviewViewModel(): MaterialPreviewViewModel {
    val context = LocalContext.current
    val activity = context.findActivity()
        ?: error("MaterialPreviewScreen requires a ComponentActivity context for Hilt ViewModel creation.")
    val owner = checkNotNull(LocalViewModelStoreOwner.current)
    return viewModel(
        viewModelStoreOwner = owner,
        factory = HiltViewModelFactory.createInternal(
            activity,
            activity.defaultViewModelProviderFactory
        )
    )
}

@Composable
private fun MaterialPreviewRouteContent(
    contentPadding: PaddingValues,
    uiState: MaterialPreviewUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDownloadClick: (String) -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onMenuClick: () -> Unit = {}
) {
    val material = uiState.material

    when {
        uiState.isLoading -> MaterialPreviewLoadingContent(
            contentPadding = contentPadding,
            modifier = modifier,
            onBackClick = onBackClick,
            onMenuClick = onMenuClick
        )

        material != null -> MaterialPreviewScreenContent(
            material = material,
            contentPadding = contentPadding,
            modifier = modifier,
            onBackClick = onBackClick,
            onDownloadClick = { onDownloadClick(material.id) },
            isOwner = uiState.isOwner,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
            onMenuClick = onMenuClick
        )

        uiState.isNotFound -> MaterialPreviewNotFoundContent(
            contentPadding = contentPadding,
            modifier = modifier,
            onBackClick = onBackClick,
            onMenuClick = onMenuClick
        )

        else -> MaterialPreviewNotFoundContent(
            contentPadding = contentPadding,
            modifier = modifier,
            onBackClick = onBackClick,
            onMenuClick = onMenuClick
        )
    }
}

@Composable
private fun MaterialPreviewScreenContent(
    material: MaterialPreviewUiModel,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDownloadClick: () -> Unit = {},
    isOwner: Boolean = false,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onMenuClick: () -> Unit = {}
) {
    EduLinkLazyTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        onMenuClick = onMenuClick
    ) {
        item {
            PreviewHeader(
                onBackClick = onBackClick,
                showEdit = isOwner,
                showDelete = isOwner,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick
            )
        }
        item {
            MaterialPreviewHeroCard(material = material)
        }
        item {
            PreviewActions(onDownloadClick = onDownloadClick)
        }
        item {
            PreviewInfoRow(material = material)
        }
        item {
            PreviewSectionCard(
                title = stringResource(R.string.materials_create_file_section)
            ) {
                Text(
                    text = material.fileName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        item {
            PreviewSectionCard(
                title = stringResource(R.string.materials_about)
            ) {
                Text(
                    text = material.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            PreviewSectionCard(
                title = stringResource(R.string.materials_uploaded_by)
            ) {
                UploaderCard(material = material)
            }
        }
    }
}

@Composable
private fun MaterialPreviewLoadingContent(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {}
) {
    EduLinkLazyTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        onMenuClick = onMenuClick
    ) {
        item {
            PreviewHeader(onBackClick = onBackClick)
        }
        item {
            PreviewStatusCard {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    strokeWidth = 3.dp
                )
                Text(
                    text = stringResource(R.string.materials_preview_loading),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MaterialPreviewNotFoundContent(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {}
) {
    EduLinkLazyTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        onMenuClick = onMenuClick
    ) {
        item {
            PreviewHeader(onBackClick = onBackClick)
        }
        item {
            PreviewStatusCard {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = Rose100
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = Rose400
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.materials_preview_not_found_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.materials_preview_not_found_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Cloud200)
                ) {
                    Text(text = stringResource(R.string.materials_back))
                }
            }
        }
    }
}

@Composable
private fun PreviewStatusCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = White,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.xLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
            content = content
        )
    }
}

@Composable
private fun PreviewHeader(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    showEdit: Boolean = false,
    showDelete: Boolean = false,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = White,
                border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.8f))
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.materials_back)
                    )
                }
            }
            Text(
                text = stringResource(R.string.materials_back),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EduLinkTag(
                text = stringResource(R.string.materials_preview_badge),
                containerColor = Rose100,
                contentColor = Rose400
            )
            if (showEdit) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = White,
                    border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.8f))
                ) {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.materials_edit_action),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            if (showDelete) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = White,
                    border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.8f))
                ) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.materials_delete_action),
                            tint = Rose400
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MaterialPreviewHeroCard(
    material: MaterialPreviewUiModel,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = White,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = White
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(HeroGradientStart, HeroGradientEnd)
                                ),
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(EduLinkSpacing.large)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                ) {
                    Text(
                        text = material.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = material.course,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EduLinkTag(
                    text = material.category,
                    containerColor = Rose100,
                    contentColor = Rose400
                )
                EduLinkTag(
                    text = material.fileFormat,
                    containerColor = Cloud100,
                    contentColor = Navy950
                )
            }
        }
    }
}

@Composable
private fun PreviewActions(
    modifier: Modifier = Modifier,
    onDownloadClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
    ) {
        EduLinkPrimaryButton(
            text = stringResource(R.string.materials_download),
            onClick = onDownloadClick,
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Rounded.Download
        )
    }
}

@Composable
private fun PreviewInfoRow(
    material: MaterialPreviewUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            PreviewInfoTile(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.materials_format),
                value = material.fileFormat
            )
            PreviewInfoTile(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.materials_updated),
                value = material.updatedAt
            )
        }
    }
}

@Composable
private fun PreviewInfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Cloud50,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Slate500
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PreviewSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = White,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                content()
            }
        )
    }
}

@Composable
private fun UploaderCard(
    material: MaterialPreviewUiModel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = Cloud100,
            shape = MaterialTheme.shapes.medium
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = material.uploaderName
                        .split(" ")
                        .mapNotNull { it.firstOrNull()?.uppercase() }
                        .take(2)
                        .joinToString(""),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)
        ) {
            Text(
                text = material.uploaderName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (material.uploaderFaculty.isNotBlank()) {
                Text(
                    text = material.uploaderFaculty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Preview(showBackground = true)
@Composable
private fun MaterialPreviewScreenPreview() {
    EduLinkTheme {
        MaterialPreviewScreenContent(
            material = checkNotNull(MaterialsMockDataProvider.getMaterialPreview("matematicka-analyza")),
            contentPadding = PaddingValues(),
            onBackClick = {}
        )
    }
}
