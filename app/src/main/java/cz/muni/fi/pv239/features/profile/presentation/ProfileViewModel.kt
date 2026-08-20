package cz.muni.fi.pv239.features.profile.presentation

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.features.materials.domain.MaterialsRepository
import cz.muni.fi.pv239.features.profile.presentation.mock.ProfileMockDataProvider
import cz.muni.fi.pv239.features.profile.presentation.model.MyMaterialUiModel
import cz.muni.fi.pv239.features.profile.presentation.model.MyQuizResultUiModel
import cz.muni.fi.pv239.features.profile.presentation.model.ProfileUiModel
import cz.muni.fi.pv239.features.quizzes.data.QuizService
import cz.muni.fi.pv239.features.tutoring.data.TutoringService
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringSession
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringStatus
import cz.muni.fi.pv239.features.tutoring.presentation.mapper.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val quizService: QuizService,
    private val tutoringService: TutoringService,
    private val materialsRepository: MaterialsRepository
) : ViewModel() {

    private val userFlow = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }
    private val refreshRequests = MutableStateFlow(0)
    private var lastSessions: List<TutoringSession> = emptyList()

    @OptIn(ExperimentalCoroutinesApi::class)
    val profileState: StateFlow<ProfileUiModel> = userFlow
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(ProfileMockDataProvider.getProfile().copy(name = "Guest", email = ""))
            } else {
                combine(
                    quizService.getUserStatsFlow(user.uid),
                    quizService.getUserQuizzesFlow(user.uid),
                    tutoringService.getUserTutoringSessions(user.uid),
                    refreshRequests
                ) { stats, myQuizzes, mySessions, _ ->
                    lastSessions = mySessions
                    val baseProfile = ProfileMockDataProvider.getProfile()
                    val myMaterials = loadUserMaterials(user.uid)
                    baseProfile.copy(
                        name = user.displayName ?: baseProfile.name,
                        email = user.email ?: baseProfile.email,
                        materialsCount = myMaterials.size,
                        materials = myMaterials,
                        quizzesCount = stats.createdCount,
                        myQuizzes = myQuizzes,
                        quizResults = myQuizzes.map { quiz ->
                            MyQuizResultUiModel(
                                title = quiz.title,
                                date = quiz.createdAt.ifEmpty { quiz.category },
                                score = quiz.averageScore
                            )
                        },
                        sessionsCount = mySessions.count { it.status == TutoringStatus.COMPLETED },
                        mySessions = mySessions
                            .filter { it.status == TutoringStatus.SCHEDULED }
                            .map { session -> session.toUiModel(user.uid) },
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileMockDataProvider.getProfile()
        )

    fun refreshAsync() {
        viewModelScope.launch {
            refreshRequests.update { it + 1 }
        }
    }

    suspend fun refresh() {
        refreshAsync()
    }

    fun cancelSession(sessionId: String) {
        val session = lastSessions.find { it.id == sessionId } ?: return
        viewModelScope.launch {
            try {
                tutoringService.cancelTutoringSession(session.id, session.postId)
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Failed to cancel session", e)
            }
        }
    }

    fun saveSessionToCalendar(sessionId: String, context: Context) {
        val session = lastSessions.find { it.id == sessionId } ?: return
        try {
            tutoringService.saveSessionToCalendar(session, context)
        } catch (e: Exception) {
            Log.e("ProfileViewModel", "Failed to save session to calendar", e)
        }
    }

    fun completeSession(sessionId: String) {
        val session = lastSessions.find { it.id == sessionId } ?: return
        viewModelScope.launch {
            try {
                tutoringService.completeTutoringSession(session.id)
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Failed to complete session", e)
            }
        }
    }

    private suspend fun loadUserMaterials(userId: String): List<MyMaterialUiModel> =
        runCatching {
            materialsRepository.getStudyMaterials(pageSize = USER_MATERIALS_PAGE_SIZE)
                .items
                .mapNotNull { material -> materialsRepository.getMaterialPreview(material.id) }
                .filter { material -> material.uploaderId == userId }
                .map { material ->
                    MyMaterialUiModel(
                        id = material.id,
                        title = material.title,
                        downloads = 0,
                        rating = 0.0
                    )
                }
        }.getOrDefault(emptyList())

    private companion object {
        const val USER_MATERIALS_PAGE_SIZE = 1000
    }
}
