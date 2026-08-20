package cz.muni.fi.pv239.features.quizzes.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import cz.muni.fi.pv239.features.quizzes.data.model.QuizAttempt
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.features.quizzes.presentation.components.AvailableQuizCard
import cz.muni.fi.pv239.features.quizzes.presentation.components.HistoryQuizCard
import cz.muni.fi.pv239.features.quizzes.presentation.components.MyQuizCard
import cz.muni.fi.pv239.features.quizzes.presentation.components.QuizFilterSheet
import cz.muni.fi.pv239.features.quizzes.presentation.components.QuizTabs
import cz.muni.fi.pv239.features.quizzes.presentation.viewmodel.QuizViewModel
import cz.muni.fi.pv239.ui.components.EduLinkHeading
import cz.muni.fi.pv239.ui.components.EduLinkSearchBar
import cz.muni.fi.pv239.ui.components.EduLinkTopBarScreen
import cz.muni.fi.pv239.ui.components.rememberEduLinkRefreshState
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Indigo600
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.White
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizzesScreen(
    contentPadding: PaddingValues,
    onMenuClick: () -> Unit = {},
    onStartQuiz: (String) -> Unit = {},
    onCreateQuiz: (String?) -> Unit = {},
    viewModel: QuizViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedAttempt by remember { mutableStateOf<QuizAttempt?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val availableQuizzes by viewModel.availableQuizzes.collectAsState()
    val myQuizzes by viewModel.myQuizzes.collectAsState()
    val historyQuizzes by viewModel.userHistory.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsState()
    val selectedCategoryId by viewModel.selectedCategories.collectAsState()

    if (selectedAttempt != null) {
        QuizResultScreen(
            result = selectedAttempt!!,
            contentPadding = contentPadding,
            onFinishClick = { selectedAttempt = null },
            onMenuClick = onMenuClick
        )
        return
    }

    val refreshState = rememberEduLinkRefreshState {
        delay(750)
    }

    val tabs = listOf(
        "${stringResource(R.string.quizzes_tab_available)} (${availableQuizzes.size})",
        "${stringResource(R.string.quizzes_tab_mine)} (${myQuizzes.size})",
        "${stringResource(R.string.quizzes_tab_history)} (${historyQuizzes.size})"
    )

    EduLinkTopBarScreen(
        contentPadding = contentPadding,
        backgroundColor = White,
        showDivider = true,
        onMenuClick = onMenuClick
    ) { bodyPadding ->
        PullToRefreshBox(
            isRefreshing = refreshState.isRefreshing,
            onRefresh = refreshState::refresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = bodyPadding,
                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                item {
                    EduLinkHeading(
                        title = stringResource(R.string.quizzes_title),
                        subtitle = stringResource(R.string.quizzes_subtitle)
                    )
                }

                item {
                    CreateQuizSection(onCreateQuiz = { onCreateQuiz(null) })
                }

                item {
                    EduLinkSearchBar(
                        placeholder = stringResource(R.string.quizzes_search_placeholder),
                        value = searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        activeFilterCount = (if (selectedDifficulty != null) 1 else 0) + selectedCategoryId.size,
                        onFilterClick = { showFilterSheet = true },
                        modifier = Modifier.padding(horizontal = EduLinkSpacing.medium)
                    )
                }

                item {
                    QuizTabs(
                        tabs = tabs,
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it })
                }

                quizListContent(
                    selectedTab = selectedTab,
                    availableQuizzes = availableQuizzes,
                    myQuizzes = myQuizzes,
                    historyQuizzes = historyQuizzes,
                    categories = categories,
                    onStartQuiz = onStartQuiz,
                    onEditQuiz = onCreateQuiz,
                    onAttemptClick = { selectedAttempt = it })

                item {
                    Spacer(modifier = Modifier.height(EduLinkSpacing.large))
                }
            }
        }
    }

    if (showFilterSheet) {
        QuizFilterSheet(
            categories = categories,
            selectedDifficulty = selectedDifficulty,
            selectedCategoryIds = selectedCategoryId,
            onDifficultySelect = viewModel::onDifficultySelect,
            onCategoryToggle = viewModel::toggleCategory,
            onClearFilters = {
                viewModel.onDifficultySelect(null)
                viewModel.clearCategories()
            },
            onDismiss = { showFilterSheet = false })
    }
}


private fun LazyListScope.quizListContent(
    selectedTab: Int,
    availableQuizzes: List<Quiz>,
    myQuizzes: List<Quiz>,
    historyQuizzes: List<QuizAttempt>,
    categories: List<QuizCategory>,
    onStartQuiz: (String) -> Unit,
    onEditQuiz: (String?) -> Unit,
    onAttemptClick: (QuizAttempt) -> Unit
) {
    fun getCategoryName(categoryId: String) =
        categories.find { it.id == categoryId }?.name ?: categoryId

    when (selectedTab) {
        0 -> {
            items(availableQuizzes, key = { it.id }) { quiz ->
                AvailableQuizCard(
                    quiz = quiz.copy(category = getCategoryName(quiz.category)),
                    onStartClick = { onStartQuiz(quiz.id) })
            }
        }

        1 -> {
            items(myQuizzes, key = { it.id }) { quiz ->
                MyQuizCard(
                    quiz = quiz.copy(category = getCategoryName(quiz.category)),
                    onStartClick = { onStartQuiz(quiz.id) },
                    onEditClick = { onEditQuiz(quiz.id) })
            }
        }

        2 -> {
            items(historyQuizzes, key = { it.id }) { attempt ->
                HistoryQuizCard(
                    attempt = attempt.copy(
                        quiz = attempt.quiz.copy(category = getCategoryName(attempt.quiz.category))
                    ), onClick = { onAttemptClick(attempt) })
            }
        }
    }
}


@Composable
private fun CreateQuizSection(onCreateQuiz: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Purple500, Indigo600)
                    )
                )
                .padding(EduLinkSpacing.medium)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.quizzes_create_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                    Text(
                        text = stringResource(R.string.quizzes_create_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = White.copy(alpha = 0.9f)
                    )
                }

                Button(
                    onClick = onCreateQuiz,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = White),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = Indigo600,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.quizzes_create_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = Indigo600,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
