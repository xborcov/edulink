package cz.muni.fi.pv239.features.profile.presentation.mock

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.ui.graphics.Color
import cz.muni.fi.pv239.features.profile.presentation.model.ActivityUiModel
import cz.muni.fi.pv239.features.profile.presentation.model.MyMaterialUiModel
import cz.muni.fi.pv239.features.profile.presentation.model.MyQuizResultUiModel
import cz.muni.fi.pv239.features.profile.presentation.model.ProfileUiModel
import cz.muni.fi.pv239.features.profile.presentation.model.UserRole

object ProfileMockDataProvider {
    fun getProfile(): ProfileUiModel = ProfileUiModel(
        name = "Ján Novák",
        initials = "JN",
        position = "Študent",
        faculty = "Fakulta informatiky",
        email = "jan.novak@student.sk",
        location = "Bratislava",
        joinDate = "Člen od januára 2025",
        userRoles = listOf(
            UserRole("Doučovateľ", Color(0xFFEFF6FF), Color(0xFF2563EB)),
            UserRole("Prispievateľ", Color(0xFFF5F3FF), Color(0xFF7C3AED)),
        ),
        sessionsCount = 24,
        materialsCount = 12,
        quizzesCount = 23,
        reputation = "1.2k",
        activities = listOf(
            ActivityUiModel(
                title = "Absolvovali ste lekciu",
                description = "Matematická analýza",
                timestamp = "Dnes o 14:30",
                icon = Icons.Rounded.Book,
                iconContainerColor = Color(0xFFEFF6FF),
                iconContentColor = Color(0xFF2563EB)
            ),
            ActivityUiModel(
                title = "Nahrali ste materiál",
                description = "Java - Vzorové zadania",
                timestamp = "Včera o 10:15",
                icon = Icons.Rounded.BarChart,
                iconContainerColor = Color(0xFFF5F3FF),
                iconContentColor = Color(0xFF7C3AED)
            ),
            ActivityUiModel(
                title = "Absolvovali ste kvíz",
                description = "Fyzika - Mechanika s výsledkom 91%",
                timestamp = "Pred 3 dňami",
                icon = Icons.Rounded.Psychology,
                iconContainerColor = Color(0xFFEEF2FF),
                iconContentColor = Color(0xFF6366F1)
            ),
        ),
        materials = listOf(
            MyMaterialUiModel("java-vzorove-zadania", "Java - Vzorové zadania", 289, 4.9),
            MyMaterialUiModel("databazy-sql-cheatsheet", "SQL cheat sheet", 312, 5.0),
            MyMaterialUiModel("matematicka-analyza", "Matematika - Poznámky", 145, 4.8)
        ),
        quizResults = listOf(
            MyQuizResultUiModel("Matematická analýza - Derivácie", "Dnes", 85),
            MyQuizResultUiModel("Java - OOP", "Včera", 62),
            MyQuizResultUiModel("Fyzika - Mechanika", "Pred 3 dňami", 91)
        ),
        myQuizzes = emptyList()
    )
}
