package cz.muni.fi.pv239.features.quizzes.data.model

data class Quiz(
    val id: String = "",
    val creatorId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val difficulty: String = "",
    val questionCount: Int = 0,
    val durationMinutes: Int = 0,
    val attemptCount: Int = 0,
    val averageScore: Int = 0,
    val creatorName: String = "",
    val createdAt: String = "",
    val history: QuizHistory? = null,
    val questions: List<Question> = emptyList()
) {
    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromJson(json: Map<String, Any?>): Quiz = Quiz(
            id = json["id"] as? String ?: "",
            creatorId = json["creatorId"] as? String ?: "",
            title = json["title"] as? String ?: "",
            description = json["description"] as? String ?: "",
            category = json["category"] as? String ?: "",
            difficulty = json["difficulty"] as? String ?: "",
            questionCount = (json["questionCount"] as? Number)?.toInt() ?: 0,
            durationMinutes = (json["durationMinutes"] as? Number)?.toInt() ?: 0,
            attemptCount = (json["attemptCount"] as? Number)?.toInt() ?: 0,
            averageScore = (json["averageScore"] as? Number)?.toInt() ?: 0,
            creatorName = json["creatorName"] as? String ?: "",
            createdAt = json["createdAt"] as? String ?: "",
            history = (json["history"] as? Map<String, Any?>)?.let { QuizHistory.fromJson(it) },
            questions = (json["questions"] as? List<Map<String, Any?>>)?.map { Question.fromJson(it) } ?: emptyList()
        )

        fun toJson(quiz: Quiz): Map<String, Any?> = mapOf(
            "id" to quiz.id,
            "creatorId" to quiz.creatorId,
            "title" to quiz.title,
            "description" to quiz.description,
            "category" to quiz.category,
            "difficulty" to quiz.difficulty,
            "questionCount" to quiz.questionCount,
            "durationMinutes" to quiz.durationMinutes,
            "attemptCount" to quiz.attemptCount,
            "averageScore" to quiz.averageScore,
            "creatorName" to quiz.creatorName,
            "createdAt" to quiz.createdAt,
            "history" to quiz.history?.let { QuizHistory.toJson(it) },
            "questions" to quiz.questions.map { Question.toJson(it) }
        )
    }
}

data class Question(
    val id: String = "",
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0
) {
    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromJson(json: Map<String, Any?>): Question = Question(
            id = json["id"] as? String ?: "",
            text = json["text"] as? String ?: "",
            options = (json["options"] as? List<String>) ?: emptyList(),
            correctAnswerIndex = (json["correctAnswerIndex"] as? Number)?.toInt() ?: 0
        )

        fun toJson(question: Question): Map<String, Any?> = mapOf(
            "id" to question.id,
            "text" to question.text,
            "options" to question.options,
            "correctAnswerIndex" to question.correctAnswerIndex
        )
    }
}

data class QuizHistory(
    val score: Int,
    val maxScore: Int,
    val timeAgo: String,
    val durationSpentMinutes: Int,
    val scorePercentage: Int
) {
    companion object {
        fun fromJson(json: Map<String, Any?>): QuizHistory = QuizHistory(
            score = (json["score"] as? Number)?.toInt() ?: 0,
            maxScore = (json["maxScore"] as? Number)?.toInt() ?: 0,
            timeAgo = json["timeAgo"] as? String ?: "",
            durationSpentMinutes = (json["durationSpentMinutes"] as? Number)?.toInt() ?: 0,
            scorePercentage = (json["scorePercentage"] as? Number)?.toInt() ?: 0
        )

        fun toJson(history: QuizHistory): Map<String, Any?> = mapOf(
            "score" to history.score,
            "maxScore" to history.maxScore,
            "timeAgo" to history.timeAgo,
            "durationSpentMinutes" to history.durationSpentMinutes,
            "scorePercentage" to history.scorePercentage
        )
    }
}

data class QuizStats(
    val completedCount: Int,
    val averageScore: Int,
    val createdCount: Int,
    val totalTimeMinutes: Int
)
