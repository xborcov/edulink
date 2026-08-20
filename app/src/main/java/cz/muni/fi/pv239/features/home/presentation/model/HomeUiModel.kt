package cz.muni.fi.pv239.features.home.presentation.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class HomeFeatureDestination {
    TUTORING,
    MATERIALS,
    QUIZZES
}

@Immutable
data class HomeFeatureUiModel(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    val icon: ImageVector,
    val iconTint: Color,
    val destination: HomeFeatureDestination
)

@Immutable
data class HomeStatUiModel(
    val value: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val iconTint: Color
)
