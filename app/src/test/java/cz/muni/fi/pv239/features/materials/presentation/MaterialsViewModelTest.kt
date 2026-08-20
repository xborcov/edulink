package cz.muni.fi.pv239.features.materials.presentation

import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.MainDispatcherRule
import cz.muni.fi.pv239.features.materials.data.MaterialsLocalFileStore
import cz.muni.fi.pv239.features.materials.domain.MaterialsRepository
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilterOptions
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilters
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStat
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStatType
import cz.muni.fi.pv239.features.materials.domain.model.MaterialsPage
import cz.muni.fi.pv239.features.materials.domain.model.StudyMaterial
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MaterialsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<MaterialsRepository>()
    private val fileStore = mockk<MaterialsLocalFileStore>()
    private val auth = mockk<FirebaseAuth>()

    @Test
    fun `initial load exposes materials filters stats and file availability`() = runTest {
        stubAuth()
        stubFileAvailability(localMaterialIds = setOf("local"))
        stubInitialLoad(
            page = MaterialsPage(
                items = listOf(
                    material(id = "local", title = "Lokálny PDF"),
                    material(id = "remote", title = "Zdieľaný PDF")
                ),
                nextPageToken = "next"
            )
        )

        val viewModel = createViewModel()
        val state = viewModel.uiState.value

        assertFalse(state.hasLoadError)
        assertEquals("2", state.materialStats.first().value)
        assertEquals(listOf("Matematika"), state.availableCategories)
        assertEquals(listOf("PDF"), state.availableFileFormats)
        assertEquals("next", state.nextPageToken)
        assertEquals(listOf("Lokálny PDF", "Zdieľaný PDF"), state.studyMaterials.map { it.title })
        assertTrue(state.studyMaterials.first { it.id == "local" }.isFileAvailable)
        assertFalse(state.studyMaterials.first { it.id == "remote" }.isFileAvailable)
    }

    @Test
    fun `initial load failure shows error state`() = runTest {
        stubAuth()
        every { fileStore.fileFor(any()) } returns null
        coEvery { repository.getMaterialStats() } throws RuntimeException("stats failed")

        val viewModel = createViewModel()
        val state = viewModel.uiState.value

        assertTrue(state.hasLoadError)
        assertFalse(state.isLoading)
        assertTrue(state.studyMaterials.isEmpty())
    }

    @Test
    fun `load more appends next page and clears previous load error`() = runTest {
        stubAuth()
        stubFileAvailability(localMaterialIds = setOf("first", "second"))
        stubInitialLoad(
            page = MaterialsPage(
                items = listOf(material(id = "first", title = "Prvý materiál")),
                nextPageToken = "next"
            )
        )
        coEvery {
            repository.getStudyMaterials(
                query = "",
                filters = MaterialFilters(),
                pageToken = "next",
                pageSize = 4
            )
        } returns MaterialsPage(
            items = listOf(material(id = "second", title = "Druhý materiál")),
            nextPageToken = null
        )

        val viewModel = createViewModel()
        viewModel.onLoadMore()
        val state = viewModel.uiState.value

        assertFalse(state.hasLoadError)
        assertFalse(state.isLoadingMore)
        assertEquals(null, state.nextPageToken)
        assertEquals(listOf("Prvý materiál", "Druhý materiál"), state.studyMaterials.map { it.title })
        assertTrue(state.studyMaterials.all { it.isFileAvailable })
    }

    @Test
    fun `search failure clears stale results and shows error state`() = runTest {
        stubAuth()
        every { fileStore.fileFor(any()) } returns null
        stubInitialLoad(
            page = MaterialsPage(
                items = listOf(material(id = "first", title = "Prvý materiál")),
                nextPageToken = null
            )
        )
        coEvery {
            repository.getStudyMaterials(
                query = "bio",
                filters = MaterialFilters(),
                pageToken = null,
                pageSize = 4
            )
        } throws RuntimeException("search failed")

        val viewModel = createViewModel()
        viewModel.onSearchQueryChanged("bio")
        val state = viewModel.uiState.value

        assertEquals("bio", state.searchQuery)
        assertTrue(state.hasLoadError)
        assertTrue(state.studyMaterials.isEmpty())
        assertEquals(null, state.nextPageToken)
    }

    private fun createViewModel(): MaterialsViewModel =
        MaterialsViewModel(
            repository = repository,
            fileStore = fileStore,
            auth = auth
        )

    private fun stubAuth() {
        every { auth.currentUser } returns null
    }

    private fun stubFileAvailability(localMaterialIds: Set<String>) {
        every { fileStore.fileFor(any()) } answers {
            val materialId = firstArg<String>()
            if (materialId in localMaterialIds) File("$materialId.pdf") else null
        }
    }

    private fun stubInitialLoad(page: MaterialsPage) {
        coEvery { repository.getMaterialStats() } returns listOf(
            MaterialStat(value = "2", label = "PDF", type = MaterialStatType.PDF)
        )
        coEvery { repository.getMaterialFilterOptions() } returns MaterialFilterOptions(
            categories = listOf("Matematika"),
            fileFormats = listOf("PDF")
        )
        coEvery {
            repository.getStudyMaterials(
                query = "",
                filters = MaterialFilters(),
                pageToken = null,
                pageSize = 4
            )
        } returns page
    }

    private fun material(
        id: String,
        title: String
    ): StudyMaterial = StudyMaterial(
        id = id,
        title = title,
        category = "Matematika",
        description = "Popis",
        course = "PV239",
        fileFormat = "PDF",
        updatedAt = "Dnes"
    )
}
