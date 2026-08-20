package cz.muni.fi.pv239.features.materials.presentation.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class MaterialsUiState(
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val materialStats: List<MaterialStatUiModel> = emptyList(),
    val studyMaterials: List<StudyMaterialUiModel> = emptyList(),
    val availableCategories: List<String> = emptyList(),
    val availableFileFormats: List<String> = emptyList(),
    val selectedCategories: Set<String> = emptySet(),
    val selectedFileFormats: Set<String> = emptySet(),
    val nextPageToken: String? = null,
    val isLoadingMore: Boolean = false,
    val hasLoadError: Boolean = false
) {
    val hasSearchQuery: Boolean
        get() = searchQuery.isNotBlank()

    val hasActiveFilters: Boolean
        get() = selectedCategories.isNotEmpty() || selectedFileFormats.isNotEmpty()

    val activeFilterCount: Int
        get() = selectedCategories.size + selectedFileFormats.size

    val isFilteredResult: Boolean
        get() = hasSearchQuery || hasActiveFilters

    val isEmpty: Boolean
        get() = !isLoading && studyMaterials.isEmpty()

    val shouldShowLoadingSkeleton: Boolean
        get() = isLoading && studyMaterials.isEmpty()

    val canLoadMore: Boolean
        get() = nextPageToken != null
}

@Immutable
data class MaterialStatUiModel(
    val value: String,
    val label: String,
    val icon: ImageVector,
    val iconTint: Color
)

@Immutable
data class StudyMaterialUiModel(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val course: String,
    val fileFormat: String,
    val updatedAt: String,
    val isFileAvailable: Boolean = false
)

@Immutable
data class MaterialPreviewUiModel(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val course: String,
    val fileName: String,
    val fileFormat: String,
    val updatedAt: String,
    val uploaderId: String,
    val uploaderName: String,
    val uploaderFaculty: String
)

@Immutable
data class MaterialPreviewUiState(
    val isLoading: Boolean = true,
    val material: MaterialPreviewUiModel? = null,
    val isNotFound: Boolean = false,
    val isOwner: Boolean = false,
    val isDeleting: Boolean = false
)
