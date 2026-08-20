package cz.muni.fi.pv239.features.materials.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.features.materials.data.MaterialsLocalFileStore
import cz.muni.fi.pv239.features.materials.domain.MaterialsRepository
import cz.muni.fi.pv239.features.materials.domain.model.MaterialPreview
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialPreviewUiModel
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialPreviewUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.FileNotFoundException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MaterialPreviewUiEvent {
    data object FileNotAvailable : MaterialPreviewUiEvent
    data object Deleted : MaterialPreviewUiEvent
    data object DeleteFailed : MaterialPreviewUiEvent
}

@HiltViewModel
class MaterialPreviewViewModel @Inject constructor(
    private val repository: MaterialsRepository,
    private val fileStore: MaterialsLocalFileStore,
    private val auth: FirebaseAuth,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaterialPreviewUiState())
    val uiState: StateFlow<MaterialPreviewUiState> = _uiState.asStateFlow()

    private val _events = Channel<MaterialPreviewUiEvent>(Channel.BUFFERED)
    val events: Flow<MaterialPreviewUiEvent> = _events.receiveAsFlow()

    fun onDownload(context: Context, materialId: String) {
        try {
            fileStore.openFile(context, materialId)
        } catch (_: FileNotFoundException) {
            _events.trySend(MaterialPreviewUiEvent.FileNotAvailable)
        }
    }

    fun onDelete() {
        val material = uiState.value.material ?: return
        if (uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            try {
                repository.deleteMaterial(material.id)
                _events.trySend(MaterialPreviewUiEvent.Deleted)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.update { it.copy(isDeleting = false) }
                _events.trySend(MaterialPreviewUiEvent.DeleteFailed)
            }
        }
    }

    fun loadMaterial(materialId: String) {
        val normalizedMaterialId = materialId.trim()

        if (normalizedMaterialId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    material = null,
                    isNotFound = true,
                    isOwner = false
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    material = null,
                    isNotFound = false,
                    isOwner = false
                )
            }

            val material = runCatching {
                repository.getMaterialPreview(normalizedMaterialId)?.toUiModel()
            }.getOrNull()
            val currentUid = auth.currentUser?.uid

            _uiState.update {
                MaterialPreviewUiState(
                    isLoading = false,
                    material = material,
                    isNotFound = material == null,
                    isOwner = material != null &&
                        material.uploaderId.isNotBlank() &&
                        material.uploaderId == currentUid
                )
            }
        }
    }
}

private fun MaterialPreview.toUiModel(): MaterialPreviewUiModel =
    MaterialPreviewUiModel(
        id = id,
        title = title,
        category = category,
        description = description,
        course = course,
        fileName = fileName,
        fileFormat = fileFormat,
        updatedAt = updatedAt,
        uploaderId = uploaderId,
        uploaderName = uploaderName,
        uploaderFaculty = uploaderFaculty
    )
