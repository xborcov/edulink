package cz.muni.fi.pv239.features.materials.data

import cz.muni.fi.pv239.features.materials.domain.MaterialsRepository
import cz.muni.fi.pv239.features.materials.domain.model.CreateMaterialFile
import cz.muni.fi.pv239.features.materials.domain.model.CreateMaterialRequest
import cz.muni.fi.pv239.features.materials.domain.model.CreatedMaterial
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilterOptions
import cz.muni.fi.pv239.features.materials.domain.model.MaterialFilters
import cz.muni.fi.pv239.features.materials.domain.model.MaterialPreview
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStat
import cz.muni.fi.pv239.features.materials.domain.model.MaterialStatType
import cz.muni.fi.pv239.features.materials.domain.model.MaterialsPage
import cz.muni.fi.pv239.features.materials.domain.model.StudyMaterial
import cz.muni.fi.pv239.features.materials.domain.model.UpdateMaterialRequest
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

class FakeMaterialsRepository @Inject constructor() : MaterialsRepository {

    private val materialPreviews = mutableListOf(
        MaterialPreview(
            id = "matematicka-analyza",
            title = "Matematická analýza - Poznámky k skúške",
            category = "Matematika",
            description = "Kompletné poznámky z prednášok vrátane riešených príkladov.",
            course = "MA101 Matematická analýza",
            fileName = "matematicka-analyza-poznamky.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 3 dňami",
            uploaderId = "",
            uploaderName = "Zuzana Kováčová",
            uploaderFaculty = "Prírodovedecká fakulta"
        ),
        MaterialPreview(
            id = "java-vzorove-zadania",
            title = "Java - Vzorové zadania a riešenia",
            category = "Programovanie",
            description = "Zbierka vzorových zadaní z objektovo orientovaného programovania.",
            course = "PV239 Mobilné aplikácie",
            fileName = "java-vzorove-zadania.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 1 týždňom",
            uploaderId = "",
            uploaderName = "Martin Šimek",
            uploaderFaculty = "Fakulta informatiky"
        ),
        MaterialPreview(
            id = "fyzika-mechanika",
            title = "Fyzika 1 - Mechanika",
            category = "Fyzika",
            description = "Ručne písané poznámky z mechaniky vrátane odvodení vzorcov.",
            course = "FY101 Fyzika 1",
            fileName = "fyzika-mechanika-scan.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 5 dňami",
            uploaderId = "",
            uploaderName = "Tomáš Urban",
            uploaderFaculty = "Prírodovedecká fakulta"
        ),
        MaterialPreview(
            id = "mikroekonomia-skuska",
            title = "Mikroekonómia - Príprava na skúšku",
            category = "Ekonómia",
            description = "Prehľad tém a riešené úlohy z mikroekonómie.",
            course = "EC202 Mikroekonómia",
            fileName = "mikroekonomia-priprava.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 2 týždňami",
            uploaderId = "",
            uploaderName = "Lucia Marešová",
            uploaderFaculty = "Ekonomicko-správna fakulta"
        ),
        MaterialPreview(
            id = "organicka-chemia",
            title = "Organická chémia - Reakcie a mechanizmy",
            category = "Chémia",
            description = "Detailný prehľad organických reakcií a ich mechanizmov.",
            course = "CH305 Organická chémia",
            fileName = "organicka-chemia-mechanizmy.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 4 dňami",
            uploaderId = "",
            uploaderName = "Veronika Krištofová",
            uploaderFaculty = "Prírodovedecká fakulta"
        ),
        MaterialPreview(
            id = "databazy-sql-cheatsheet",
            title = "Databázové systémy - SQL cheat sheet",
            category = "Programovanie",
            description = "Prehľadný sprievodca SQL príkazmi a syntaxou.",
            course = "PB138 Databázové systémy",
            fileName = "sql-cheatsheet.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované včera",
            uploaderId = "",
            uploaderName = "Filip Hronec",
            uploaderFaculty = "Fakulta informatiky"
        )
    )

