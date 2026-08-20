package cz.muni.fi.pv239.features.materials.domain.model

data class MaterialStat(
    val value: String,
    val label: String,
    val type: MaterialStatType
)

enum class MaterialStatType {
    PDF,
    PHOTO,
    DOWNLOAD
}

data class StudyMaterial(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val course: String,
    val fileFormat: String,
    val updatedAt: String
)

data class MaterialFilters(
    val categories: Set<String> = emptySet(),
    val fileFormats: Set<String> = emptySet()
) {
    val isEmpty: Boolean
        get() = categories.isEmpty() && fileFormats.isEmpty()
}

data class MaterialFilterOptions(
    val categories: List<String>,
    val fileFormats: List<String>
)

data class MaterialsPage(
    val items: List<StudyMaterial>,
    val nextPageToken: String?
)

data class MaterialPreview(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val course: String,
    val fileName: String,
    val fileFormat: String,
    val updatedAt: String,
    val uploaderId: String,
    val uploaderName: String,
    val uploaderFaculty: String
)

data class CreateMaterialRequest(
    val title: String,
    val course: String,
    val category: String,
    val description: String,
    val uploaderFaculty: String,
    val file: CreateMaterialFile
)

data class UpdateMaterialRequest(
    val title: String,
    val course: String,
    val category: String,
    val description: String,
    val uploaderFaculty: String,
    val file: CreateMaterialFile?
)

data class CreateMaterialFile(
    val uri: String,
    val name: String,
    val mimeType: String?
)

data class CreatedMaterial(
    val materialId: String
)
