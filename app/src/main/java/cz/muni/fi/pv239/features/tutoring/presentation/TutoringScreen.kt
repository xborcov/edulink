package cz.muni.fi.pv239.features.tutoring.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.features.tutoring.presentation.components.TutoringFilterSheet
import cz.muni.fi.pv239.features.tutoring.presentation.components.TutoringPostCard
import cz.muni.fi.pv239.features.tutoring.presentation.components.TutoringSessionCard
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringFilterState
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringPostUiModel
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringSessionUiModel
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringUiState
import cz.muni.fi.pv239.features.tutoring.presentation.viewmodel.TutoringViewModel
import cz.muni.fi.pv239.ui.components.EduLinkEmptyState
import cz.muni.fi.pv239.ui.components.EduLinkHeading
import cz.muni.fi.pv239.ui.components.EduLinkLazyTopBarScreen
import cz.muni.fi.pv239.ui.components.EduLinkPrimaryButton
import cz.muni.fi.pv239.ui.components.EduLinkSearchBar
import cz.muni.fi.pv239.ui.components.rememberEduLinkRefreshState
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.EduLinkTheme
import cz.muni.fi.pv239.ui.theme.Purple600
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White
import kotlinx.coroutines.delay

@Composable
fun TutoringScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onCreateOfferClick: () -> Unit,
    onCreateRequestClick: () -> Unit,
    onEditPostClick: (String) -> Unit,
    onMenuClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit,
    viewModel: TutoringViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var isFilterSheetVisible by rememberSaveable { mutableStateOf(false) }

    TutoringScreenContent(
        uiState = uiState,
        contentPadding = contentPadding,
        modifier = modifier,
        onTabSelected = viewModel::onTabSelected,
        onQueryChanged = viewModel::onQueryChanged,
        onFilterClick = { isFilterSheetVisible = true },
        onCreateOfferClick = onCreateOfferClick,
        onCreateRequestClick = onCreateRequestClick,
        onEditPostClick = onEditPostClick,
        onReserveClick = viewModel::reserve,
        onSaveToCalendar = { id -> viewModel.saveSessionToCalendar(id, context) },
        onCancelSession = viewModel::cancelSession,
        onCompleteSession = viewModel::completeSession,
        onNavigateToLogin = onNavigateToLogin,
        onMenuClick = onMenuClick,
        onRefresh = {
            viewModel.refresh()
            delay(750)
        },
        onClearFilters = {
            viewModel.onQueryChanged("")
            viewModel.onFiltersApplied(TutoringFilterState())
        }
    )

    if (isFilterSheetVisible) {
        TutoringFilterSheet(
            uiState = uiState,
            onApplyFilters = { filters ->
                viewModel.onFiltersApplied(filters)
                isFilterSheetVisible = false
            },
            onDismiss = { isFilterSheetVisible = false }
        )
    }
}

