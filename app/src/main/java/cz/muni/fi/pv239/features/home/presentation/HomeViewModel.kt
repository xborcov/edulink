package cz.muni.fi.pv239.features.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.muni.fi.pv239.features.materials.data.MaterialsService
import cz.muni.fi.pv239.features.quizzes.data.QuizService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val materialsService: MaterialsService,
    private val quizService: QuizService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            val materials = runCatching { materialsService.getAllMaterials() }
                .getOrDefault(emptyList())
            val quizzes = runCatching { quizService.getQuizzesFlow().first() }
                .getOrDefault(emptyList())
            val attempts = runCatching { quizService.getAttemptCount() }
                .getOrDefault(0)
            val authors = materials
                .map { it.uploaderId }
                .filter { it.isNotBlank() }
                .distinct()
                .size

            _uiState.update {
                HomeUiState(
                    materialsCount = materials.size,
                    quizzesCount = quizzes.size,
                    authorsCount = authors,
                    quizAttemptsCount = attempts,
                )
            }
        }
    }
}

data class HomeUiState(
    val materialsCount: Int = 0,
    val quizzesCount: Int = 0,
    val authorsCount: Int = 0,
    val quizAttemptsCount: Int = 0,
)
