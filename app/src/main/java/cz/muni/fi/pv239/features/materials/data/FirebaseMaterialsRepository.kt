package cz.muni.fi.pv239.features.materials.data

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import cz.muni.fi.pv239.features.materials.data.model.Material
import cz.muni.fi.pv239.features.materials.domain.MaterialsRepository
import cz.muni.fi.pv239.features.materials.domain.model.CreateMaterialFile
import cz.muni.fi.pv239.features.materials.domain.model.CreateMaterialRequest
import cz.muni.fi.pv239.features.materials.domain.model.CreatedMaterial
import cz.muni.fi.pv239.features.materials.domain.model.MaterialCategories
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilterOptions
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilters
import cz.muni.fi.pv239.features.materials.domain.model.MaterialPreview
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStat
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStatType
import cz.muni.fi.pv239.features.materials.domain.model.MaterialsPage
import cz.muni.fi.pv239.features.materials.domain.model.StudyMaterial
import cz.muni.fi.pv239.features.materials.domain.model.UpdateMaterialRequest
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseMaterialsRepository @Inject constructor(
    private val service: MaterialsService,
    private val fileStore: MaterialsLocalFileStore,
    private val auth: FirebaseAuth,
) : MaterialsRepository {

    suspend fun seedIfEmpty(materials: List<Material>) {
        service.seedIfEmpty(materials)
    }

    override suspend fun getMaterialStats(): List<MaterialStat> {
        val all = service.getAllMaterials()
        val pdfCount = all.count { it.fileFormat.equals("PDF", ignoreCase = true) }
        val photoCount = all.count { it.fileFormat.equals("Obrázok", ignoreCase = true) }
        return listOf(
            MaterialStat(value = pdfCount.toString(), label = "PDF", type = MaterialStatType.PDF),
            MaterialStat(value = photoCount.toString(), label = "Foto", type = MaterialStatType.PHOTO),
            MaterialStat(value = all.size.toString(), label = "Materiálov", type = MaterialStatType.DOWNLOAD),
        )
    }

    override suspend fun getMaterialFilterOptions(): MaterialFilterOptions {
        val fileFormats = service.getAllMaterials()
            .map(Material::fileFormat)
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
        return MaterialFilterOptions(
            categories = MaterialCategories.ALL,
            fileFormats = fileFormats,
        )
    }

    override suspend fun getStudyMaterials(
        query: String,
        filters: MaterialFilters,
        pageToken: String?,
        pageSize: Int,
    ): MaterialsPage {
        val normalizedQuery = query.trim().lowercase()
        val matching = service.getAllMaterials()
            .map { it.toPreview().toStudyMaterial() }
            .filter { material ->
                val matchesQuery = normalizedQuery.isEmpty() ||
                    material.title.contains(normalizedQuery, ignoreCase = true) ||
                    material.category.contains(normalizedQuery, ignoreCase = true) ||
                    material.course.contains(normalizedQuery, ignoreCase = true) ||
                    material.description.contains(normalizedQuery, ignoreCase = true)
                val matchesCategory = filters.categories.isEmpty() ||
                    material.category in filters.categories
                val matchesFileFormat = filters.fileFormats.isEmpty() ||
                    material.fileFormat in filters.fileFormats
                matchesQuery && matchesCategory && matchesFileFormat
            }

        val effectivePageSize = pageSize.coerceAtLeast(1)
        val offset = pageToken?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val items = matching.drop(offset).take(effectivePageSize)
        val nextOffset = offset + items.size
        val nextPageToken = if (nextOffset < matching.size) nextOffset.toString() else null

        return MaterialsPage(items = items, nextPageToken = nextPageToken)
    }

    override suspend fun getMaterialPreview(materialId: String): MaterialPreview? =
        service.getMaterial(materialId)?.toPreview()

    override suspend fun deleteMaterial(materialId: String) {
        service.deleteMaterial(materialId)
        fileStore.delete(materialId)
    }

    override suspend fun createMaterial(request: CreateMaterialRequest): CreatedMaterial {
        val user = auth.currentUser
            ?: throw IllegalStateException("Not authenticated")

        val now = System.currentTimeMillis()
        val material = Material(
            title = request.title.trim(),
            course = request.course.trim(),
            category = request.category,
            description = request.description.trim(),
            fileName = request.file.name,
            fileFormat = request.file.toMaterialFileFormat(),
            uploaderId = user.uid,
            uploaderName = user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email
                ?: "Neznámy",
            uploaderFaculty = request.uploaderFaculty.trim(),
            createdAt = now,
            updatedAt = now,
        )

        val docId = service.createMaterial(material)
        fileStore.saveFile(docId, Uri.parse(request.file.uri), request.file.name)

        return CreatedMaterial(materialId = docId)
    }

    override suspend fun updateMaterial(materialId: String, request: UpdateMaterialRequest): CreatedMaterial {
        val user = auth.currentUser
            ?: throw IllegalStateException("Not authenticated")
        val existing = service.getMaterial(materialId)
            ?: throw IllegalArgumentException("Material not found")

        if (existing.uploaderId.isNotBlank() && existing.uploaderId != user.uid) {
            throw IllegalStateException("Cannot edit material owned by another user")
        }

        val replacementFile = request.file
        val updated = existing.copy(
            title = request.title.trim(),
            course = request.course.trim(),
            category = request.category,
            description = request.description.trim(),
            uploaderFaculty = request.uploaderFaculty.trim(),
            fileName = replacementFile?.name ?: existing.fileName,
            fileFormat = replacementFile?.toMaterialFileFormat() ?: existing.fileFormat,
            updatedAt = System.currentTimeMillis(),
        )

        service.updateMaterial(materialId, updated)

        if (replacementFile != null) {
            fileStore.delete(materialId)
            fileStore.saveFile(materialId, Uri.parse(replacementFile.uri), replacementFile.name)
        }

        return CreatedMaterial(materialId = materialId)
    }
}

private fun Material.toPreview(): MaterialPreview = MaterialPreview(
    id = id,
    title = title,
    category = category,
    description = description,
    course = course,
    fileName = fileName,
    fileFormat = fileFormat,
    updatedAt = formatUpdatedAt(updatedAt.takeIf { it > 0L } ?: createdAt),
    uploaderId = uploaderId,
    uploaderName = uploaderName,
    uploaderFaculty = uploaderFaculty,
)

private fun MaterialPreview.toStudyMaterial(): StudyMaterial = StudyMaterial(
    id = id,
    title = title,
    category = category,
    description = description,
    course = course,
    fileFormat = fileFormat,
    updatedAt = updatedAt,
)

private fun CreateMaterialFile.toMaterialFileFormat(): String =
    when {
        mimeType == "application/pdf" || name.endsWith(".pdf", ignoreCase = true) -> "PDF"
        mimeType?.startsWith("image/") == true -> "Obrázok"
        else -> mimeType ?: "Súbor"
    }

private fun formatUpdatedAt(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return ""
    return DateFormat
        .getDateInstance(DateFormat.MEDIUM)
        .format(Date(timestampMillis))
}
