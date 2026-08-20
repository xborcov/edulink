package cz.muni.fi.pv239.features.quizzes.data

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import cz.muni.fi.pv239.features.quizzes.data.model.QuizAttempt
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.features.quizzes.data.model.QuizStats
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizService @Inject constructor(
    firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("quizzes")
    private val attemptsCollection = firestore.collection("attempts")
    private val categoriesCollection = firestore.collection("quiz_categories")

    /**
     * Returns a real-time stream of all categories.
     */
    fun getCategoriesFlow(): Flow<List<QuizCategory>> = callbackFlow {
        val subscription = categoriesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("QuizService", "Error listening to categories", error)
                close(error)
                return@addSnapshotListener
            }

            val categories = snapshot?.documents?.mapNotNull { doc ->
                doc.data?.let { data ->
                    val mutableData = data.toMutableMap()
                    mutableData["id"] = doc.id
                    QuizCategory.fromJson(mutableData)
                }
            } ?: emptyList()

            trySend(categories)
        }
        awaitClose { subscription.remove() }
    }

    /**
     * Creates a new category.
     */
    suspend fun addCategory(category: QuizCategory): String {
        return try {
            val json = QuizCategory.toJson(category).toMutableMap()
            json.remove("id")
            val docRef = categoriesCollection.add(json).await()
            docRef.id
        } catch (e: Exception) {
            Log.e("QuizService", "Error creating category", e)
            throw e
        }
    }

    /**
     * Seeds categories if empty.
     */
    suspend fun seedCategoriesIfEmpty(categories: List<QuizCategory>) {
        try {
            val snapshot = categoriesCollection.limit(1).get().await()
            if (snapshot.isEmpty) {
                Log.d("QuizService", "Seeding database with ${categories.size} categories")
                categories.forEach { category ->
                    val json = QuizCategory.toJson(category).toMutableMap()
                    val id = json.remove("id") as? String
                    if (id != null) {
                        categoriesCollection.document(id).set(json).await()
                    } else {
                        categoriesCollection.add(json).await()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("QuizService", "Error during seeding categories", e)
        }
    }

    /**
     * Returns a real-time stream of all quizzes.
     */
    fun getQuizzesFlow(): Flow<List<Quiz>> = callbackFlow {
        val subscription = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("QuizService", "Error listening to quizzes", error)
                close(error)
                return@addSnapshotListener
            }

            val quizzes = snapshot?.documents?.mapNotNull { doc ->
                doc.data?.let { data ->
                    val mutableData = data.toMutableMap()
                    mutableData["id"] = doc.id
                    Quiz.fromJson(mutableData)
                }
            } ?: emptyList()

            trySend(quizzes)
        }
        awaitClose { subscription.remove() }
    }

    /**
     * Returns a real-time stream of a single quiz by ID.
     */
    fun getQuizFlow(id: String): Flow<Quiz?> = callbackFlow {
        val subscription = collection.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("QuizService", "Error listening to quiz $id", error)
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val data = snapshot.data?.toMutableMap() ?: mutableMapOf()
                data["id"] = snapshot.id
                trySend(Quiz.fromJson(data))
            } else {
                trySend(null)
            }
        }
        awaitClose { subscription.remove() }
    }

    /**
     * Creates a new quiz in Firestore and returns its generated ID.
     */
    suspend fun createQuiz(quiz: Quiz): String {
        return try {
            val json = Quiz.toJson(quiz).toMutableMap()
            json.remove("id")
            val docRef = collection.add(json).await()
            docRef.id
        } catch (e: Exception) {
            Log.e("QuizService", "Error creating quiz", e)
            throw e
        }
    }

    /**
     * Updates an existing quiz in Firestore.
     */
    suspend fun updateQuiz(quiz: Quiz) {
        try {
            val json = Quiz.toJson(quiz).toMutableMap()
            val id =
                json.remove("id") as? String ?: throw IllegalArgumentException("Quiz ID is missing")
            collection.document(id).set(json).await()
        } catch (e: Exception) {
            Log.e("QuizService", "Error updating quiz ${quiz.id}", e)
            throw e
        }
    }

    /**
     * Increments the attempt count for a specific quiz.
     */
    suspend fun incrementAttemptCount(id: String) {
        try {
            collection.document(id).update("attemptCount", FieldValue.increment(1)).await()
        } catch (e: Exception) {
            Log.e("QuizService", "Error incrementing attempt count for $id", e)
            throw e
        }
    }

    /**
     * Returns the total number of recorded quiz attempts.
     */
    suspend fun getAttemptCount(): Int =
        runCatching { attemptsCollection.get().await().size() }.getOrDefault(0)

    /**
     * Seeds the database with mock data if it is currently empty.
     */
    suspend fun seedIfEmpty(quizzes: List<Quiz>) {
        try {
            val snapshot = collection.limit(1).get().await()
            if (snapshot.isEmpty) {
                Log.d("QuizService", "Seeding database with ${quizzes.size} quizzes")
                quizzes.forEach { createQuiz(it) }
            }
        } catch (e: Exception) {
            Log.e("QuizService", "Error during seeding operation", e)
        }
    }

    /**
     * Saves a quiz attempt to Firestore.
     */
    suspend fun saveQuizAttempt(attempt: QuizAttempt) {
        try {
            val json = QuizAttempt.toJson(attempt)
            val docId = "${attempt.userId}_${attempt.quizId}"
            attemptsCollection.document(docId).set(json).await()
        } catch (e: Exception) {
            Log.e("QuizService", "Error saving quiz attempt", e)
            throw e
        }
    }

    /**
     * Returns a real-time stream of quiz attempts for a specific user, showing only the last attempt per quiz.
     */
    fun getUserHistoryFlow(userId: String): Flow<List<QuizAttempt>> {
        return combine(
            getUserAttemptsFlow(userId),
            getQuizzesFlow()
        ) { attempts, quizzes ->

            val quizzesById = quizzes.associateBy { it.id }

            attempts.map { attempt ->
                attempt.copy(
                    quiz = quizzesById[attempt.quizId] ?: Quiz()
                )
            }
        }
    }

    private fun getUserAttemptsFlow(userId: String): Flow<List<QuizAttempt>> = callbackFlow {
        val subscription = attemptsCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("QuizService", "Error listening to user attempts", error)
                    close(error)
                    return@addSnapshotListener
                }

                val attempts = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { data ->
                        val mutableData = data.toMutableMap()
                        mutableData["id"] = doc.id
                        QuizAttempt.fromJson(mutableData)
                    }
                }
                    ?.sortedByDescending { it.timestamp }
                    ?.distinctBy { it.quizId }
                    ?: emptyList()

                trySend(attempts)
            }

        awaitClose { subscription.remove() }
    }

    /**
     * Returns a real-time stream of quizzes created by a specific user.
     */
    fun getUserQuizzesFlow(userId: String): Flow<List<Quiz>> = callbackFlow {
        val subscription = collection
            .whereEqualTo("creatorId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("QuizService", "Error listening to user quizzes", error)
                    close(error)
                    return@addSnapshotListener
                }

                val quizzes = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { data ->
                        val mutableData = data.toMutableMap()
                        mutableData["id"] = doc.id
                        Quiz.fromJson(mutableData)
                    }
                } ?: emptyList()

                trySend(quizzes)
            }
        awaitClose { subscription.remove() }
    }

    /**
     * Derived statistics for the current user.
     */
    fun getUserStatsFlow(userId: String?): Flow<QuizStats> {
        if (userId == null) return flowOf(QuizStats(0, 0, 0, 0))

        return combine(
            getUserQuizzesFlow(userId),
            getUserHistoryFlow(userId)
        ) { createdQuizzes, history ->
            val completedCount = history.size
            val avgScore = if (history.isNotEmpty()) {
                history.sumOf { it.scorePercentage } / history.size
            } else 0
            val totalTimeSeconds = history.sumOf { it.timeSpentSeconds }

            QuizStats(
                completedCount = completedCount,
                averageScore = avgScore,
                createdCount = createdQuizzes.size,
                totalTimeMinutes = totalTimeSeconds / 60
            )
        }
    }
}
