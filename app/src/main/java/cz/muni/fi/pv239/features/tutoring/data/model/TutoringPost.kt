package cz.muni.fi.pv239.features.tutoring.data.model

import com.google.firebase.Timestamp
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringFormState
import cz.muni.fi.pv239.features.tutoring.presentation.model.TutoringPostUiModel
import java.time.ZoneOffset

data class TutoringPost(
    val id: String = "",
    val authorId: String,
    val authorName: String = "",
    val authorEmail: String? = null,
    val type: TutoringPostType,
    val timeFrom: Timestamp?,
    val timeTo: Timestamp?,
    val place: String,
    val isOnline: Boolean,
    val price: Float,
    val description: String,
    val course: String,
    var status: TutoringStatus = TutoringStatus.AVAILABLE
) {
    companion object {

        fun fromJson(json: Map<String, Any?>): TutoringPost {
            val typeStr = (json["type"] ?: json["role"]) as? String
            val type = try {
                if (typeStr != null) TutoringPostType.valueOf(typeStr) else TutoringPostType.OFFER
            } catch (e: Exception) {
                when (typeStr) {
                    "TUTOR" -> TutoringPostType.OFFER
                    "STUDENT" -> TutoringPostType.REQUEST
                    else -> TutoringPostType.OFFER
                }
            }

            return TutoringPost(
                id = json["id"] as? String ?: "",
                authorId = json["authorId"] as? String ?: "",
                authorName = json["authorName"] as? String ?: "",
                authorEmail = json["authorEmail"] as? String,
                type = type,
                timeFrom = json["timeFrom"] as? Timestamp,
                timeTo = json["timeTo"] as? Timestamp,
                place = json["place"] as? String ?: "",
                isOnline = json["isOnline"] as? Boolean ?: false,
                price = (json["price"] as? Number)?.toFloat() ?: 0f,
                description = json["description"] as? String ?: "",
                course = json["course"] as? String ?: "",
                status = TutoringStatus.valueOf(json["status"] as? String ?: TutoringStatus.AVAILABLE.name)
            )
        }

        fun toJson(post: TutoringPost): Map<String, Any?> = mapOf(
            "id" to post.id,
            "authorId" to post.authorId,
            "authorName" to post.authorName,
            "authorEmail" to post.authorEmail,
            "type" to post.type.name,
            "timeFrom" to post.timeFrom,
            "timeTo" to post.timeTo,
            "place" to post.place,
            "isOnline" to post.isOnline,
            "price" to post.price,
            "description" to post.description,
            "course" to post.course,
            "status" to post.status.name
        )

        fun toFormState(post: TutoringPostUiModel): TutoringFormState = TutoringFormState(
            type = post.type,
            course = post.course,
            description = post.description,
            price = post.price,
            place = post.place,
            isOnline = post.isOnline,
            dateMillis = post.date
                ?.atStartOfDay(ZoneOffset.UTC)
                ?.toInstant()
                ?.toEpochMilli(),
            timeFrom = post.timeFrom?.let { it.hour to it.minute },
            timeTo = post.timeTo?.let { it.hour to it.minute }
        )
    }
}
