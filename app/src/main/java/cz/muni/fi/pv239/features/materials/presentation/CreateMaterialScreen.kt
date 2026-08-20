package cz.muni.fi.pv239.features.materials.presentation

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.materials.domain.model.MaterialCategories
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialScanCropDialog
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialDetailsSection
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialScanSection
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialUploadFileSection
import cz.muni.fi.pv239.features.materials.presentation.model.CreateMaterialUiState
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialFileError
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropSelection
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.EduLinkTopBarScreen
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.Cloud300
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Green500
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White
import dagger.hilt.android.internal.lifecycle.HiltViewModelFactory

private data class CreateMaterialActions(
    val onBackClick: () -> Unit,
    val onPickFile: () -> Unit,
    val onScanDocument: () -> Unit,
    val onTitleChange: (String) -> Unit,
    val onCourseChange: (String) -> Unit,
    val onCategoryChange: (String) -> Unit,
    val onDescriptionChange: (String) -> Unit,
    val onUploaderFacultyChange: (String) -> Unit,
    val onRemoveScannedPage: (ScannedMaterialPage) -> Unit,
    val onEditScannedPage: (ScannedMaterialPage) -> Unit,
    val onReorderScannedPages: (fromIndex: Int, toIndex: Int) -> Unit,
    val onCancelScanCrop: () -> Unit,
    val onConfirmScanCrop: (ScanCropSelection) -> Unit,
    val onSubmit: () -> Unit
)

@Composable
fun CreateMaterialScreen(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onBackToMaterials: () -> Unit,
    onViewMaterial: (String) -> Unit,
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {},
    viewModel: CreateMaterialViewModel = createMaterialViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val categories = MaterialCategories.ALL

    val filePickerLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) {
            context.takePersistableReadPermission(uri)
        }
        viewModel.onFilePicked(
            uri = uri,
            name = uri?.let { resolveFileName(context, it) },
            mimeType = uri?.let { context.contentResolver.getType(it) }
        )
    }

    val scanLauncher = rememberLauncherForActivityResult(TakePicture()) { success ->
        viewModel.onScanCaptureFinished(success)
    }

    val actions = remember(viewModel, onBackClick) {
        CreateMaterialActions(
            onBackClick = onBackClick,
            onPickFile = { filePickerLauncher.launch(arrayOf("*/*")) },
            onScanDocument = { scanLauncher.launch(viewModel.prepareNextScanPage()) },
            onTitleChange = viewModel::onTitleChanged,
            onCourseChange = viewModel::onCourseChanged,
            onCategoryChange = viewModel::onCategoryChanged,
            onDescriptionChange = viewModel::onDescriptionChanged,
            onUploaderFacultyChange = viewModel::onUploaderFacultyChanged,
            onRemoveScannedPage = viewModel::onRemoveScannedPage,
            onEditScannedPage = viewModel::onEditScannedPage,
            onReorderScannedPages = viewModel::onReorderScannedPages,
            onCancelScanCrop = viewModel::onCancelScanCrop,
            onConfirmScanCrop = viewModel::onConfirmScanCrop,
            onSubmit = viewModel::onSubmit
        )
    }

    val createdMaterialId = uiState.createdMaterialId
    if (createdMaterialId != null) {
        CreateMaterialSuccessContent(
            contentPadding = contentPadding,
            modifier = modifier,
            materialId = createdMaterialId,
            isEditMode = uiState.isEditMode,
            onViewMaterial = onViewMaterial,
            onBackToMaterials = onBackToMaterials,
            onMenuClick = onMenuClick
        )
    } else {
        CreateMaterialScreenContent(
            contentPadding = contentPadding,
            modifier = modifier,
            uiState = uiState,
            categories = categories,
            onMenuClick = onMenuClick,
            actions = actions
        )
    }
}

