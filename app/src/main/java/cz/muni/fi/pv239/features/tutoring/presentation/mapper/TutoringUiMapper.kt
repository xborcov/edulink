package cz.muni.fi.pv239.features.tutoring.presentation.mapper

import com.google.firebase.Timestamp
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPost
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringRole
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringSession
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringStatus
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringInternalState
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringPostUiModel
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringSessionUiModel
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringUiState
import cz.muni.fi.pv239.features.tutoring.presentation.utils.toLocalDate
import java.time.ZoneId

fun TutoringInternalState.toUiState(
    posts: List<TutoringPost>,
    sessions: List<TutoringSession>,
    userId: String?
): TutoringUiState {
    val filteredPosts = posts.filter { post ->
        val matchesStatus = post.status == TutoringStatus.AVAILABLE
        val matchesCourse = filters.course.isNullOrBlank() || post.course.contains(filters.course, ignoreCase = true)
        val matchesPlace = filters.place.isNullOrBlank() || post.place.contains(filters.place, ignoreCase = true)
        val matchesOnline = !filters.isOnline || post.isOnline
        val matchesDateFrom = filters.dateFrom == null || (post.timeFrom != null && !post.timeFrom.toLocalDate().isBefore(filters.dateFrom))
        val matchesDateTo = filters.dateTo == null || (post.timeTo != null && !post.timeTo.toLocalDate().isAfter(filters.dateTo))

        val matchesQuery = query.isBlank()
                || post.course.contains(query, ignoreCase = true)
                || post.description.contains(query, ignoreCase = true)

        matchesStatus && matchesCourse && matchesPlace && matchesOnline && matchesDateFrom && matchesDateTo && matchesQuery
    }

    val (mine, others) = filteredPosts.partition { it.authorId == userId }
    val (userOffers, userRequests) = mine.partition { it.type == TutoringPostType.OFFER }
    val (othersOffers, othersRequests) = others.partition { it.type == TutoringPostType.OFFER }

    val userSessions = sessions.filter { it.tutorId == userId || it.studentId == userId }
    val now = Timestamp.now()

    val (active, allPast) = userSessions.partition {
        it.status == TutoringStatus.SCHEDULED && (it.timeTo == null || it.timeTo >= now)
    }

    val past = allPast.filter { it.status != TutoringStatus.CANCELLED }

    return TutoringUiState(
        isLoading = false,
        isProcessing = isProcessing,
        othersOffers = othersOffers.map { it.toUiModel() },
        othersRequests = othersRequests.map { it.toUiModel() },
        userOffers = userOffers.map { it.toUiModel() },
        userRequests = userRequests.map { it.toUiModel() },
        activeSessions = active.sortedBy { it.timeFrom }.map { it.toUiModel(userId) },
        pastSessions = past.sortedByDescending { it.timeFrom }.map { it.toUiModel(userId) },
        selectedTabIndex = selectedTabIndex,
        errorMessage = errorMessage,
        selectedPost = selectedPostId
                ?.let { postId -> posts.find { it.id == postId } }?.toUiModel(),
        formErrors = formErrors,
        userId = userId,
        query = query,
        filters = filters
    )
}

fun TutoringPost.toUiModel(): TutoringPostUiModel {
    val initials = authorName.split(" ")
        .filter { it.isNotBlank() }
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")

    val systemZone = ZoneId.systemDefault()
    val localTimeFrom = timeFrom?.toInstant()?.atZone(systemZone)
    val localTimeTo = timeTo?.toInstant()?.atZone(systemZone)

    return TutoringPostUiModel(
        id = id,
        author = authorName.ifBlank { "Anonym" },
        authorInitials = initials.ifBlank { "AN" },
        type = type,
        price = price,
        rating = 4.5f,
        ratingsCount = 42,
        description = description,
        timeFrom = localTimeFrom?.toLocalTime(),
        timeTo = localTimeTo?.toLocalTime(),
        date = localTimeFrom?.toLocalDate(),
        place = place,
        isOnline = isOnline,
        course = course,
    )
}

fun TutoringSession.toUiModel(currentUserId: String?): TutoringSessionUiModel {
    val systemZone = ZoneId.systemDefault()
    val localTimeFrom = timeFrom?.toInstant()?.atZone(systemZone)
    val localTimeTo = timeTo?.toInstant()?.atZone(systemZone)

    return TutoringSessionUiModel(
        id = id,
        tutorName = tutorName,
        studentName = studentName,
        description = note,
        timeFrom = localTimeFrom?.toLocalTime(),
        timeTo = localTimeTo?.toLocalTime(),
        date = localTimeFrom?.toLocalDate(),
        place = place,
        isOnline = isOnline,
        course = course,
        price = price,
        role = if (tutorId == currentUserId) TutoringRole.TUTOR else TutoringRole.STUDENT,
        contactEmail = if (tutorId == currentUserId) studentEmail else tutorEmail,
        status = status
    )
}

