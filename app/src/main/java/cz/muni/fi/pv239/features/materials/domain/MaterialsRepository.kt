package cz.muni.fi.pv239.features.materials.domain

import cz.muni.fi.pv239.features.materials.domain.model.CreateMaterialRequest
import cz.muni.fi.pv239.features.materials.domain.model.CreatedMaterial
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilterOptions
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilters
import cz.muni.fi.pv239.features.materials.domain.model.MaterialPreview
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStat
import cz.muni.fi.pv239.features.materials.domain.model.MaterialsPage
import cz.muni.fi.pv239.features.materials.domain.model.UpdateMaterialRequest

interface MaterialsRepository {
    suspend fun getMaterialStats(): List<MaterialStat>

    suspend fun getMaterialFilterOptions(): MaterialFilterOptions

    suspend fun getStudyMaterials(
        query: String = "",
        filters: MaterialFilters = MaterialFilters(),
        pageToken: String? = null,
        pageSize: Int = DEFAULT_PAGE_SIZE
    ): MaterialsPage

    suspend fun getMaterialPreview(materialId: String): MaterialPreview?

    suspend fun createMaterial(request: CreateMaterialRequest): CreatedMaterial

    suspend fun updateMaterial(materialId: String, request: UpdateMaterialRequest): CreatedMaterial

    suspend fun deleteMaterial(materialId: String)

    companion object {
        const val DEFAULT_PAGE_SIZE: Int = 20
    }
}
