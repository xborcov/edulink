package cz.muni.fi.pv239.features.profile.presentation.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringSessionUiModel

@Immutable
data class UserRole(
    val text: String,
    val containerColor: Color,
    val contentColor: Color
)

@Immutable
data class ActivityUiModel(
    val title: String,
    val description: String,
    val timestamp: String,
    val icon: ImageVector,
    val iconContainerColor: Color,
    val iconContentColor: Color
)

@Immutable
data class MyMaterialUiModel(
    val id: String,
    val title: String,
    val downloads: Int,
    val rating: Double
)

@Immutable
data class MyQuizResultUiModel(
    val title: String,
    val date: String,
    val score: Int
)

@Immutable
data class ProfileUiModel(
    val name: String,
    val initials: String,
    val position: String,
    val faculty: String,
    val email: String,
    val location: String,
    val joinDate: String,
    val userRoles: List<UserRole>,
    val sessionsCount: Int,
    val materialsCount: Int,
    val quizzesCount: Int,
    val reputation: String,
    val activities: List<ActivityUiModel>,
    val materials: List<MyMaterialUiModel>,
    val quizResults: List<MyQuizResultUiModel>,
    val myQuizzes: List<Quiz> = emptyList(),
    val mySessions: List<TutoringSessionUiModel> = emptyList()
    )