    override suspend fun getMaterialFilterOptions(): MaterialFilterOptions =
        MaterialFilterOptions(
            categories = materialPreviews
                .map(MaterialPreview::category)
                .distinct()
                .sorted(),
            fileFormats = materialPreviews
                .map(MaterialPreview::fileFormat)
                .distinct()
                .sorted()
        )

    override suspend fun getMaterialStats(): List<MaterialStat> = listOf(
        MaterialStat(
            value = "3.8k",
            label = "PDF",
            type = MaterialStatType.PDF
        ),
        MaterialStat(
            value = "1.4k",
            label = "Foto",
            type = MaterialStatType.PHOTO
        ),
        MaterialStat(
            value = "45k",
            label = "Stiahnutí",
            type = MaterialStatType.DOWNLOAD
        )
    )

    override suspend fun getStudyMaterials(
        query: String,
        filters: MaterialFilters,
        pageToken: String?,
        pageSize: Int
    ): MaterialsPage {
        val normalizedQuery = query.trim().lowercase()
        val matching = materialPreviews
            .map(MaterialPreview::toStudyMaterial)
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
        materialPreviews.firstOrNull { it.id == materialId }

    override suspend fun deleteMaterial(materialId: String) {
        materialPreviews.removeAll { it.id == materialId }
    }

    override suspend fun createMaterial(request: CreateMaterialRequest): CreatedMaterial {
        val materialId = uniqueMaterialId(request.title.toMaterialId())
        val material = MaterialPreview(
            id = materialId,
            title = request.title.trim(),
            category = request.category,
            description = request.description.trim(),
            course = request.course.trim(),
            fileName = request.file.name,
            fileFormat = request.file.toMaterialFileFormat(),
            updatedAt = "Aktualizované teraz",
            uploaderId = "",
            uploaderName = "Aktuálny používateľ",
            uploaderFaculty = request.uploaderFaculty.ifBlank { "Fakulta informatiky" }
        )

        materialPreviews.add(0, material)
        return CreatedMaterial(materialId = materialId)
    }

    override suspend fun updateMaterial(materialId: String, request: UpdateMaterialRequest): CreatedMaterial {
        val index = materialPreviews.indexOfFirst { it.id == materialId }
        require(index >= 0) { "Material not found" }

        val current = materialPreviews[index]
        materialPreviews[index] = current.copy(
            title = request.title.trim(),
            category = request.category,
            description = request.description.trim(),
            course = request.course.trim(),
            fileName = request.file?.name ?: current.fileName,
            fileFormat = request.file?.toMaterialFileFormat() ?: current.fileFormat,
            updatedAt = "Aktualizované teraz",
            uploaderFaculty = request.uploaderFaculty.ifBlank { current.uploaderFaculty }
        )

        return CreatedMaterial(materialId = materialId)
    }

    private fun uniqueMaterialId(baseId: String): String {
        var materialId = baseId
        var suffix = 2

        while (materialPreviews.any { it.id == materialId }) {
            materialId = "$baseId-$suffix"
            suffix += 1
        }

        return materialId
    }
}

private fun MaterialPreview.toStudyMaterial(): StudyMaterial =
    StudyMaterial(
        id = id,
        title = title,
        category = category,
        description = description,
        course = course,
        fileFormat = fileFormat,
        updatedAt = updatedAt
    )

private fun String.toMaterialId(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
    return normalized
        .replace("\\p{Mn}+".toRegex(), "")
        .lowercase(Locale.ROOT)
        .replace("[^a-z0-9]+".toRegex(), "-")
        .trim('-')
        .ifBlank { "material" }
}

private fun CreateMaterialFile.toMaterialFileFormat(): String =
    when {
        mimeType == "application/pdf" || name.endsWith(".pdf", ignoreCase = true) -> "PDF"
        mimeType?.startsWith("image/") == true -> "Obrázok"
        else -> mimeType ?: "Súbor"
    }
