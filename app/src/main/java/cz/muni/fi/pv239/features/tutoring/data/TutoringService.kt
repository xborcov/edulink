package cz.muni.fi.pv239.features.tutoring.data

import android.content.Context
import android.content.Intent
import android.os.SystemClock.sleep
import android.provider.CalendarContract
import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPost
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringSession
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TutoringService @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val TAG = "TutoringService"

    private val postsCollection = firestore.collection("tutoring-posts")
    private val sessionsCollection = firestore.collection("tutoring-sessions")


    /**
     * Returns a real-time stream of all tutoring posts.
     */
    fun getTutoringPosts(): Flow<List<TutoringPost>> =
        getEntitiesFlow(
            collection = postsCollection,
            query = { whereEqualTo("status", TutoringStatus.AVAILABLE.name) },
            mapper = { TutoringPost.fromJson(it) }
        ).map { posts ->
            val now = Timestamp.now()
            posts.filter { it.timeTo?.let { t -> t >= now } == true }
                .sortedBy { it.timeFrom }
        }

    /**
     * Returns a real-time stream of all tutoring posts made by the given user.
     */
    fun getUserTutoringPosts(userId: String): Flow<List<TutoringPost>> =
        getEntitiesFlow(
            collection = postsCollection,
            query = { whereEqualTo("authorId", userId) },
            mapper = { TutoringPost.fromJson(it) }
        )

    /**
     * Returns a real-time stream of all tutoring sessions.
     */
    fun getTutoringSessions(): Flow<List<TutoringSession>> =
        getEntitiesFlow(
            collection = sessionsCollection,
            mapper = { TutoringSession.fromJson(it) }
        ).map { sessions ->
            sessions.sortedByDescending { it.timeFrom }
        }

    /**
     * Returns a real-time stream of all tutoring sessions made by the given user.
     */
    fun getUserTutoringSessions(userId: String): Flow<List<TutoringSession>> =
        combine(
            getEntitiesFlow(
                collection = sessionsCollection,
                query = { whereEqualTo("studentId", userId) },
                mapper = { TutoringSession.fromJson(it) }
            ),
            getEntitiesFlow(
                collection = sessionsCollection,
                query = { whereEqualTo("tutorId", userId) },
                mapper = { TutoringSession.fromJson(it) }
            )
        ) { studentSessions, tutorSessions ->
            (studentSessions + tutorSessions)
                .distinctBy { it.id }
                .sortedByDescending { it.timeFrom }
        }

    /**
     * Creates a new tutoring post in Firestore and returns its generated ID.
     */
    suspend fun createTutoringPost(post: TutoringPost): String {
        return createEntity(TutoringPost.toJson(post), postsCollection)
    }

    /**
     * Creates a new tutoring session in Firestore and returns its generated ID.
     */
    suspend fun createTutoringSession(session: TutoringSession): String {
        return createEntity(TutoringSession.toJson(session), sessionsCollection)
    }

    /**
     * Updates an existing tutoring post in Firestore.
     */
    suspend fun updateTutoringPost(post: TutoringPost) {
        return updateEntity(TutoringPost.toJson(post), postsCollection)
    }

    /**
     * Updates an existing tutoring session in Firestore.
     */
    suspend fun updateTutoringSession(session: TutoringSession) {
        return updateEntity(TutoringSession.toJson(session), sessionsCollection)
    }

    /**
     * Marks a tutoring post as SCHEDULED and creates a tutoring session.
     */
    suspend fun reserve(post: TutoringPost, session: TutoringSession) {
        try {
            firestore.runTransaction { transaction ->
                val postRef = postsCollection.document(post.id)

                val snapshot = transaction.get(postRef)
                val currentStatus = snapshot.getString("status")
                if (currentStatus != TutoringStatus.AVAILABLE.name) {
                    throw IllegalStateException("Post is no longer available")
                }

                val newSessionRef = sessionsCollection.document()
                val sessionJson = TutoringSession.toJson(session).toMutableMap().apply {
                    this["id"] = newSessionRef.id
                }
                transaction.update(postRef, "status", TutoringStatus.SCHEDULED.name)
                transaction.set(newSessionRef, sessionJson)
            }.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error reserving tutoring post ${post.id}", e)
            throw e
        }
    }

    /**
     * Cancels a tutoring session and optionally makes the associated post available again.
     */
    suspend fun cancelTutoringSession(sessionId: String, postId: String?) {
        try {
            firestore.runTransaction { transaction ->
                val sessionRef = sessionsCollection.document(sessionId)
                transaction.update(sessionRef, "status", TutoringStatus.CANCELLED.name)

                if (postId != null) {
                    val postRef = postsCollection.document(postId)
                    transaction.update(postRef, "status", TutoringStatus.AVAILABLE.name)
                }
            }.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling tutoring session $sessionId", e)
            throw e
        }
    }

    /**
     * Mark session as completed.
     */
    suspend fun completeTutoringSession(sessionId: String) {
        try {
            sessionsCollection.document(sessionId)
                .update("status", TutoringStatus.COMPLETED.name)
                .await()
        } catch (e: Exception) {
            Log.e(TAG, "Error completing tutoring session $sessionId", e)
            throw e
        }
    }

    /**
     * Marks all posts that have already ended as EXPIRED.
     */
    suspend fun cleanupExpiredPosts() {
        try {
            val now = Timestamp.now()
            val availablePosts = postsCollection
                .whereEqualTo("status", TutoringStatus.AVAILABLE.name)
                .get()
                .await()

            val postsToUpdate = availablePosts.documents.filter {
                val timeTo = it.getTimestamp("timeTo")
                timeTo != null && timeTo < now
            }

            if (postsToUpdate.isEmpty()) return

            firestore.runBatch { batch ->
                for (doc in postsToUpdate) {
                    batch.update(doc.reference, "status", TutoringStatus.EXPIRED.name)
                }
            }.await()
            Log.d(TAG, "Cleaned up ${postsToUpdate.size} expired posts")
        } catch (e: Exception) {
            Log.e(TAG, "Error cleaning up expired posts", e)
        }
    }

    /**
     * Deletes a tutoring post from Firestore.
     */
    suspend fun deleteTutoringPost(id: String) {
        if (id.isBlank()) {
            Log.e(TAG, "Error deleting tutoring post: ID is missing")
            return
        }
        try {
            postsCollection.document(id).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting entity $id from the tutoring-posts collection.", e)
            throw e
        }
    }

    /**
     * Save tutoring session to Calendar.
     */
    fun saveSessionToCalendar(session: TutoringSession, context: Context) {
        if (session.timeFrom == null || session.timeTo == null) {
            Log.e(TAG, "Error saving session to calendar: timeFrom or timeTo is null")
            return
        }

        val startMillis = session.timeFrom.toInstant().toEpochMilli()
        val endMillis = session.timeTo.toInstant().toEpochMilli()

        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
            .putExtra(CalendarContract.Events.TITLE, "${session.course} - ${session.tutorName}")
            .putExtra(CalendarContract.Events.DESCRIPTION, session.note)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, session.place)
            .putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)

        context.startActivity(intent)
    }


    /**
     * Seeds the database with mock data if it is currently empty.
     */
    suspend fun seedIfEmpty(tutoringPosts: List<TutoringPost>, tutoringSessions: List<TutoringSession> = emptyList()) {
        try {
            val postsSnapshot = postsCollection.limit(1).get().await()
            if (postsSnapshot.isEmpty) {
                Log.d(TAG, "Seeding database with ${tutoringPosts.size} posts")
                tutoringPosts.forEach { createTutoringPost(it) }
            }

            val sessionsSnapshot = sessionsCollection.limit(1).get().await()
            if (sessionsSnapshot.isEmpty && tutoringSessions.isNotEmpty()) {
                Log.d(TAG, "Seeding database with ${tutoringSessions.size} sessions")
                tutoringSessions.forEach { createTutoringSession(it) }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during seeding operation", e)
        }
    }

    /**
     * Deletes all entities from a given collection.
     */
    suspend fun deleteAll(collection: CollectionReference) {
        collection
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = firestore.batch()

                for (doc in snapshot.documents) {
                    batch.delete(doc.reference)
                }
                batch.commit()
            }
            .await()
    }


    private fun <T> getEntitiesFlow(
        collection: CollectionReference,
        query: Query.() -> Query = { this },
        mapper: (Map<String, Any?>) -> T?,
    ): Flow<List<T>> = callbackFlow {
        val subscription = collection
            .query()
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    Log.e("TutoringService", "Error listening to ${collection.path}", exception)
                    close(exception)
                    return@addSnapshotListener
                }

                val entities = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { data ->
                        val mutableData = data.toMutableMap()
                        mutableData["id"] = doc.id
                        mapper(mutableData)
                    }
                } ?: emptyList()

                trySend(entities)
            }

        awaitClose { subscription.remove() }
    }

    private suspend fun createEntity(
        entityJson: Map<String, Any?>,
        collection: CollectionReference,
    ): String {
        return try {
            val json = entityJson.toMutableMap()
            json.remove("id")
            val docRef = collection.add(json).await()
            docRef.id
        } catch (e: Exception) {
            Log.e(TAG, "Error creating ${collection.path}", e)
            throw e
        }
    }

    private suspend fun updateEntity(
        updatedJson: Map<String, Any?>,
        collection: CollectionReference
    ) {
        try {
            val json = updatedJson.toMutableMap()
            val id = json.remove("id") as? String
            if (id.isNullOrBlank()) {
                throw IllegalArgumentException("ID is missing or empty for ${collection.path} update")
            }
            collection.document(id).set(json).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating the ${collection.path} with entity - ${updatedJson["id"]}", e)
            throw e
        }
    }
}