@Composable
private fun TutoringScreenContent(
    uiState: TutoringUiState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onTabSelected: (Int) -> Unit,
    onQueryChanged: (String) -> Unit,
    onFilterClick: () -> Unit,
    onCreateOfferClick: () -> Unit,
    onCreateRequestClick: () -> Unit,
    onEditPostClick: (String) -> Unit,
    onReserveClick: (String, String) -> Unit,
    onSaveToCalendar: (String) -> Unit,
    onCancelSession: (String) -> Unit,
    onCompleteSession: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onMenuClick: () -> Unit,
    onRefresh: suspend () -> Unit,
    onClearFilters: () -> Unit
) {
    var searchQuery by rememberSaveable(uiState.query) { mutableStateOf(uiState.query) }
    val refreshState = rememberEduLinkRefreshState {
        delay(750)
        onRefresh()
    }

    val isFiltered = uiState.query.isNotBlank() || uiState.filters.activeCount() > 0
    val emptyOffersTitle = stringResource(R.string.tutoring_no_offers_title)
    val emptyRequestsTitle = stringResource(R.string.tutoring_no_requests_title)

    Box(modifier = Modifier.fillMaxSize()) {
        EduLinkLazyTopBarScreen(
            contentPadding = contentPadding,
            modifier = modifier,
            isRefreshing = refreshState.isRefreshing,
            onRefresh = refreshState::refresh,
            onMenuClick = onMenuClick
        ) {
            item {
                EduLinkHeading(
                    title = stringResource(R.string.tutoring_title),
                    subtitle = stringResource(R.string.tutoring_subtitle)
                )
            }

            item {
                TutoringSearchSection(
                    userId = uiState.userId,
                    selectedTabIndex = uiState.selectedTabIndex,
                    onCreateOfferClick = onCreateOfferClick,
                    onCreateRequestClick = onCreateRequestClick,
                    onNavigateToLogin = onNavigateToLogin,
                    onFilterClick = onFilterClick,
                    onValueChange = { query ->
                        searchQuery = query
                        onQueryChanged(query)
                    },
                    query = searchQuery,
                    filters = uiState.filters,
                    onClearClick = onClearFilters
                )
            }

            item {
                val tabs = listOf(
                    stringResource(R.string.tutoring_tab_offers),
                    stringResource(R.string.tutoring_tab_requests),
                    stringResource(R.string.tutoring_mine)
                )
                TutoringTabs(
                    selectedTabIndex = uiState.selectedTabIndex,
                    tabs = tabs,
                    onTabSelected = onTabSelected
                )
            }

            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(EduLinkSpacing.xLarge),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Purple600)
                    }
                }
            } else {
                when (uiState.selectedTabIndex) {
                    0 -> tutoringPostsTab(
                        posts = uiState.othersOffers,
                        userId = uiState.userId,
                        emptyTitle = emptyOffersTitle,
                        isFiltered = isFiltered,
                        onClearFilters = onClearFilters,
                        onReserveClick = onReserveClick
                    )
                    1 -> tutoringPostsTab(
                        posts = uiState.othersRequests,
                        userId = uiState.userId,
                        emptyTitle = emptyRequestsTitle,
                        isFiltered = isFiltered,
                        onClearFilters = onClearFilters,
                        onReserveClick = onReserveClick
                    )
                    2 -> userTutoringTab(
                        activeSessions = uiState.activeSessions,
                        pastSessions = uiState.pastSessions,
                        offers = uiState.userOffers,
                        requests = uiState.userRequests,
                        isSearchedOrFiltered = isFiltered,
                        onClearFilters = onClearFilters,
                        onEditPostClick = onEditPostClick,
                        onSaveToCalendar = onSaveToCalendar,
                        onCancelSession = onCancelSession,
                        onCompleteSession = onCompleteSession
                    )
                }
            }
        }

        ProcessingOverlay(isLoading = uiState.isProcessing)
    }
}


private fun LazyListScope.tutoringPostsTab(
    posts: List<TutoringPostUiModel>,
    userId: String?,
    emptyTitle: String,
    isFiltered: Boolean,
    onClearFilters: () -> Unit,
    onReserveClick: (String, String) -> Unit
) {
    if (posts.isEmpty()) {
        item {
            EduLinkEmptyState(
                title = emptyTitle,
                description = stringResource(R.string.tutoring_no_results_subtitle),
                icon = Icons.Outlined.Search,
                actionLabel = if (isFiltered) stringResource(R.string.materials_empty_clear_search) else null,
                onActionClick = onClearFilters
            )
        }
    } else {
        items(posts) { post ->
            TutoringPostCard(
                post = post,
                onReserveClick = { note -> onReserveClick(post.id, note) },
                showResponseButtons = userId != null
            )
        }
    }
}

private fun LazyListScope.userTutoringTab(
    activeSessions: List<TutoringSessionUiModel>,
    pastSessions: List<TutoringSessionUiModel>,
    offers: List<TutoringPostUiModel>,
    requests: List<TutoringPostUiModel>,
    isSearchedOrFiltered: Boolean,
    onClearFilters: () -> Unit,
    onEditPostClick: (String) -> Unit,
    onSaveToCalendar: (String) -> Unit,
    onCancelSession: (String) -> Unit,
    onCompleteSession: (String) -> Unit
) {
    val isEmpty = activeSessions.isEmpty() && pastSessions.isEmpty() && offers.isEmpty() && requests.isEmpty()

    if (isEmpty) {
        item {
            EduLinkEmptyState(
                title = if (isSearchedOrFiltered) stringResource(R.string.tutoring_no_mine_title)
                            else stringResource(R.string.tutoring_mine_empty),
                description = stringResource(R.string.tutoring_no_results_subtitle),
                actionLabel = if (isSearchedOrFiltered) stringResource(R.string.materials_empty_clear_search) else null,
                onActionClick = onClearFilters
            )
        }
    } else {
        if (activeSessions.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.tutoring_mine_sessions)) }
            items(activeSessions) { session ->
                TutoringSessionCard(
                    session = session,
                    onSaveToCalendar = { onSaveToCalendar(session.id) },
                    onCancel = { onCancelSession(session.id) },
                    onComplete = { onCompleteSession(session.id) }
                )
            }
        }

        if (offers.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.tutoring_mine_offers)) }
            items(offers) { offer ->
                TutoringPostCard(
                    post = offer,
                    isEditable = true,
                    onEditClick = { onEditPostClick(offer.id) }
                )
            }
        }

        if (requests.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.tutoring_mine_requests)) }
            items(requests) { request ->
                TutoringPostCard(
                    post = request,
                    isEditable = true,
                    onEditClick = { onEditPostClick(request.id) }
                )
            }
        }
    }

    if (pastSessions.isNotEmpty()) {
        item { SectionHeader(stringResource(R.string.tutoring_mine_archive)) }
        items(pastSessions) { session ->
            TutoringSessionCard(
                session = session,
                onSaveToCalendar = { onSaveToCalendar(session.id) },
                onCancel = { onCancelSession(session.id) },
                onComplete = { onCompleteSession(session.id) }
            )
        }
    }
}

