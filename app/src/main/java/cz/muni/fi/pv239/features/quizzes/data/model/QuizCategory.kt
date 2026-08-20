package cz.muni.fi.pv239.features.quizzes.data.model

data class QuizCategory(
    val id: String = "",
    val name: String = "",
) {
    companion object {
        fun fromJson(json: Map<String, Any?>): QuizCategory = QuizCategory(
            id = json["id"] as? String ?: "",
            name = json["name"] as? String ?: "",
        )

        fun toJson(category: QuizCategory): Map<String, Any?> = mapOf(
            "id" to category.id,
            "name" to category.name,
        )
    }
}
