package cz.muni.fi.pv239.features.materials.data.model

data class Material(
    val id: String = "",
    val title: String = "",
    val course: String = "",
    val category: String = "",
    val description: String = "",
    val fileName: String = "",
    val fileFormat: String = "",
    val uploaderId: String = "",
    val uploaderName: String = "",
    val uploaderFaculty: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
) {
    companion object {
        fun fromJson(json: Map<String, Any?>): Material = Material(
            id = json["id"] as? String ?: "",
            title = json["title"] as? String ?: "",
            course = json["course"] as? String ?: "",
            category = json["category"] as? String ?: "",
            description = json["description"] as? String ?: "",
            fileName = json["fileName"] as? String ?: "",
            fileFormat = json["fileFormat"] as? String ?: "",
            uploaderId = json["uploaderId"] as? String ?: "",
            uploaderName = json["uploaderName"] as? String ?: "",
            uploaderFaculty = json["uploaderFaculty"] as? String ?: "",
            createdAt = (json["createdAt"] as? Number)?.toLong() ?: 0L,
            updatedAt = (json["updatedAt"] as? Number)?.toLong() ?: 0L,
        )

        fun toJson(material: Material): Map<String, Any?> = mapOf(
            "id" to material.id,
            "title" to material.title,
            "course" to material.course,
            "category" to material.category,
            "description" to material.description,
            "fileName" to material.fileName,
            "fileFormat" to material.fileFormat,
            "uploaderId" to material.uploaderId,
            "uploaderName" to material.uploaderName,
            "uploaderFaculty" to material.uploaderFaculty,
            "createdAt" to material.createdAt,
            "updatedAt" to material.updatedAt,
        )
    }
}