@Composable
private fun createMaterialViewModel(): CreateMaterialViewModel {
    val context = LocalContext.current
    val activity = context.findActivity()
        ?: error("CreateMaterialScreen requires a ComponentActivity context for Hilt ViewModel creation.")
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
private fun CreateMaterialScreenContent(
    contentPadding: PaddingValues,
    uiState: CreateMaterialUiState,
    categories: List<String>,
    onMenuClick: () -> Unit,
    actions: CreateMaterialActions,
    modifier: Modifier = Modifier
) {
    val isNavigationEnabled = !uiState.isSubmitting &&
        !uiState.isCreatingPdf &&
        !uiState.isCroppingScan

    EduLinkTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        backgroundColor = White,
        horizontalPadding = EduLinkSpacing.large,
        showDivider = true,
        onMenuClick = onMenuClick
    ) { bodyPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = bodyPadding,
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                ) {
                    IconButton(
                        onClick = actions.onBackClick,
                        enabled = isNavigationEnabled
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null
                        )
                    }
                    Text(
                        text = stringResource(
                            if (uiState.isEditMode) {
                                R.string.materials_edit_title
                            } else {
                                R.string.materials_create_title
                            }
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                }
            }

            item {
                Text(
                    text = stringResource(
                        if (uiState.isEditMode) {
                            R.string.materials_edit_subtitle
                        } else {
                            R.string.materials_create_subtitle
                        }
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.isLoadingForEdit) {
                item {
                    MaterialFormSkeleton()
                }
            } else if (uiState.editLoadFailed) {
                item {
                    Text(
                        text = stringResource(R.string.materials_edit_load_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else if (uiState.scannedPages.isEmpty()) {
                item {
                    MaterialUploadFileSection(
                        fileName = uiState.displayedFileName,
                        fileType = uiState.displayedFileType,
                        errorMessage = uiState.validation.fileError?.toText(),
                        onPickFile = actions.onPickFile,
                        onScanDocument = actions.onScanDocument,
                        enabled = uiState.isFormEnabled
                    )
                }
            }

            if (uiState.scannedPages.isNotEmpty()) {
                item {
                    MaterialScanSection(
                        pages = uiState.scannedPages,
                        errorMessage = uiState.scanCreationFailed
                            .takeIf { it }
                            ?.let { stringResource(R.string.materials_create_scan_error) },
                        isCreatingPdf = uiState.isCreatingPdf,
                        enabled = uiState.isFormEnabled,
                        onRemovePage = actions.onRemoveScannedPage,
                        onEditPage = actions.onEditScannedPage,
                        onReorderPages = actions.onReorderScannedPages,
                        onAddPage = actions.onScanDocument
                    )
                }
            }

            if (!uiState.isLoadingForEdit && !uiState.editLoadFailed) {
                item {
                    MaterialDetailsSection(
                        title = uiState.title,
                        onTitleChange = actions.onTitleChange,
                        titleError = uiState.validation.isTitleMissing
                            .takeIf { it }
                            ?.let { stringResource(R.string.materials_create_name_error) },
                        course = uiState.course,
                        onCourseChange = actions.onCourseChange,
                        courseError = uiState.validation.isCourseMissing
                            .takeIf { it }
                            ?.let { stringResource(R.string.materials_create_course_error) },
                        category = uiState.category,
                        onCategoryChange = actions.onCategoryChange,
                        categoryError = uiState.validation.isCategoryMissing
                            .takeIf { it }
                            ?.let { stringResource(R.string.materials_create_category_error) },
                        categories = categories,
                        description = uiState.description,
                        onDescriptionChange = actions.onDescriptionChange,
                        uploaderFaculty = uiState.uploaderFaculty,
                        onUploaderFacultyChange = actions.onUploaderFacultyChange,
                        enabled = uiState.isFormEnabled
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(EduLinkSpacing.small))
                    EduLinkPrimaryButton(
                        text = stringResource(
                            if (uiState.isEditMode) {
                                R.string.materials_edit_submit
                            } else {
                                R.string.materials_create_submit
                            }
                        ),
                        onClick = actions.onSubmit,
                        enabled = uiState.validation.isValid,
                        isLoading = uiState.isSubmitting
                    )

                    if (uiState.authRequired) {
                        Text(
                            text = stringResource(R.string.materials_auth_required_error),
                            modifier = Modifier.padding(top = EduLinkSpacing.small),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (uiState.submissionFailed) {
                        Text(
                            text = stringResource(
                                if (uiState.isEditMode) {
                                    R.string.materials_edit_submit_error
                                } else {
                                    R.string.materials_create_submit_error
                                }
                            ),
                            modifier = Modifier.padding(top = EduLinkSpacing.small),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    TextButton(
                        onClick = actions.onBackClick,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isNavigationEnabled
                    ) {
                        Text(
                            text = stringResource(R.string.general_cancel),
                            color = Slate500
                        )
                    }
                }
            }
        }
    }

    uiState.pendingCropPage?.let { page ->
        MaterialScanCropDialog(
            page = page,
            isSaving = uiState.isCroppingScan,
            errorMessage = uiState.scanCropFailed
                .takeIf { it }
                ?.let { stringResource(R.string.materials_create_scan_crop_error) },
            onCancel = actions.onCancelScanCrop,
            onConfirm = actions.onConfirmScanCrop
        )
    }
}

@Composable
private fun CreateMaterialSuccessContent(
    contentPadding: PaddingValues,
    materialId: String,
    isEditMode: Boolean,
    onViewMaterial: (String) -> Unit,
    onBackToMaterials: () -> Unit,
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {}
) {
    EduLinkTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        backgroundColor = White,
        horizontalPadding = EduLinkSpacing.large,
        showDivider = true,
        onMenuClick = onMenuClick
    ) { bodyPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bodyPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(72.dp),
                shape = MaterialTheme.shapes.large,
                color = Green500.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(38.dp),
                        tint = Green500
                    )
                }
            }

            Spacer(modifier = Modifier.height(EduLinkSpacing.xLarge))

            Text(
                text = stringResource(
                    if (isEditMode) {
                        R.string.materials_edit_success_title
                    } else {
                        R.string.materials_create_success_title
                    }
                ),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Slate900,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(
                    if (isEditMode) {
                        R.string.materials_edit_success_subtitle
                    } else {
                        R.string.materials_create_success_subtitle
                    }
                ),
                modifier = Modifier.padding(top = EduLinkSpacing.small),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(EduLinkSpacing.xxLarge))

            EduLinkPrimaryButton(
                text = stringResource(R.string.materials_create_view_material),
                onClick = { onViewMaterial(materialId) },
                icon = Icons.Rounded.Visibility
            )
            OutlinedButton(
                onClick = onBackToMaterials,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = EduLinkSpacing.medium)
                    .height(40.dp),
                border = BorderStroke(1.dp, Cloud200),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(text = stringResource(R.string.materials_create_back_to_materials))
            }
        }
    }
}

private fun resolveFileName(context: Context, uri: Uri): String {
    val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
    context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
            return cursor.getString(nameIndex)
        }
    }

    return uri.lastPathSegment ?: uri.toString()
}