@Composable
private fun ProcessingOverlay(isLoading: Boolean) {
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
                .clickable(enabled = true, onClick = {})
                .zIndex(1f),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Purple600)
        }
    }
}

@Composable
private fun TutoringSearchSection(
    selectedTabIndex: Int,
    onCreateOfferClick: () -> Unit,
    onCreateRequestClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onFilterClick: () -> Unit,
    onValueChange: (String) -> Unit,
    onClearClick: () -> Unit,
    userId: String?,
    query: String,
    filters: TutoringFilterState
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            EduLinkSearchBar(
                modifier = Modifier.weight(1f),
                value = query,
                onValueChange = onValueChange,
                placeholder = stringResource(R.string.tutoring_search_placeholder),
                activeFilterCount = filters.activeCount(),
                filterContentDescription = stringResource(R.string.filters_open),
                onFilterClick = onFilterClick
            )

            if (query.isNotBlank() || filters.activeCount() > 0) {
                Text(
                    text = stringResource(R.string.filters_clear),
                    style = MaterialTheme.typography.labelLarge,
                    color = Purple600,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onClearClick() }
                        .padding(horizontal = EduLinkSpacing.small)
                )
            }
        }

        if (userId == null) {
            TextButton(
                onClick = onNavigateToLogin,
                enabled = true,
            ) { Text(stringResource(R.string.tutoring_login_to_create)) }
            return
        }

        when (selectedTabIndex) {
            0 -> EduLinkPrimaryButton(
                text = stringResource(R.string.tutoring_offering_tutoring),
                onClick = onCreateOfferClick,
                icon = Icons.Rounded.Add
            )
            1 -> EduLinkPrimaryButton(
                text = stringResource(R.string.tutoring_seeking_tutoring),
                onClick = onCreateRequestClick,
                icon = Icons.Rounded.Add
            )
            else -> {}
        }
    }
}

@Composable
private fun TutoringTabs(
    selectedTabIndex: Int,
    tabs: List<String>,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Cloud100,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTabIndex == index
                Surface(
                    onClick = { onTabSelected(index) },
                    modifier = Modifier.weight(1f),
                    color = if (isSelected) White else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = if (isSelected) 2.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Slate900 else Slate500
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Slate900,
        modifier = Modifier.padding(
            top = EduLinkSpacing.large,
            bottom = EduLinkSpacing.small
        )
    )
}

@Preview(showBackground = true, name = "Data State")
@Composable
private fun TutoringScreenDataPreview() {
    EduLinkTheme {
        TutoringScreenContent(
            uiState = TutoringUiState(
                userId = "user123",
                othersOffers = listOf(
                    TutoringPostUiModel(
                        id = "1",
                        author = "John Doe",
                        authorInitials = "JD",
                        type = TutoringPostType.OFFER,
                        course = "Mathematics",
                        description = "I can help with calculus.",
                        price = 20.0f,
                        isOnline = true,
                        date = null,
                        timeFrom = null,
                        timeTo = null,
                        place = "Brno"
                    )
                )
            ),
            contentPadding = PaddingValues(),
            onTabSelected = {},
            onQueryChanged = {},
            onFilterClick = {},
            onCreateOfferClick = {},
            onCreateRequestClick = {},
            onEditPostClick = {},
            onReserveClick = { _, _ -> },
            onSaveToCalendar = {},
            onCancelSession = {},
            onNavigateToLogin = {},
            onMenuClick = {},
            onRefresh = {},
            onClearFilters = {},
            onCompleteSession = {}
        )
    }
}
