package cz.muni.fi.pv239.features.home.presentation

import cz.muni.fi.pv239.MainDispatcherRule
import cz.muni.fi.pv239.features.materials.data.MaterialsService
import cz.muni.fi.pv239.features.materials.data.model.Material
import cz.muni.fi.pv239.features.quizzes.data.QuizService
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val materialsService = mockk<MaterialsService>()
    private val quizService = mockk<QuizService>()

    @Test
    fun `refresh exposes current home statistics`() = runTest {
        coEvery { materialsService.getAllMaterials() } returns listOf(
            material(id = "m1", uploaderId = "author-1"),
            material(id = "m2", uploaderId = "author-1"),
            material(id = "m3", uploaderId = "author-2"),
            material(id = "m4", uploaderId = "")
        )
        every { quizService.getQuizzesFlow() } returns flowOf(
            listOf(Quiz(id = "q1"), Quiz(id = "q2"))
        )
        coEvery { quizService.getAttemptCount() } returns 5

        val viewModel = HomeViewModel(materialsService, quizService)

        assertEquals(
            HomeUiState(
                materialsCount = 4,
                quizzesCount = 2,
                authorsCount = 2,
                quizAttemptsCount = 5
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun `refresh falls back to zeroes when services fail`() = runTest {
        coEvery { materialsService.getAllMaterials() } throws RuntimeException("materials failed")
        every { quizService.getQuizzesFlow() } throws RuntimeException("quizzes failed")
        coEvery { quizService.getAttemptCount() } throws RuntimeException("attempts failed")

        val viewModel = HomeViewModel(materialsService, quizService)

        assertEquals(HomeUiState(), viewModel.uiState.value)
    }

    private fun material(
        id: String,
        uploaderId: String
    ): Material = Material(
        id = id,
        uploaderId = uploaderId
    )
}
