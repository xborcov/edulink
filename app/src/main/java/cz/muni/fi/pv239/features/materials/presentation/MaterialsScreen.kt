package cz.muni.fi.pv239.features.materials.presentation

import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialsEmptyState
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialsErrorState
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialsLoadingSkeleton
import cz.muni.fi.pv239.features.materials.presentation.components.MaterialStatCard
import cz.muni.fi.pv239.features.materials.presentation.components.StudyMaterialCard
import cz.muni.fi.pv239.features.materials.presentation.components.StudyMaterialSkeletonCard
import cz.muni.fi.pv239.features.materials.presentation.mock.MaterialsMockDataProvider
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialStatUiModel
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialsUiState
import cz.muni.fi.pv239.features.materials.presentation.model.StudyMaterialUiModel
import cz.muni.fi.pv239.ui.components.EduLinkFilterGroup
import cz.muni.fi.pv239.ui.components.EduLinkFilterOption
import cz.muni.fi.pv239.ui.components.EduLinkFilterSheet
import cz.muni.fi.pv239.ui.components.EduLinkHeading
import cz.muni.fi.pv239.ui.components.EduLinkLazyTopBarScreen
import cz.muni.fi.pv239.ui.components.EduLinkLoadMoreButton
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.EduLinkSearchBar
import cz.muni.fi.pv239.ui.components.rememberEduLinkRefreshState
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.EduLinkTheme
import dagger.hilt.android.internal.lifecycle.HiltViewModelFactory

private const val MATERIAL_CATEGORY_FILTER_GROUP_ID = "category"
private const val MATERIAL_FILE_FORMAT_FILTER_GROUP_ID = "file_format"
private const val MATERIALS_LOAD_MORE_SKELETON_COUNT = 2

@Composable
fun MaterialsScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onPreviewMaterial: (String) -> Unit = {},
    onUploadMaterial: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    viewModel: MaterialsViewModel = materialsViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val refreshState = rememberEduLinkRefreshState {
        viewModel.refresh()
    }
    var isFilterSheetVisible by rememberSaveable { mutableStateOf(false) }

    val fileNotAvailableText = stringResource(R.string.materials_file_not_available)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                MaterialsUiEvent.FileNotAvailable ->
                    Toast.makeText(context, fileNotAvailableText, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAsync()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    MaterialsScreenContent(
        contentPadding = contentPadding,
        modifier = modifier,
        uiState = uiState,
        isRefreshing = refreshState.isRefreshing,
        onRefresh = refreshState::refresh,
        onPreviewMaterial = onPreviewMaterial,
        onUploadMaterial = onUploadMaterial,
        onLoadMore = viewModel::onLoadMore,
        onRetry = viewModel::refreshAsync,
        onDownloadMaterial = { materialId -> viewModel.onDownload(context, materialId) },
        onFilterClick = { isFilterSheetVisible = true },
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onClearSearch = viewModel::onClearSearchClick,
        onMenuClick = onMenuClick
    )

    if (isFilterSheetVisible) {
        MaterialsFilterSheet(
            uiState = uiState,
            onApplyFilters = viewModel::onFiltersApplied,
            onDismiss = { isFilterSheetVisible = false }
        )
    }
}

