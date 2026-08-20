package cz.muni.fi.pv239.features.materials.presentation

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.features.materials.data.MaterialsScanFileManager
import cz.muni.fi.pv239.features.materials.domain.CreateScannedMaterialPdfUseCase
import cz.muni.fi.pv239.features.materials.domain.CropScannedMaterialPageUseCase
import cz.muni.fi.pv239.features.materials.domain.MaterialsRepository
import cz.muni.fi.pv239.features.materials.domain.model.CreateMaterialFile
import cz.muni.fi.pv239.features.materials.domain.model.CreateMaterialRequest
import cz.muni.fi.pv239.features.materials.domain.model.MaterialPreview
import cz.muni.fi.pv239.features.materials.domain.model.UpdateMaterialRequest
import cz.muni.fi.pv239.features.materials.presentation.model.CreateMaterialUiState
import cz.muni.fi.pv239.features.materials.presentation.model.CreateMaterialValidationState
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialFileError
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropPoint
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropSelection
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import cz.muni.fi.pv239.features.materials.presentation.model.SelectedMaterialFile
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import javax.inject.Named
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class CreateMaterialViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val scanFileManager: MaterialsScanFileManager,
    private val repository: MaterialsRepository,
    private val createScannedMaterialPdf: CreateScannedMaterialPdfUseCase,
    private val cropScannedMaterialPage: CropScannedMaterialPageUseCase,
    private val auth: FirebaseAuth,
    @param:Named("io") private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreUiState())
    val uiState: StateFlow<CreateMaterialUiState> = _uiState.asStateFlow()

    private var pendingScanPage: ScannedMaterialPage? = restorePage(PENDING_SCAN_PAGE_PREFIX)

    init {
        val state = uiState.value
        val shouldLoadEditMaterial = state.isEditMode &&
            state.title.isBlank() &&
            state.existingFileName == null &&
            !state.editLoadFailed
        if (shouldLoadEditMaterial) {
            loadMaterialForEdit(checkNotNull(state.editingMaterialId))
        }
    }

    fun onTitleChanged(value: String) = updateState {
        it.copy(title = value, submissionFailed = false)
    }

    fun onCourseChanged(value: String) = updateState {
        it.copy(course = value, submissionFailed = false)
    }

    fun onCategoryChanged(value: String) = updateState {
        it.copy(category = value, submissionFailed = false)
    }

    fun onDescriptionChanged(value: String) = updateState {
        it.copy(description = value, submissionFailed = false)
    }

    fun onUploaderFacultyChanged(value: String) = updateState {
        it.copy(uploaderFaculty = value, submissionFailed = false)
    }

    fun onFilePicked(uri: Uri?, name: String?, mimeType: String?) {
        if (uri == null || name == null) return

        updateState { state ->
            state.copy(
                selectedFile = SelectedMaterialFile(uri = uri, name = name, mimeType = mimeType),
                scannedPages = emptyList(),
                scanCreationFailed = false,
                submissionFailed = false
            )
        }
    }

    fun prepareNextScanPage(): Uri {
        val page = scanFileManager.createScanCaptureRequest()
        pendingScanPage = page
        persistPage(PENDING_SCAN_PAGE_PREFIX, page)
        return page.contentUri
    }

    fun onScanCaptureFinished(success: Boolean) {
        val page = pendingScanPage ?: return
        pendingScanPage = null
        persistPage(PENDING_SCAN_PAGE_PREFIX, null)

        if (success) {
            updateState { state ->
                state.copy(
                    selectedFile = null,
                    pendingCropPage = page,
                    isPendingCropNewPage = true,
                    scanCreationFailed = false,
                    scanCropFailed = false,
                    submissionFailed = false
                )
            }
        } else {
            scanFileManager.delete(page)
        }
    }

    fun onEditScannedPage(page: ScannedMaterialPage) {
        updateState { state ->
            state.copy(
                pendingCropPage = page,
                isPendingCropNewPage = false,
                scanCropFailed = false
            )
        }
    }

    fun onCancelScanCrop() {
        val page = uiState.value.pendingCropPage
        if (page != null && uiState.value.isPendingCropNewPage) {
            scanFileManager.delete(page)
        }

        updateState { state ->
            state.copy(
                pendingCropPage = null,
                isPendingCropNewPage = false,
                scanCropFailed = false
            )
        }
    }

    fun onConfirmScanCrop(cropSelection: ScanCropSelection) {
        val page = uiState.value.pendingCropPage ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isCroppingScan = true, scanCropFailed = false) }
            val croppedFile = withContext(ioDispatcher) {
                cropScannedMaterialPage(page, cropSelection)
            }

            if (croppedFile == null) {
                _uiState.update { it.copy(isCroppingScan = false, scanCropFailed = true) }
                return@launch
            }

            updateState { state ->
                val croppedPage = page.copy(
                    file = croppedFile,
                    cropSelection = cropSelection,
                    version = page.version + 1
                )
                state.copy(
                    scannedPages = if (state.isPendingCropNewPage) {
                        state.scannedPages + croppedPage
                    } else {
                        state.scannedPages.map { existingPage ->
                            if (existingPage.hasSameScanIdentity(page)) croppedPage else existingPage
                        }
                    },
                    pendingCropPage = null,
                    isPendingCropNewPage = false,
                    isCroppingScan = false,
                    scanCropFailed = false
                )
            }
        }
    }

    fun onRemoveScannedPage(page: ScannedMaterialPage) {
        scanFileManager.delete(page)
        updateState { state ->
            state.copy(scannedPages = state.scannedPages.filterNot { it.hasSameScanIdentity(page) })
        }
    }

    fun onReorderScannedPages(fromIndex: Int, toIndex: Int) {
        updateState { state ->
            val pageCount = state.scannedPages.size
            if (
                fromIndex == toIndex ||
                fromIndex !in 0 until pageCount ||
                toIndex !in 0 until pageCount
            ) {
                return@updateState state
            }

            val reorderedPages = state.scannedPages.toMutableList().apply {
                this[toIndex] = this[fromIndex].also { this[fromIndex] = this[toIndex] }
            }
            state.copy(scannedPages = reorderedPages)
        }
    }

    fun onSubmit() {
        updateState { it.copy(hasTriedSubmit = true) }
        if (!uiState.value.validation.isValid) return

        if (auth.currentUser == null) {
            _uiState.update { it.copy(authRequired = true, submissionFailed = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    scanCreationFailed = false,
                    submissionFailed = false,
                    authRequired = false
                )
            }

            if (uiState.value.scannedPages.isNotEmpty() && !createPdfFromScannedPages()) {
                _uiState.update { it.copy(isSubmitting = false) }
                return@launch
            }

            val createdMaterial = try {
                if (uiState.value.isEditMode) {
                    val materialId = checkNotNull(uiState.value.editingMaterialId)
                    val updateRequest = uiState.value.toUpdateMaterialRequest()
                    if (updateRequest == null) {
                        null
                    } else {
                        repository.updateMaterial(materialId, updateRequest)
                    }
                } else {
                    val createRequest = uiState.value.toCreateMaterialRequest()
                    if (createRequest == null) {
                        null
                    } else {
                        repository.createMaterial(createRequest)
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                null
            }

            if (createdMaterial == null) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submissionFailed = true
                    )
                }
            } else {
                updateState {
                    it.copy(
                        isSubmitting = false,
                        submissionFailed = false,
                        createdMaterialId = createdMaterial.materialId
                    )
                }
            }
        }
    }

    private fun loadMaterialForEdit(materialId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingForEdit = true,
                    editLoadFailed = false,
                    submissionFailed = false
                )
            }

            val material = try {
                repository.getMaterialPreview(materialId)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                null
            }

            if (material == null) {
                updateState {
                    it.copy(
                        isLoadingForEdit = false,
                        editLoadFailed = true
                    )
                }
                return@launch
            }

            updateState { state ->
                state.prefillFrom(material).copy(
                    isLoadingForEdit = false,
                    editLoadFailed = false,
                    submissionFailed = false,
                    authRequired = false
                )
            }
        }
    }

    private fun updateState(transform: (CreateMaterialUiState) -> CreateMaterialUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            updated.copy(
                validation = validate(updated, updated.hasTriedSubmit)
            )
        }
        persistRestorableState(_uiState.value)
    }

    private fun restoreUiState(): CreateMaterialUiState {
        val restored = CreateMaterialUiState(
            editingMaterialId = savedStateHandle.get<String>(KEY_EDITING_MATERIAL_ID)?.takeIf { it.isNotBlank() },
            existingFileName = savedStateHandle.get<String>(KEY_EXISTING_FILE_NAME),
            existingFileType = savedStateHandle.get<String>(KEY_EXISTING_FILE_TYPE),
            selectedFile = restoreSelectedFile(),
            title = savedStateHandle.get<String>(KEY_TITLE).orEmpty(),
            course = savedStateHandle.get<String>(KEY_COURSE).orEmpty(),
            category = savedStateHandle.get<String>(KEY_CATEGORY),
            description = savedStateHandle.get<String>(KEY_DESCRIPTION).orEmpty(),
            uploaderFaculty = savedStateHandle.get<String>(KEY_UPLOADER_FACULTY).orEmpty(),
            scannedPages = restoreScannedPages(),
            pendingCropPage = restorePage(PENDING_CROP_PAGE_PREFIX),
            isPendingCropNewPage = savedStateHandle.get<Boolean>(KEY_IS_PENDING_CROP_NEW_PAGE) ?: false,
            hasTriedSubmit = savedStateHandle.get<Boolean>(KEY_HAS_TRIED_SUBMIT) ?: false,
            editLoadFailed = savedStateHandle.get<Boolean>(KEY_EDIT_LOAD_FAILED) ?: false,
            createdMaterialId = savedStateHandle.get<String>(KEY_CREATED_MATERIAL_ID)
        )

        return restored.copy(validation = validate(restored, restored.hasTriedSubmit))
    }

    private fun persistRestorableState(state: CreateMaterialUiState) {
        savedStateHandle[KEY_EXISTING_FILE_NAME] = state.existingFileName
        savedStateHandle[KEY_EXISTING_FILE_TYPE] = state.existingFileType
        savedStateHandle[KEY_TITLE] = state.title
        savedStateHandle[KEY_COURSE] = state.course
        savedStateHandle[KEY_CATEGORY] = state.category
        savedStateHandle[KEY_DESCRIPTION] = state.description
        savedStateHandle[KEY_UPLOADER_FACULTY] = state.uploaderFaculty
        savedStateHandle[KEY_HAS_TRIED_SUBMIT] = state.hasTriedSubmit
        savedStateHandle[KEY_EDIT_LOAD_FAILED] = state.editLoadFailed
        savedStateHandle[KEY_CREATED_MATERIAL_ID] = state.createdMaterialId
        savedStateHandle[KEY_IS_PENDING_CROP_NEW_PAGE] = state.isPendingCropNewPage

        persistSelectedFile(state.selectedFile)
        persistScannedPages(state.scannedPages)
        persistPage(PENDING_CROP_PAGE_PREFIX, state.pendingCropPage)
    }

    private fun restoreSelectedFile(): SelectedMaterialFile? {
        val uri = savedStateHandle.get<String>(KEY_SELECTED_FILE_URI)?.let(Uri::parse)
        val name = savedStateHandle.get<String>(KEY_SELECTED_FILE_NAME)
        return if (uri != null && name != null) {
            SelectedMaterialFile(
                uri = uri,
                name = name,
                mimeType = savedStateHandle.get<String>(KEY_SELECTED_FILE_MIME_TYPE)
            )
        } else {
            null
        }
    }

    private fun persistSelectedFile(file: SelectedMaterialFile?) {
        if (file == null) {
            savedStateHandle.remove<String>(KEY_SELECTED_FILE_URI)
            savedStateHandle.remove<String>(KEY_SELECTED_FILE_NAME)
            savedStateHandle.remove<String>(KEY_SELECTED_FILE_MIME_TYPE)
            return
        }

        savedStateHandle[KEY_SELECTED_FILE_URI] = file.uri.toString()
        savedStateHandle[KEY_SELECTED_FILE_NAME] = file.name
        savedStateHandle[KEY_SELECTED_FILE_MIME_TYPE] = file.mimeType
    }

    private fun restoreScannedPages(): List<ScannedMaterialPage> {
        val files = savedStateHandle.get<ArrayList<String>>(KEY_SCANNED_PAGE_FILES).orEmpty()
        val contentUris = savedStateHandle.get<ArrayList<String>>(KEY_SCANNED_PAGE_CONTENT_URIS).orEmpty()
        val originalFiles = savedStateHandle.get<ArrayList<String>>(KEY_SCANNED_PAGE_ORIGINAL_FILES).orEmpty()
        val crops = savedStateHandle.get<ArrayList<String>>(KEY_SCANNED_PAGE_CROPS).orEmpty()
        val versions = savedStateHandle.get<ArrayList<String>>(KEY_SCANNED_PAGE_VERSIONS).orEmpty()

        return files.mapIndexedNotNull { index, filePath ->
            restorePage(
                filePath = filePath,
                contentUri = contentUris.getOrNull(index),
                originalFilePath = originalFiles.getOrNull(index),
                crop = crops.getOrNull(index),
                version = versions.getOrNull(index)
            )
        }
    }

    private fun persistScannedPages(pages: List<ScannedMaterialPage>) {
        if (pages.isEmpty()) {
            savedStateHandle.remove<ArrayList<String>>(KEY_SCANNED_PAGE_FILES)
            savedStateHandle.remove<ArrayList<String>>(KEY_SCANNED_PAGE_CONTENT_URIS)
            savedStateHandle.remove<ArrayList<String>>(KEY_SCANNED_PAGE_ORIGINAL_FILES)
            savedStateHandle.remove<ArrayList<String>>(KEY_SCANNED_PAGE_CROPS)
            savedStateHandle.remove<ArrayList<String>>(KEY_SCANNED_PAGE_VERSIONS)
            return
        }

        savedStateHandle[KEY_SCANNED_PAGE_FILES] = ArrayList(pages.map { it.file.absolutePath })
        savedStateHandle[KEY_SCANNED_PAGE_CONTENT_URIS] = ArrayList(pages.map { it.contentUri.toString() })
        savedStateHandle[KEY_SCANNED_PAGE_ORIGINAL_FILES] = ArrayList(pages.map { it.originalFile.absolutePath })
        savedStateHandle[KEY_SCANNED_PAGE_CROPS] = ArrayList(pages.map { it.cropSelection.toSavedString() })
        savedStateHandle[KEY_SCANNED_PAGE_VERSIONS] = ArrayList(pages.map { it.version.toString() })
    }

    private fun restorePage(prefix: String): ScannedMaterialPage? =
        restorePage(
            filePath = savedStateHandle.get<String>("${prefix}_file"),
            contentUri = savedStateHandle.get<String>("${prefix}_content_uri"),
            originalFilePath = savedStateHandle.get<String>("${prefix}_original_file"),
            crop = savedStateHandle.get<String>("${prefix}_crop"),
            version = savedStateHandle.get<String>("${prefix}_version")
        )

    private fun restorePage(
        filePath: String?,
        contentUri: String?,
        originalFilePath: String?,
        crop: String?,
        version: String?
    ): ScannedMaterialPage? {
        if (filePath == null || contentUri == null) return null

        val file = File(filePath)
        val originalFile = File(originalFilePath ?: filePath)
        if (!file.exists() || !originalFile.exists()) return null

        return ScannedMaterialPage(
            file = file,
            contentUri = Uri.parse(contentUri),
            originalFile = originalFile,
            cropSelection = crop.toScanCropSelection(),
            version = version?.toLongOrNull() ?: 0L
        )
    }

    private fun persistPage(prefix: String, page: ScannedMaterialPage?) {
        if (page == null) {
            savedStateHandle.remove<String>("${prefix}_file")
            savedStateHandle.remove<String>("${prefix}_content_uri")
            savedStateHandle.remove<String>("${prefix}_original_file")
            savedStateHandle.remove<String>("${prefix}_crop")
            savedStateHandle.remove<String>("${prefix}_version")
            return
        }

        savedStateHandle["${prefix}_file"] = page.file.absolutePath
        savedStateHandle["${prefix}_content_uri"] = page.contentUri.toString()
        savedStateHandle["${prefix}_original_file"] = page.originalFile.absolutePath
        savedStateHandle["${prefix}_crop"] = page.cropSelection.toSavedString()
        savedStateHandle["${prefix}_version"] = page.version.toString()
    }

    private fun validate(
        state: CreateMaterialUiState,
        showErrors: Boolean
    ): CreateMaterialValidationState {
        val hasMaterialSource = state.selectedFile != null ||
            state.scannedPages.isNotEmpty() ||
            (state.isEditMode && state.existingFileName != null)
        val fileError = when {
            state.selectedFile != null && !isSupportedMaterialMimeType(state.selectedFile.mimeType) ->
                MaterialFileError.UNSUPPORTED_TYPE

            !hasMaterialSource -> MaterialFileError.REQUIRED
            else -> null
        }

        return CreateMaterialValidationState(
            isValid = fileError == null &&
                state.title.isNotBlank() &&
                state.course.isNotBlank() &&
                state.category != null,
            fileError = if (showErrors) fileError else null,
            isTitleMissing = showErrors && state.title.isBlank(),
            isCourseMissing = showErrors && state.course.isBlank(),
            isCategoryMissing = showErrors && state.category == null
        )
    }

    private fun isSupportedMaterialMimeType(mimeType: String?): Boolean =
        mimeType == "application/pdf" || mimeType?.startsWith("image/") == true

    private suspend fun createPdfFromScannedPages(): Boolean {
        val pages = uiState.value.scannedPages
        if (pages.isEmpty()) return true

        _uiState.update { it.copy(isCreatingPdf = true, scanCreationFailed = false) }
        val generatedPdf = withContext(ioDispatcher) { createScannedMaterialPdf(pages) }

        if (generatedPdf == null) {
            _uiState.update { state ->
                state.copy(isCreatingPdf = false, scanCreationFailed = true)
            }
            return false
        }

        pages.forEach { scanFileManager.delete(it) }
        updateState { state ->
            state.copy(
                selectedFile = SelectedMaterialFile(
                    uri = generatedPdf.uri,
                    name = generatedPdf.name,
                    mimeType = generatedPdf.mimeType
                ),
                scannedPages = emptyList(),
                scanCreationFailed = false,
                isCreatingPdf = false
            )
        }
        return true
    }

    private fun ScannedMaterialPage.hasSameScanIdentity(other: ScannedMaterialPage): Boolean =
        originalFile == other.originalFile

    private fun ScanCropSelection?.toSavedString(): String = this?.let { selection ->
        listOf(
            selection.topLeft.x,
            selection.topLeft.y,
            selection.topRight.x,
            selection.topRight.y,
            selection.bottomRight.x,
            selection.bottomRight.y,
            selection.bottomLeft.x,
            selection.bottomLeft.y
        ).joinToString(separator = ",")
    }.orEmpty()

    private fun String?.toScanCropSelection(): ScanCropSelection? {
        val values = this
            ?.takeIf { it.isNotBlank() }
            ?.split(",")
            ?.mapNotNull(String::toFloatOrNull)
            ?: return null
        if (values.size != SCAN_CROP_VALUE_COUNT) return null

        return ScanCropSelection(
            topLeft = ScanCropPoint(values[0], values[1]),
            topRight = ScanCropPoint(values[2], values[3]),
            bottomRight = ScanCropPoint(values[4], values[5]),
            bottomLeft = ScanCropPoint(values[6], values[7])
        )
    }

    private companion object {
        const val KEY_EDITING_MATERIAL_ID = "materialId"
        const val KEY_EXISTING_FILE_NAME = "create_material_existing_file_name"
        const val KEY_EXISTING_FILE_TYPE = "create_material_existing_file_type"
        const val KEY_TITLE = "create_material_title"
        const val KEY_COURSE = "create_material_course"
        const val KEY_CATEGORY = "create_material_category"
        const val KEY_DESCRIPTION = "create_material_description"
        const val KEY_UPLOADER_FACULTY = "create_material_uploader_faculty"
        const val KEY_HAS_TRIED_SUBMIT = "create_material_has_tried_submit"
        const val KEY_EDIT_LOAD_FAILED = "create_material_edit_load_failed"
        const val KEY_CREATED_MATERIAL_ID = "create_material_created_material_id"
        const val KEY_IS_PENDING_CROP_NEW_PAGE = "create_material_is_pending_crop_new_page"

        const val KEY_SELECTED_FILE_URI = "create_material_selected_file_uri"
        const val KEY_SELECTED_FILE_NAME = "create_material_selected_file_name"
        const val KEY_SELECTED_FILE_MIME_TYPE = "create_material_selected_file_mime_type"

        const val KEY_SCANNED_PAGE_FILES = "create_material_scanned_page_files"
        const val KEY_SCANNED_PAGE_CONTENT_URIS = "create_material_scanned_page_content_uris"
        const val KEY_SCANNED_PAGE_ORIGINAL_FILES = "create_material_scanned_page_original_files"
        const val KEY_SCANNED_PAGE_CROPS = "create_material_scanned_page_crops"
        const val KEY_SCANNED_PAGE_VERSIONS = "create_material_scanned_page_versions"

        const val PENDING_SCAN_PAGE_PREFIX = "create_material_pending_scan_page"
        const val PENDING_CROP_PAGE_PREFIX = "create_material_pending_crop_page"
        const val SCAN_CROP_VALUE_COUNT = 8
    }
}

