package cz.muni.fi.pv239.features.materials.presentation.model

import android.net.Uri
import java.io.File

data class SelectedMaterialFile(
    val uri: Uri,
    val name: String,
    val mimeType: String?
)

data class ScannedMaterialPage(
    val file: File,
    val contentUri: Uri,
    val originalFile: File = file,
    val cropSelection: ScanCropSelection? = null,
    val version: Long = 0
)

data class ScanCropPoint(
    val x: Float,
    val y: Float
)

data class ScanCropSelection(
    val topLeft: ScanCropPoint,
    val topRight: ScanCropPoint,
    val bottomRight: ScanCropPoint,
    val bottomLeft: ScanCropPoint
)

enum class MaterialFileError {
    REQUIRED,
    UNSUPPORTED_TYPE
}

data class CreateMaterialValidationState(
    val isValid: Boolean = false,
    val fileError: MaterialFileError? = null,
    val isTitleMissing: Boolean = false,
    val isCourseMissing: Boolean = false,
    val isCategoryMissing: Boolean = false
)

data class CreateMaterialUiState(
    val editingMaterialId: String? = null,
    val existingFileName: String? = null,
    val existingFileType: String? = null,
    val selectedFile: SelectedMaterialFile? = null,
    val title: String = "",
    val course: String = "",
    val category: String? = null,
    val description: String = "",
    val uploaderFaculty: String = "",
    val scannedPages: List<ScannedMaterialPage> = emptyList(),
    val pendingCropPage: ScannedMaterialPage? = null,
    val isPendingCropNewPage: Boolean = false,
    val isSubmitting: Boolean = false,
    val isCreatingPdf: Boolean = false,
    val isCroppingScan: Boolean = false,
    val hasTriedSubmit: Boolean = false,
    val scanCreationFailed: Boolean = false,
    val scanCropFailed: Boolean = false,
    val submissionFailed: Boolean = false,
    val authRequired: Boolean = false,
    val isLoadingForEdit: Boolean = false,
    val editLoadFailed: Boolean = false,
    val createdMaterialId: String? = null,
    val validation: CreateMaterialValidationState = CreateMaterialValidationState()
) {
    val isEditMode: Boolean
        get() = editingMaterialId != null

    val displayedFileName: String?
        get() = selectedFile?.name ?: existingFileName

    val displayedFileType: String?
        get() = selectedFile?.mimeType ?: existingFileType

    val isFormEnabled: Boolean
        get() = createdMaterialId == null &&
            !isLoadingForEdit &&
            !isSubmitting &&
            !isCreatingPdf &&
            !isCroppingScan &&
            pendingCropPage == null
}
