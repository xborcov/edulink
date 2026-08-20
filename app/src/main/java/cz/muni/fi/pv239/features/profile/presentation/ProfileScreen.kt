package cz.muni.fi.pv239.features.profile.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.profile.presentation.components.ActivityItem
import cz.muni.fi.pv239.features.profile.presentation.components.MaterialsSection
import cz.muni.fi.pv239.features.profile.presentation.components.ProfileHeaderCard
import cz.muni.fi.pv239.features.profile.presentation.components.ProfileStatCard
import cz.muni.fi.pv239.features.profile.presentation.components.ProfileTabsSection
import cz.muni.fi.pv239.features.profile.presentation.components.TutoringSection
import cz.muni.fi.pv239.features.quizzes.presentation.components.MyQuizCard
import cz.muni.fi.pv239.ui.components.EduLinkLazyTopBarScreen
import cz.muni.fi.pv239.ui.components.rememberEduLinkRefreshState
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.EduLinkTheme

@Composable
fun ProfileScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel(),
    onStartQuiz: (String) -> Unit = {},
    onEditQuiz: (String) -> Unit = {},
    onPreviewMaterial: (String) -> Unit = {},
    onEditMaterial: (String) -> Unit = {},
    onSaveSessionToCalendar: (String, Context) -> Unit = { id, context ->
        viewModel.saveSessionToCalendar(id, context)
    },
    onCancelSession: (String) -> Unit = { id ->
        viewModel.cancelSession(id)
    },
    onCompleteSession: (String) -> Unit = { id ->
        viewModel.completeSession(id)
    }
) {
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val refreshState = rememberEduLinkRefreshState {
        viewModel.refresh()
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAsync()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    EduLinkLazyTopBarScreen(
        contentPadding = contentPadding,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.large),
        isRefreshing = refreshState.isRefreshing,
        onRefresh = refreshState::refresh,
        onMenuClick = onMenuClick
    ) {
        item {
            ProfileHeaderCard(profile = profile)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
                ) {
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.profile_lectures),
                        value = profile.sessionsCount.toString(),
                        icon = Icons.Rounded.Book,
                        iconColor = Color(0xFF3B82F6)
                    )
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.profile_materials),
                        value = profile.materialsCount.toString(),
                        icon = Icons.Rounded.BarChart,
                        iconColor = Color(0xFF8B5CF6)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
                ) {
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.profile_quizzes),
                        value = profile.quizzesCount.toString(),
                        icon = Icons.Rounded.Psychology,
                        iconColor = Color(0xFF6366F1)
                    )
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.profile_reputation),
                        value = profile.reputation,
                        icon = Icons.Rounded.EmojiEvents,
                        iconColor = Color(0xFFF59E0B)
                    )
                }
            }
        }

        item {
            ProfileTabsSection(
                selectedIndex = selectedTabIndex,
                onTabSelected = { selectedTabIndex = it }
            )
        }

        when (selectedTabIndex) {
            0 -> {
                items(profile.activities) { activity ->
                    ActivityItem(activity = activity)
                }
            }

            1 -> {
                item {
                    TutoringSection(
                        onSaveSessionToCalendar = onSaveSessionToCalendar,
                        onCancelSession = onCancelSession,
                        onCompleteSession = onCompleteSession,
                        sessions = profile.mySessions
                    )
                }
            }

            2 -> {
                item {
                    MaterialsSection(
                        materials = profile.materials,
                        onMaterialClick = onPreviewMaterial,
                        onEditMaterialClick = onEditMaterial
                    )
                }
            }

            3 -> {
                items(profile.myQuizzes) { quiz ->
                    MyQuizCard(
                        quiz = quiz,
                        onStartClick = { onStartQuiz(quiz.id) },
                        onEditClick = { onEditQuiz(quiz.id) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    EduLinkTheme {
        ProfileScreen(contentPadding = PaddingValues())
    }
}
