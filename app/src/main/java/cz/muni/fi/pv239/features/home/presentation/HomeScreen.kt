package cz.muni.fi.pv239.features.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.home.presentation.components.HomeFeatureCard
import cz.muni.fi.pv239.features.home.presentation.components.HomeHero
import cz.muni.fi.pv239.features.home.presentation.components.HomeRegisterCta
import cz.muni.fi.pv239.features.home.presentation.components.HomeStatsGrid
import cz.muni.fi.pv239.features.home.presentation.model.HomeFeatureDestination
import cz.muni.fi.pv239.features.home.presentation.model.HomeFeatureUiModel
import cz.muni.fi.pv239.features.home.presentation.model.HomeStatUiModel
import cz.muni.fi.pv239.ui.components.EduLinkLazyTopBarScreen
import cz.muni.fi.pv239.ui.theme.Blue500
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.EduLinkTheme
import cz.muni.fi.pv239.ui.theme.Green500
import cz.muni.fi.pv239.ui.theme.Indigo600
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.Slate700
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onTutoringClick: () -> Unit = {},
    onMaterialsClick: () -> Unit = {},
    onQuizzesClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    showRegisterCta: Boolean = true,
    onMenuClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val statItems = remember(state) { state.toStatItems() }
    val onFeatureClick: (HomeFeatureUiModel) -> Unit = { item ->
        when (item.destination) {
            HomeFeatureDestination.TUTORING -> onTutoringClick()
            HomeFeatureDestination.MATERIALS -> onMaterialsClick()
            HomeFeatureDestination.QUIZZES -> onQuizzesClick()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    EduLinkLazyTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        onMenuClick = onMenuClick
    ) {
        item {
            HomeHero(
                onTutoringClick = onTutoringClick
            )
        }
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)
            ) {
                Text(
                    text = stringResource(R.string.home_features_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.home_features_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate700
                )
            }
        }
        items(
            items = HOME_FEATURES,
            key = { it.destination.name }
        ) { item ->
            HomeFeatureCard(
                item = item,
                onClick = onFeatureClick
            )
        }
        item {
            HomeStatsGrid(items = statItems)
        }
        if (showRegisterCta) {
            item {
                HomeRegisterCta(onRegisterClick = onRegisterClick)
            }
        }
    }
}

private val HOME_FEATURES: List<HomeFeatureUiModel> = listOf(
    HomeFeatureUiModel(
        titleRes = R.string.home_feature_tutoring_title,
        descriptionRes = R.string.home_feature_tutoring_description,
        icon = Icons.Outlined.School,
        iconTint = Purple500,
        destination = HomeFeatureDestination.TUTORING,
    ),
    HomeFeatureUiModel(
        titleRes = R.string.home_feature_materials_title,
        descriptionRes = R.string.home_feature_materials_description,
        icon = Icons.Outlined.Description,
        iconTint = Blue500,
        destination = HomeFeatureDestination.MATERIALS,
    ),
    HomeFeatureUiModel(
        titleRes = R.string.home_feature_quizzes_title,
        descriptionRes = R.string.home_feature_quizzes_description,
        icon = Icons.AutoMirrored.Outlined.HelpOutline,
        iconTint = Green500,
        destination = HomeFeatureDestination.QUIZZES,
    ),
)

private fun HomeUiState.toStatItems(): List<HomeStatUiModel> = listOf(
    HomeStatUiModel(
        value = materialsCount.toString(),
        labelRes = R.string.home_stat_materials_label,
        icon = Icons.Outlined.Description,
        iconTint = Indigo600,
    ),
    HomeStatUiModel(
        value = quizzesCount.toString(),
        labelRes = R.string.home_stat_quizzes_label,
        icon = Icons.AutoMirrored.Outlined.HelpOutline,
        iconTint = Green500,
    ),
    HomeStatUiModel(
        value = authorsCount.toString(),
        labelRes = R.string.home_stat_authors_label,
        icon = Icons.Outlined.PersonOutline,
        iconTint = Blue500,
    ),
    HomeStatUiModel(
        value = quizAttemptsCount.toString(),
        labelRes = R.string.home_stat_quiz_attempts_label,
        icon = Icons.AutoMirrored.Outlined.TrendingUp,
        iconTint = Purple500,
    ),
)

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    EduLinkTheme {
        HomeScreen(contentPadding = PaddingValues())
    }
}
