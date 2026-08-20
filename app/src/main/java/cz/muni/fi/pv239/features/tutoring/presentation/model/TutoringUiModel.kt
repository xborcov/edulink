package cz.muni.fi.pv239.features.tutoring.presentation.model

import androidx.compose.runtime.Immutable
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringRole
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.features.tutoring.presentation.viewmodel.TutoringFormErrors
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringStatus
import java.time.LocalDate
import java.time.LocalTime

@Immutable
data class TutoringUiState(
    val isLoading: Boolean = false,
    val isProcessing: Boolean = false,
    val othersOffers: List<TutoringPostUiModel> = emptyList(),
    val othersRequests: List<TutoringPostUiModel> = emptyList(),
    val userOffers: List<TutoringPostUiModel> = emptyList(),
    val userRequests: List<TutoringPostUiModel> = emptyList(),
    val activeSessions: List<TutoringSessionUiModel> = emptyList(),
    val pastSessions: List<TutoringSessionUiModel> = emptyList(),
    val selectedTabIndex: Int = 0,
    val errorMessage: Int? = null,
    val selectedPost: TutoringPostUiModel? = null,
    val formErrors: TutoringFormErrors = TutoringFormErrors(),
    val userId: String? = null,
    val query: String = "",
    val filters: TutoringFilterState = TutoringFilterState()
) {
    val isEmpty: Boolean
        get() = !isLoading && othersOffers.isEmpty() && othersRequests.isEmpty() && userOffers.isEmpty() && userRequests.isEmpty() && activeSessions.isEmpty() && pastSessions.isEmpty()
}

@Immutable
data class TutoringInternalState(
    val selectedTabIndex: Int = 0,
    val selectedPostId: String? = null,
    val isProcessing: Boolean = false,
    val errorMessage: Int? = null,
    val formErrors: TutoringFormErrors = TutoringFormErrors(),
    val query: String = "",
    val filters: TutoringFilterState = TutoringFilterState()
)
@Immutable
data class TutoringPostUiModel(
    val id: String,
    val author: String,
    val authorInitials: String,
    val type: TutoringPostType,
    val price: Float,
    val description: String,
    val date: LocalDate?,
    val timeFrom: LocalTime?,
    val timeTo: LocalTime?,
    val place: String,
    val isOnline: Boolean,
    val course: String,
    val rating: Float? = null,
    val ratingsCount: Int? = null
)

@Immutable
data class TutoringSessionUiModel(
    val id: String,
    val postId: String? = null,
    val tutorName: String,
    val studentName: String,
    val role: TutoringRole,
    val price: Float,
    val description: String,
    val date: LocalDate?,
    val timeFrom: LocalTime?,
    val timeTo: LocalTime?,
    val place: String,
    val isOnline: Boolean,
    val course: String,
    val status: TutoringStatus,
    val contactEmail: String? = null
)
