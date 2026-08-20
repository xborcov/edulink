package cz.muni.fi.pv239.features.tutoring.presentation.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.tutoring.data.TutoringService
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPost
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringSession
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringStatus
import cz.muni.fi.pv239.features.tutoring.presentation.mapper.toUiState
import cz.muni.fi.pv239.features.tutoring.presentation.mock.TutoringMockDataProvider
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringFilterState
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringFormState
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringInternalState
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TutoringViewModel @Inject constructor(
    private val tutoringService: TutoringService,
    private val auth: FirebaseAuth,
    private val validator: TutoringFormValidator
) : ViewModel() {

    private val TAG = "TutoringViewModel"

    private val _internalState = MutableStateFlow(TutoringInternalState())

    private val _currentUserId = MutableStateFlow(auth.currentUser?.uid)

    private val postsState: StateFlow<List<TutoringPost>?> = tutoringService.getTutoringPosts()
        .catch { e ->
            Log.e(TAG, "Error fetching tutoring posts", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val sessionsState: StateFlow<List<TutoringSession>?> =
        _currentUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList())
            else tutoringService.getUserTutoringSessions(userId)
        }
            .catch { e ->
                Log.e(TAG, "Error fetching tutoring sessions", e)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    val uiState: StateFlow<TutoringUiState> = combine(
        postsState,
        sessionsState,
        _internalState,
        _currentUserId
    ) { posts, sessions, internal, userId ->
        val isInitialLoading = posts == null || sessions == null

        internal.toUiState(
            posts = posts ?: emptyList(),
            sessions = sessions ?: emptyList(),
            userId = userId
        ).copy(isLoading = isInitialLoading)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TutoringUiState(isLoading = true)
    )

    init {
        seedMockData()
        cleanup()
        auth.addAuthStateListener { firebaseAuth ->
            _currentUserId.value = firebaseAuth.currentUser?.uid
        }
    }

    fun refresh() {
        cleanup()
    }

    private fun cleanup() {
        viewModelScope.launch {
            try {
                tutoringService.cleanupExpiredPosts()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to cleanup", e)
            }
        }
    }

    fun onTabSelected(index: Int) {
        _internalState.update { it.copy(selectedTabIndex = index) }
    }

    fun selectPostForEdit(id: String?) {
        _internalState.update { it.copy(selectedPostId = id) }
    }

    fun updateFormErrors(formState: TutoringFormState) {
        _internalState.update { it.copy(formErrors = validator.validate(formState)) }
    }

    fun clearCurrentPost() {
        _internalState.update { it.copy(selectedPostId = null) }
    }

    fun save(formState: TutoringFormState, onSuccess: () -> Unit) {
        val userId = _currentUserId.value ?: return
        val userName = getUsername()
        val userEmail = auth.currentUser?.email

        val id = _internalState.value.selectedPostId ?: ""
        val post = TutoringFormState.toPost(id, userId, userName, userEmail, formState)

        val errors = validator.validate(formState)
        _internalState.update { it.copy(formErrors = errors) }

        if (!errors.isValid) return

        viewModelScope.launch {
            _internalState.update { it.copy(isProcessing = true) }
            try {
                if (id.isBlank()) {
                    tutoringService.createTutoringPost(post)
                } else {
                    tutoringService.updateTutoringPost(post)
                }
                onSuccess()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save post", e)
                _internalState.update { it.copy(errorMessage = R.string.tutoring_save_failure) }
            } finally {
                _internalState.update { it.copy(isProcessing = false) }
            }
        }
    }

    fun deletePost() {
        val id = _internalState.value.selectedPostId ?: return
        viewModelScope.launch {
            _internalState.update { it.copy(isProcessing = true) }
            try {
                tutoringService.deleteTutoringPost(id)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete post", e)
                _internalState.update { it.copy(errorMessage = R.string.tutoring_save_failure) }
            } finally {
                _internalState.update { it.copy(isProcessing = false) }
            }
        }
    }

    fun reserve(postId: String, note: String) {
        val post = postsState.value?.find { it.id == postId } ?: return
        val userId = _currentUserId.value ?: return
        val userName = getUsername()

        if (post.status != TutoringStatus.AVAILABLE) return

        viewModelScope.launch {
            _internalState.update { it.copy(isProcessing = true) }
            try {
                val tutorId = if (post.type == TutoringPostType.OFFER) post.authorId else userId
                val studentId = if (post.type == TutoringPostType.REQUEST) post.authorId else userId
                val tutorName = if (post.type == TutoringPostType.OFFER) post.authorName else userName
                val studentName = if (post.type == TutoringPostType.REQUEST) post.authorName else userName
                
                val currentUserEmail = auth.currentUser?.email
                val tutorEmail = if (post.type == TutoringPostType.OFFER) post.authorEmail else currentUserEmail
                val studentEmail = if (post.type == TutoringPostType.REQUEST) post.authorEmail else currentUserEmail
                
                val session = TutoringSession(
                    id = "",
                    postId = post.id,
                    course = post.course,
                    tutorId = tutorId,
                    studentId = studentId,
                    tutorName = tutorName,
                    studentName = studentName,
                    tutorEmail = tutorEmail,
                    studentEmail = studentEmail,
                    price = post.price,
                    place = post.place,
                    isOnline = post.isOnline,
                    timeFrom = post.timeFrom,
                    timeTo = post.timeTo,
                    note = post.description + "\n" + note,
                    status = TutoringStatus.SCHEDULED
                )

                tutoringService.reserve(post, session)

            } catch (e: Exception) {
                Log.e(TAG, "Failed to reserve post", e)
                _internalState.update { it.copy(errorMessage = R.string.tutoring_reserve_failure) }
            } finally {
                _internalState.update { it.copy(isProcessing = false) }
            }
        }
    }

    fun cancelSession(sessionId: String) {
        val session = sessionsState.value?.find { it.id == sessionId } ?: return
        Log.d(TAG, "Cancelling session $sessionId")
        viewModelScope.launch {
            _internalState.update { it.copy(isProcessing = true) }
            try {
                tutoringService.cancelTutoringSession(session.id, session.postId)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to cancel session", e)
                _internalState.update { it.copy(errorMessage = R.string.tutoring_save_failure) }
            } finally {
                _internalState.update { it.copy(isProcessing = false) }
            }
        }
    }

    fun completeSession(sessionId: String) {
        viewModelScope.launch {
            _internalState.update { it.copy(isProcessing = true) }
            try {
                tutoringService.completeTutoringSession(sessionId)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to complete session", e)
                _internalState.update { it.copy(errorMessage = R.string.tutoring_save_failure) }
            } finally {
                _internalState.update { it.copy(isProcessing = false) }
            }
        }
    }

    fun saveSessionToCalendar(sessionId: String, context: Context) {
        val session = sessionsState.value?.find { it.id == sessionId } ?: return
        viewModelScope.launch {
            _internalState.update { it.copy(isProcessing = true) }
            try {
                tutoringService.saveSessionToCalendar(session, context)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save the session to the calendar", e)
                _internalState.update { it.copy(errorMessage = R.string.tutoring_calendar_save_failure) }
            } finally {
                _internalState.update { it.copy(isProcessing = false) }
            }
        }
    }

    fun onFiltersApplied(filters: TutoringFilterState) {
        _internalState.update { it.copy(filters = filters) }
    }

    fun onQueryChanged(query: String) {
        _internalState.update { it.copy(query = query) }
    }

    private fun seedMockData() {
        viewModelScope.launch {
            try {
                val offers = TutoringMockDataProvider.getTutoringOffers()
                val requests = TutoringMockDataProvider.getTutoringRequests()
                val mockPosts = (offers + requests).map { it.copy(id = "") }

                tutoringService.seedIfEmpty(mockPosts)
            } catch (e: Exception) {
                Log.e(TAG, "Database seeding failed", e)
            }
        }
    }

    private fun getUsername() : String {
        return auth.currentUser?.displayName
            ?: auth.currentUser?.email?.split("@")?.first()
            ?: "Anonym"
    }
}
