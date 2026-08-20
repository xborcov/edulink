package cz.muni.fi.pv239.features.quizzes.data.model

import cz.muni.fi.pv239.R

enum class QuizDifficulty(val labelResId: Int) {
    EASY(R.string.difficulty_easy),
    MEDIUM(R.string.difficulty_medium),
    HARD(R.string.difficulty_hard),
    EXPERT(R.string.difficulty_expert);

    companion object {
        fun fromString(value: String): QuizDifficulty {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: EASY
        }
    }
}