@Composable
private fun materialsViewModel(): MaterialsViewModel {
    val context = LocalContext.current
    val activity = context.findActivity()
        ?: error("MaterialsScreen requires a ComponentActivity context for Hilt ViewModel creation.")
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
private fun MaterialsScreenContent(
    contentPadding: PaddingValues,
    uiState: MaterialsUiState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onPreviewMaterial: (String) -> Unit = {},
    onUploadMaterial: () -> Unit = {},
    onLoadMore: () -> Unit = {},
    onRetry: () -> Unit = {},
    onDownloadMaterial: (String) -> Unit = {},
    onFilterClick: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onMenuClick: () -> Unit = {}
) {
    EduLinkLazyTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        onMenuClick = onMenuClick
    ) {
        headingItem()
        searchItem(
            uiState = uiState,
            onSearchQueryChange = onSearchQueryChange,
            onUploadMaterial = onUploadMaterial,
            onFilterClick = onFilterClick
        )

        if (uiState.shouldShowLoadingSkeleton) {
            loadingSkeletonItem()
            return@EduLinkLazyTopBarScreen
        }

        if (uiState.hasLoadError) {
            loadErrorItem(onRetry = onRetry)
            if (uiState.studyMaterials.isEmpty()) {
                return@EduLinkLazyTopBarScreen
            }
        }

        statsItem(uiState.materialStats)

        if (uiState.isEmpty) {
            emptyStateItem(
                uiState = uiState,
                onClearSearch = onClearSearch,
                onUploadMaterial = onUploadMaterial
            )
            return@EduLinkLazyTopBarScreen
        }

        studyMaterialItems(
            materials = uiState.studyMaterials,
            onPreviewMaterial = onPreviewMaterial,
            onDownloadMaterial = onDownloadMaterial
        )
        loadMoreFooterItems(uiState = uiState, onLoadMore = onLoadMore)
    }
}

private fun LazyListScope.headingItem() {
    item {
        EduLinkHeading(
            title = stringResource(R.string.materials_title),
            subtitle = stringResource(R.string.materials_subtitle)
        )
    }
}

private fun LazyListScope.searchItem(
    uiState: MaterialsUiState,
    onSearchQueryChange: (String) -> Unit,
    onUploadMaterial: () -> Unit,
    onFilterClick: () -> Unit
) {
    item {
        MaterialsSearchSection(
            searchQuery = uiState.searchQuery,
            activeFilterCount = uiState.activeFilterCount,
            onSearchQueryChange = onSearchQueryChange,
            onUploadMaterial = onUploadMaterial,
            onFilterClick = onFilterClick
        )
    }
}

private fun LazyListScope.loadingSkeletonItem() {
    item { MaterialsLoadingSkeleton() }
}

private fun LazyListScope.loadErrorItem(onRetry: () -> Unit) {
    item {
        MaterialsErrorState(onRetry = onRetry)
    }
}

private fun LazyListScope.statsItem(stats: List<MaterialStatUiModel>) {
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            stats.forEach { stat ->
                MaterialStatCard(
                    modifier = Modifier.weight(1f),
                    value = stat.value,
                    label = stat.label,
                    icon = stat.icon,
                    iconTint = stat.iconTint
                )
            }
        }
    }
}

private fun LazyListScope.emptyStateItem(
    uiState: MaterialsUiState,
    onClearSearch: () -> Unit,
    onUploadMaterial: () -> Unit
) {
    item {
        MaterialsEmptyState(
            isSearchResult = uiState.isFilteredResult,
            onClearSearch = onClearSearch,
            onUploadMaterial = onUploadMaterial
        )
    }
}

private fun LazyListScope.studyMaterialItems(
    materials: List<StudyMaterialUiModel>,
    onPreviewMaterial: (String) -> Unit,
    onDownloadMaterial: (String) -> Unit
) {
    items(items = materials, key = { it.id }) { material ->
        StudyMaterialCard(
            material = material,
            onDownloadClick = { onDownloadMaterial(material.id) },
            onPreviewClick = { onPreviewMaterial(material.id) }
        )
    }
}

private fun LazyListScope.loadMoreFooterItems(
    uiState: MaterialsUiState,
    onLoadMore: () -> Unit
) {
    when {
        uiState.isLoadingMore -> items(MATERIALS_LOAD_MORE_SKELETON_COUNT) {
            StudyMaterialSkeletonCard()
        }

        uiState.canLoadMore -> item {
            EduLinkLoadMoreButton(
                text = stringResource(R.string.load_more_materials),
                onClick = onLoadMore
            )
        }
    }
}

private tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun MaterialsSearchSection(
    searchQuery: String,
    activeFilterCount: Int,
    onSearchQueryChange: (String) -> Unit,
    onUploadMaterial: () -> Unit,
    onFilterClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
    ) {
        EduLinkSearchBar(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = stringResource(R.string.materials_search_placeholder),
            activeFilterCount = activeFilterCount,
            filterContentDescription = stringResource(R.string.filters_open),
            onFilterClick = onFilterClick
        )

        EduLinkPrimaryButton(
            text = stringResource(R.string.materials_upload),
            onClick = onUploadMaterial,
            icon = Icons.Rounded.FileUpload
        )
    }
}

@Composable
private fun MaterialsFilterSheet(
    uiState: MaterialsUiState,
    onApplyFilters: (categories: Set<String>, fileFormats: Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategories by remember(uiState.selectedCategories) {
        mutableStateOf(uiState.selectedCategories)
    }
    var selectedFileFormats by remember(uiState.selectedFileFormats) {
        mutableStateOf(uiState.selectedFileFormats)
    }

    EduLinkFilterSheet(
        title = stringResource(R.string.materials_filters_title),
        subtitle = stringResource(R.string.materials_filters_subtitle),
        groups = listOf(
            EduLinkFilterGroup(
                id = MATERIAL_CATEGORY_FILTER_GROUP_ID,
                title = stringResource(R.string.materials_filters_category),
                options = uiState.availableCategories.map { category ->
                    EduLinkFilterOption(id = category, label = category)
                }
            ),
            EduLinkFilterGroup(
                id = MATERIAL_FILE_FORMAT_FILTER_GROUP_ID,
                title = stringResource(R.string.materials_filters_file_format),
                options = uiState.availableFileFormats.map { fileFormat ->
                    EduLinkFilterOption(id = fileFormat, label = fileFormat)
                }
            )
        ),
        selectedOptionIds = mapOf(
            MATERIAL_CATEGORY_FILTER_GROUP_ID to selectedCategories,
            MATERIAL_FILE_FORMAT_FILTER_GROUP_ID to selectedFileFormats
        ),
        applyText = stringResource(R.string.filters_apply),
        clearText = stringResource(R.string.filters_clear),
        closeContentDescription = stringResource(R.string.general_close),
        onOptionClick = { groupId, optionId ->
            when (groupId) {
                MATERIAL_CATEGORY_FILTER_GROUP_ID -> {
                    selectedCategories = selectedCategories.toggle(optionId)
                }

                MATERIAL_FILE_FORMAT_FILTER_GROUP_ID -> {
                    selectedFileFormats = selectedFileFormats.toggle(optionId)
                }
            }
        },
        onClearClick = {
            selectedCategories = emptySet()
            selectedFileFormats = emptySet()
        },
        onApplyClick = {
            onApplyFilters(selectedCategories, selectedFileFormats)
            onDismiss()
        },
        onDismissRequest = onDismiss
    )
}

private fun Set<String>.toggle(value: String): Set<String> =
    if (value in this) this - value else this + value

@Preview(showBackground = true)
@Composable
private fun MaterialsScreenPreview() {
    EduLinkTheme {
        MaterialsScreenContent(
            contentPadding = PaddingValues(),
            uiState = MaterialsUiState(
                materialStats = MaterialsMockDataProvider.getMaterialStats(),
                studyMaterials = MaterialsMockDataProvider.getStudyMaterials()
            ),
            isRefreshing = false,
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MaterialsLoadingPreview() {
    EduLinkTheme {
        MaterialsScreenContent(
            contentPadding = PaddingValues(),
            uiState = MaterialsUiState(isLoading = true),
            isRefreshing = false,
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MaterialsEmptySearchPreview() {
    EduLinkTheme {
        MaterialsScreenContent(
            contentPadding = PaddingValues(),
            uiState = MaterialsUiState(
                searchQuery = "biológia",
                materialStats = MaterialsMockDataProvider.getMaterialStats()
            ),
            isRefreshing = false,
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MaterialsErrorPreview() {
    EduLinkTheme {
        MaterialsScreenContent(
            contentPadding = PaddingValues(),
            uiState = MaterialsUiState(hasLoadError = true),
            isRefreshing = false,
            onRefresh = {}
        )
    }
}
