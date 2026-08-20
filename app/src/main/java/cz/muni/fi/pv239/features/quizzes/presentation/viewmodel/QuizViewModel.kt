package cz.muni.fi.pv239.features.quizzes.presentation.viewmodel

import android.text.format.DateFormat
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.features.quizzes.data.QuizService
import cz.muni.fi.pv239.features.quizzes.data.mock.QuizMockData
import cz.muni.fi.pv239.features.quizzes.data.model.Question
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import cz.muni.fi.pv239.features.quizzes.data.model.QuizAttempt
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
import cz.muni.fi.pv239.features.quizzes.data.model.QuizStats
import cz.muni.fi.pv239.features.quizzes.presentation.screens.DraftQuestion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val quizService: QuizService,
    private val auth: FirebaseAuth,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val TAG = "QuizViewModel"
    private val quizId: String? = savedStateHandle["quizId"]

    private val _errorMessage = MutableSharedFlow<String>()
    val errorMessage = _errorMessage.asSharedFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<QuizDifficulty?>(null)
    val selectedDifficulty = _selectedDifficulty.asStateFlow()

    val categories: StateFlow<List<QuizCategory>> = quizService.getCategoriesFlow()
        .catch { e ->
            Log.e(TAG, "Error fetching categories", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedCategories = MutableStateFlow<Set<String>>(emptySet())
    val selectedCategories = _selectedCategories.asStateFlow()

    /**
     * Exposes the currently active quiz based on the navigation ID.
     */
    val activeQuiz: StateFlow<Quiz?> = if (quizId != null) {
        quizService.getQuizFlow(quizId)
            .catch { e ->
                Log.e(TAG, "Error fetching active quiz: $quizId", e)
                emit(null)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    } else {
        MutableStateFlow(null)
    }

    /**
     * Real-time list of all available quizzes from Firestore.
     */
    val availableQuizzes: StateFlow<List<Quiz>> = combine(
        quizService.getQuizzesFlow(),
        searchQuery,
        selectedDifficulty,
        selectedCategories
    ) { quizzes, query, difficulty, categoryIds ->
        quizzes.filter { it.creatorId != currentUserId }
            .filter { it.title.contains(query, ignoreCase = true) }
            .filter { difficulty == null || it.difficulty == difficulty.name }
            .filter { categoryIds.isEmpty() || it.category in categoryIds }
    }
        .catch { e ->
            Log.e(TAG, "Error fetching available quizzes", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Real-time list of the current user's quizzes from Firestore.
     */
    val myQuizzes: StateFlow<List<Quiz>> = if (currentUserId != null) {
        combine(
            quizService.getUserQuizzesFlow(currentUserId!!),
            searchQuery,
            selectedDifficulty,
            selectedCategories
        ) { quizzes, query, difficulty, categoryIds ->
            quizzes.filter { it.title.contains(query, ignoreCase = true) }
                .filter { difficulty == null || it.difficulty == difficulty.name }
                .filter { categoryIds.isEmpty() || it.category in categoryIds }
        }
            .catch { e ->
                Log.e(TAG, "Error fetching my quizzes", e)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    } else {
        MutableStateFlow(emptyList())
    }

    /**
     * Real-time stream of the current user's quiz attempt history.
     */
    val userHistory: StateFlow<List<QuizAttempt>> = if (currentUserId != null) {
        combine(
            quizService.getUserHistoryFlow(currentUserId!!),
            searchQuery,
            selectedDifficulty,
            selectedCategories
        ) { attempts, query, difficulty, categoryIds ->
            attempts.distinctBy { it.quizId }
                .filter {
                    it.quizTitle.contains(query, ignoreCase = true) || it.quiz.title.contains(
                        query,
                        ignoreCase = true
                    )
                }
                .filter { difficulty == null || it.quiz.difficulty == difficulty.name }
                .filter { categoryIds.isEmpty() || it.quiz.category in categoryIds }
        }
            .catch { e ->
                Log.e(TAG, "Error fetching user history", e)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    } else {
        MutableStateFlow(emptyList())
    }

    /**
     * Derived statistics for the current user.
     */
    val quizStats: StateFlow<QuizStats> = quizService.getUserStatsFlow(currentUserId)
        .catch { e ->
            Log.e(TAG, "Error calculating quiz stats", e)
            emit(QuizStats(0, 0, 0, 0))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = QuizStats(0, 0, 0, 0)
        )

    val currentUserId: String? get() = auth.currentUser?.uid

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onDifficultySelect(difficulty: QuizDifficulty?) {
        _selectedDifficulty.value = difficulty
    }

    fun toggleCategory(categoryId: String) {
        _selectedCategories.value = if (categoryId in _selectedCategories.value) {
            _selectedCategories.value - categoryId
        } else {
            _selectedCategories.value + categoryId
        }
    }

    fun clearCategories() {
        _selectedCategories.value = emptySet()
    }

    fun createCategory(name: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val categoryId = quizService.addCategory(QuizCategory(name = name))
                onSuccess(categoryId)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to create category", e)
                _errorMessage.emit("Failed to create category: ${e.message}")
            }
        }
    }

    init {
        seedMockData()
    }

    /**
     * Increments the attempt count and saves the final result.
     */
    fun startQuiz(id: String) {
        viewModelScope.launch {
            try {
                quizService.incrementAttemptCount(id)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to increment attempt count for $id", e)
            }
        }
    }

    fun saveQuizResult(result: QuizAttempt) {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                val attempt = result.copy(
                    userId = user.uid,
                )
                quizService.saveQuizAttempt(attempt)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save quiz result", e)
                _errorMessage.emit("Failed to save quiz result: ${e.message}")
            }
        }
    }

    /**
     * Creates or updates a quiz and persists it to Firestore.
     */
    fun saveQuiz(
        id: String? = null,
        title: String,
        description: String,
        category: String,
        difficulty: String,
        draftQuestions: List<DraftQuestion>,
        onSuccess: () -> Unit
    ) {
        val user = auth.currentUser ?: return run { Log.e(TAG, "Auth required to save quiz") }

        viewModelScope.launch {
            try {
                val quiz = Quiz(
                    id = id ?: "",
                    creatorId = user.uid,
                    creatorName = user.displayName ?: user.email ?: "User",
                    title = title,
                    description = description,
                    category = category,
                    difficulty = difficulty,
                    questionCount = draftQuestions.size,
                    questions = draftQuestions.map { it.toDomainModel() },
                    createdAt = getFormattedDate()
                )
                if (id == null) {
                    quizService.createQuiz(quiz)
                } else {
                    quizService.updateQuiz(quiz)
                }
                onSuccess()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save quiz", e)
            }
        }
    }

    /**
     * Seeds the database with mock data if it's currently empty.
     */
    private fun seedMockData() {
        if (auth.currentUser == null) return

        viewModelScope.launch {
            try {
                // Seed categories first
                quizService.seedCategoriesIfEmpty(QuizMockData.categories)

                val mockQuizzes = QuizMockData.availableQuizzes.map { mock ->
                    mock.copy(
                        id = "",
                        questions = mock.questions.map { it.copy(id = "") }
                    )
                }
                quizService.seedIfEmpty(mockQuizzes)
            } catch (e: Exception) {
                Log.e(TAG, "Database seeding failed", e)
            }
        }
    }

    /**
     * Helper to map domain Question model to draft UI questions.
     */
    fun Question.toDraftModel() = DraftQuestion(
        text = this.text,
        options = this.options,
        correctAnswerIndex = this.correctAnswerIndex
    )

    /**
     * Helper to map draft UI questions to the domain Question model.
     */
    private fun DraftQuestion.toDomainModel() = Question(
        text = this.text,
        options = this.options,
        correctAnswerIndex = this.correctAnswerIndex
    )

    private fun getFormattedDate(): String =
        DateFormat.format("dd.MM.yyyy", System.currentTimeMillis()).toString()
}