private fun Context.takePersistableReadPermission(uri: Uri) {
    runCatching {
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }
}

private tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun MaterialFormSkeleton(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
    ) {
        SkeletonSection {
            SkeletonBlock(
                modifier = Modifier
                    .width(132.dp)
                    .height(20.dp)
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                SkeletonBlock(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                )
                SkeletonBlock(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                )
            }
        }

        SkeletonSection {
            SkeletonBlock(
                modifier = Modifier
                    .width(148.dp)
                    .height(20.dp)
            )
            repeat(4) {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )
            }
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            )
        }
    }
}

@Composable
private fun SkeletonSection(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
            content = content
        )
    }
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            color = Cloud100,
            shape = MaterialTheme.shapes.small
        )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    color = Cloud300.copy(alpha = 0.22f),
                    shape = MaterialTheme.shapes.small
                )
        )
    }
}

@Composable
private fun MaterialFileError.toText(): String = when (this) {
    MaterialFileError.REQUIRED -> stringResource(R.string.materials_create_file_required_error)
    MaterialFileError.UNSUPPORTED_TYPE -> stringResource(R.string.materials_create_file_type_error)
}

@Preview(showBackground = true)
@Composable
private fun CreateMaterialScreenPreview() {
    CreateMaterialScreenContent(
        contentPadding = PaddingValues(),
        uiState = CreateMaterialUiState(),
        categories = MaterialCategories.ALL,
        onMenuClick = {},
        actions = CreateMaterialActions(
            onBackClick = {},
            onPickFile = {},
            onScanDocument = {},
            onTitleChange = {},
            onCourseChange = {},
            onCategoryChange = {},
            onDescriptionChange = {},
            onUploaderFacultyChange = {},
            onRemoveScannedPage = {},
            onEditScannedPage = {},
            onReorderScannedPages = { _, _ -> },
            onCancelScanCrop = {},
            onConfirmScanCrop = {},
            onSubmit = {}
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun CreateMaterialSuccessPreview() {
    CreateMaterialSuccessContent(
        contentPadding = PaddingValues(),
        materialId = "matematicka-analyza",
        isEditMode = false,
        onViewMaterial = {},
        onBackToMaterials = {}
    )
}
