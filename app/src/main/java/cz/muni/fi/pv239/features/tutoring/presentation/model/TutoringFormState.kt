package cz.muni.fi.pv239.features.tutoring.presentation.model

import com.google.firebase.Timestamp
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPost
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

data class TutoringFormState(
    val type: TutoringPostType,
    val course: String = "",
    val description: String = "",
    val price: Float = 15f,
    val place: String = "",
    val isOnline: Boolean = false,
    val dateMillis: Long? = null,
    val timeFrom: Pair<Int, Int>? = null,
    val timeTo: Pair<Int, Int>? = null
) {
    companion object {
        fun toPost(
            id: String,
            authorId: String,
            authorName: String,
            authorEmail: String?,
            formState: TutoringFormState
        ): TutoringPost = TutoringPost(
            id = id,
            authorId = authorId,
            authorName = authorName,
            authorEmail = authorEmail,
            type = formState.type,
            timeFrom = createTimestamp(formState.dateMillis, formState.timeFrom),
            timeTo = createTimestamp(formState.dateMillis, formState.timeTo),
            place = if (formState.isOnline) "Online" else formState.place,
            isOnline = formState.isOnline,
            price = formState.price,
            description = formState.description,
            course = formState.course
        )
    }
}

private fun createTimestamp(millis: Long?, time: Pair<Int, Int>?): Timestamp? {
    if (millis == null || time == null) return null
    val localDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    val zdt = LocalDateTime.of(localDate.year, localDate.month, localDate.dayOfMonth, time.first, time.second)
        .atZone(java.time.ZoneId.systemDefault())
    return Timestamp(zdt.toInstant().epochSecond, zdt.toInstant().nano)
}
