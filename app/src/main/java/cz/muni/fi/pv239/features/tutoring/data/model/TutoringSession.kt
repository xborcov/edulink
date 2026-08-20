package cz.muni.fi.pv239.features.tutoring.data.model

import com.google.firebase.Timestamp

data class TutoringSession(
    val id: String,
    val postId: String? = null,
    val course: String,

    val tutorId: String,
    val studentId: String,
    val tutorName: String,
    val studentName: String,
    val tutorEmail: String? = null,
    val studentEmail: String? = null,

    val price: Float,

    val place: String,
    val isOnline: Boolean,

    val timeFrom: Timestamp?,
    val timeTo: Timestamp?,

    val note: String,

    var status: TutoringStatus = TutoringStatus.SCHEDULED
) {
    companion object {

        fun fromJson(json: Map<String, Any?>): TutoringSession = TutoringSession(
            id = json["id"] as? String ?: "",
            postId = json["postId"] as? String,
            course = json["course"] as? String ?: "",
            tutorId = json["tutorId"] as? String ?: "",
            studentId = json["studentId"] as? String ?: "",
            tutorName = json["tutorName"] as? String ?: "",
            studentName = json["studentName"] as? String ?: "",
            tutorEmail = json["tutorEmail"] as? String,
            studentEmail = json["studentEmail"] as? String,
            price = (json["price"] as? Number)?.toFloat() ?: 0f,
            place = json["place"] as? String ?: "",
            isOnline = json["isOnline"] as? Boolean ?: false,
            timeFrom = json["timeFrom"] as? Timestamp,
            timeTo = json["timeTo"] as? Timestamp,
            note = json["note"] as? String ?: "",
            status = TutoringStatus.valueOf(json["status"] as? String ?: TutoringStatus.SCHEDULED.name)
        )

        fun toJson(session: TutoringSession): Map<String, Any?> = mapOf(
            "id" to session.id,
            "postId" to session.postId,
            "course" to session.course,
            "tutorId" to session.tutorId,
            "studentId" to session.studentId,
            "tutorName" to session.tutorName,
            "studentName" to session.studentName,
            "tutorEmail" to session.tutorEmail,
            "studentEmail" to session.studentEmail,
            "price" to session.price,
            "place" to session.place,
            "isOnline" to session.isOnline,
            "timeFrom" to session.timeFrom,
            "timeTo" to session.timeTo,
            "note" to session.note,
            "status" to session.status.name
        )
    }
}