private fun CreateMaterialUiState.prefillFrom(material: MaterialPreview): CreateMaterialUiState =
    copy(
        existingFileName = material.fileName,
        existingFileType = material.fileFormat,
        selectedFile = null,
        scannedPages = emptyList(),
        title = material.title,
        course = material.course,
        category = material.category,
        description = material.description,
        uploaderFaculty = material.uploaderFaculty,
        scanCreationFailed = false,
        scanCropFailed = false,
        hasTriedSubmit = false
    )

private fun CreateMaterialUiState.toCreateMaterialRequest(): CreateMaterialRequest? {
    val file = selectedFile ?: return null
    val categoryValue = category ?: return null

    return CreateMaterialRequest(
        title = title.trim(),
        course = course.trim(),
        category = categoryValue,
        description = description.trim(),
        uploaderFaculty = uploaderFaculty.trim(),
        file = CreateMaterialFile(
            uri = file.uri.toString(),
            name = file.name,
            mimeType = file.mimeType
        )
    )
}

private fun CreateMaterialUiState.toUpdateMaterialRequest(): UpdateMaterialRequest? {
    val categoryValue = category ?: return null
    val replacementFile = selectedFile?.let { file ->
        CreateMaterialFile(
            uri = file.uri.toString(),
            name = file.name,
            mimeType = file.mimeType
        )
    }

    return UpdateMaterialRequest(
        title = title.trim(),
        course = course.trim(),
        category = categoryValue,
        description = description.trim(),
        uploaderFaculty = uploaderFaculty.trim(),
        file = replacementFile
    )
}
