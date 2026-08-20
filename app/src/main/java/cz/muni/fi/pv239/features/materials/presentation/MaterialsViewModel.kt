package cz.muni.fi.pv239.features.materials.presentation

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.Download
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.features.materials.data.FirebaseMaterialsRepository
import cz.muni.fi.pv239.features.materials.data.MaterialsLocalFileStore
import cz.muni.fi.pv239.features.materials.data.SeedData
import cz.muni.fi.pv239.features.materials.data.model.Material
import cz.muni.fi.pv239.features.materials.domain.MaterialsRepository
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilters
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStat
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStatType
import cz.muni.fi.pv239.features.materials.domain.model.StudyMaterial
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialStatUiModel
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialsUiState
import cz.muni.fi.pv239.features.materials.presentation.model.StudyMaterialUiModel
import cz.muni.fi.pv239.ui.theme.Blue500
import cz.muni.fi.pv239.ui.theme.Green500
import cz.muni.fi.pv239.ui.theme.Purple500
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

private const val MATERIALS_PAGE_SIZE = 4

sealed interface MaterialsUiEvent {
    data object FileNotAvailable : MaterialsUiEvent
}

@HiltViewModel
class MaterialsViewModel @Inject constructor(
    private val repository: MaterialsRepository,
    private val fileStore: MaterialsLocalFileStore,
    private val auth: FirebaseAuth,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaterialsUiState())
    val uiState: StateFlow<MaterialsUiState> = _uiState.asStateFlow()

    private val _events = Channel<MaterialsUiEvent>(Channel.BUFFERED)
    val events: Flow<MaterialsUiEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            refresh(showLoading = true)
        }
    }

    private suspend fun seedIfNeeded() {
        val firebaseRepo = repository as? FirebaseMaterialsRepository ?: return
        if (auth.currentUser == null) return
        firebaseRepo.seedIfEmpty(SeedData.MATERIALS)
    }

    fun onDownload(context: Context, materialId: String) {
        try {
            fileStore.openFile(context, materialId)
        } catch (_: FileNotFoundException) {
            _events.trySend(MaterialsUiEvent.FileNotAvailable)
        }
    }

    fun refreshAsync() {
        viewModelScope.launch { refresh() }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            loadFirstPage(query, uiState.value.toMaterialFilters())
        }
    }

    fun onClearSearchClick() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategories = emptySet(),
                selectedFileFormats = emptySet()
            )
        }
        viewModelScope.launch {
            loadFirstPage(query = "", filters = MaterialFilters())
        }
    }

    fun onFiltersApplied(categories: Set<String>, fileFormats: Set<String>) {
        _uiState.update {
            it.copy(
                selectedCategories = categories,
                selectedFileFormats = fileFormats
            )
        }
        viewModelScope.launch {
            val currentState = uiState.value
            loadFirstPage(
                query = currentState.searchQuery,
                filters = currentState.toMaterialFilters()
            )
        }
    }

    fun onLoadMore() {
        val currentState = uiState.value
        val pageToken = currentState.nextPageToken ?: return
        if (currentState.isLoadingMore) return

        _uiState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            try {
                val page = repository.getStudyMaterials(
                    query = currentState.searchQuery,
                    filters = currentState.toMaterialFilters(),
                    pageToken = pageToken,
                    pageSize = MATERIALS_PAGE_SIZE
                )
                _uiState.update {
                    it.copy(
                        studyMaterials = it.studyMaterials + page.items.map { material ->
                            material.toUiModel(isFileAvailable = fileStore.fileFor(material.id) != null)
                        },
                        nextPageToken = page.nextPageToken,
                        hasLoadError = false
                    )
                }
            } catch (exception: Exception) {
                exception.throwIfCancellation()
                _uiState.update { it.copy(hasLoadError = true) }
            } finally {
                _uiState.update { it.copy(isLoadingMore = false) }
            }
        }
    }

    suspend fun refresh(showLoading: Boolean = false) {
        val currentState = uiState.value
        val query = currentState.searchQuery
        val filters = currentState.toMaterialFilters()
        val shouldShowLoading = showLoading && currentState.studyMaterials.isEmpty()

        if (shouldShowLoading) {
            _uiState.update { it.copy(isLoading = true) }
        }

        try {
            seedIfNeeded()
            val stats = repository.getMaterialStats().map(MaterialStat::toUiModel)
            val filterOptions = repository.getMaterialFilterOptions()
            val page = loadPage(query, filters, pageToken = null)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    materialStats = stats,
                    studyMaterials = page.items,
                    availableCategories = filterOptions.categories,
                    availableFileFormats = filterOptions.fileFormats,
                    nextPageToken = page.nextPageToken,
                    hasLoadError = false
                )
            }
        } catch (exception: Exception) {
            exception.throwIfCancellation()
            _uiState.update { it.copy(hasLoadError = true) }
        } finally {
            if (shouldShowLoading) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun loadFirstPage(query: String, filters: MaterialFilters) {
        try {
            val page = loadPage(query, filters, pageToken = null)
            _uiState.update {
                it.copy(
                    studyMaterials = page.items,
                    nextPageToken = page.nextPageToken,
                    isLoadingMore = false,
                    hasLoadError = false
                )
            }
        } catch (exception: Exception) {
            exception.throwIfCancellation()
            _uiState.update {
                it.copy(
                    studyMaterials = emptyList(),
                    nextPageToken = null,
                    isLoadingMore = false,
                    hasLoadError = true
                )
            }
        }
    }

    private suspend fun loadPage(
        query: String,
        filters: MaterialFilters,
        pageToken: String?
    ): LoadedPage {
        val page = repository.getStudyMaterials(
            query = query,
            filters = filters,
            pageToken = pageToken,
            pageSize = MATERIALS_PAGE_SIZE
        )
        return LoadedPage(
            items = page.items.map { material ->
                material.toUiModel(isFileAvailable = fileStore.fileFor(material.id) != null)
            },
            nextPageToken = page.nextPageToken
        )
    }

    private data class LoadedPage(
        val items: List<StudyMaterialUiModel>,
        val nextPageToken: String?
    )
}

private fun MaterialsUiState.toMaterialFilters(): MaterialFilters =
    MaterialFilters(
        categories = selectedCategories,
        fileFormats = selectedFileFormats
    )

private fun Exception.throwIfCancellation() {
    if (this is CancellationException) throw this
}

private fun MaterialStat.toUiModel(): MaterialStatUiModel {
    val (icon, iconTint) = when (type) {
        MaterialStatType.PDF -> Icons.Outlined.Description to Blue500
        MaterialStatType.PHOTO -> Icons.Outlined.Image to Purple500
        MaterialStatType.DOWNLOAD -> Icons.Rounded.Download to Green500
    }

    return MaterialStatUiModel(
        value = value,
        label = label,
        icon = icon,
        iconTint = iconTint
    )
}

private fun StudyMaterial.toUiModel(isFileAvailable: Boolean): StudyMaterialUiModel =
    StudyMaterialUiModel(
        id = id,
        title = title,
        category = category,
        description = description,
        course = course,
        fileFormat = fileFormat,
        updatedAt = updatedAt,
        isFileAvailable = isFileAvailable
    )
