package cz.muni.fi.pv239.features.quizzes.data.model

data class QuestionAnswer(
    val questionText: String = "",
    val selectedAnswer: String = "",
    val correctAnswer: String = "",
    val isCorrect: Boolean = false
)

data class QuizAttempt(
    val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val quiz: Quiz = Quiz(),

    val score: Int = 0,
    val maxScore: Int = 0,
    val scorePercentage: Int = 0,
    val timeSpentSeconds: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val answers: List<QuestionAnswer> = emptyList()
) {
    val correctAnswers: Int get() = score
    val totalQuestions: Int get() = maxScore

    val formattedTime: String get() {
        val mins = timeSpentSeconds / 60
        val secs = timeSpentSeconds % 60
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", mins, secs)
    }

    val relativeTimestamp: String get() = android.text.format.DateUtils.getRelativeTimeSpanString(timestamp).toString()

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromJson(json: Map<String, Any?>): QuizAttempt = QuizAttempt(
            id = json["id"] as? String ?: "",
            userId = json["userId"] as? String ?: "",
            quizId = json["quizId"] as? String ?: "",
            quizTitle = json["quizTitle"] as? String ?: "",
            score = (json["score"] as? Number)?.toInt() ?: 0,
            maxScore = (json["maxScore"] as? Number)?.toInt() ?: 0,
            scorePercentage = (json["scorePercentage"] as? Number)?.toInt() ?: 0,
            timeSpentSeconds = (json["timeSpentSeconds"] as? Number)?.toInt() ?: 0,
            timestamp = (json["timestamp"] as? Number)?.toLong() ?: System.currentTimeMillis(),
            answers = (json["answers"] as? List<Map<String, Any?>>)?.map { item ->
                QuestionAnswer(
                    questionText = item["questionText"] as? String ?: "",
                    selectedAnswer = item["selectedAnswer"] as? String ?: "",
                    correctAnswer = item["correctAnswer"] as? String ?: "",
                    isCorrect = item["isCorrect"] as? Boolean ?: false
                )
            } ?: emptyList()
        )

        fun toJson(attempt: QuizAttempt): Map<String, Any?> = mapOf(
            "userId" to attempt.userId,
            "quizId" to attempt.quizId,
            "quizTitle" to attempt.quizTitle,
            "score" to attempt.score,
            "maxScore" to attempt.maxScore,
            "scorePercentage" to attempt.scorePercentage,
            "timeSpentSeconds" to attempt.timeSpentSeconds,
            "timestamp" to attempt.timestamp,
            "answers" to attempt.answers.map {
                mapOf(
                    "questionText" to it.questionText,
                    "selectedAnswer" to it.selectedAnswer,
                    "correctAnswer" to it.correctAnswer,
                    "isCorrect" to it.isCorrect
                )
            }
        )
    }
}
