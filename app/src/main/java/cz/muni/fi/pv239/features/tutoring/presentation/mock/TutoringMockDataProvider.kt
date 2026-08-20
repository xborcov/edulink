package cz.muni.fi.pv239.features.tutoring.presentation.mock

import com.google.firebase.Timestamp
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPost
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringSession
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringStatus
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneOffset

object TutoringMockDataProvider {

    fun getTutoringOffers(): List<TutoringPost> = listOf(
        TutoringPost(
            id = "1",
            authorId = "author1",
            authorName = "Jana M.",
            authorEmail = "jana.m@example.com",
            course = "Matematika",
            price = 15.0f,
            description = "Špecializujem sa na matematickú analýzu a lineárnu algebru. 3 roky skúseností s doučovaním.",
            timeFrom = createTimestamp(10, 15, 0),
            timeTo = createTimestamp(10, 18, 0),
            place = "Online",
            type = TutoringPostType.OFFER,
            isOnline = true
        ),
        TutoringPost(
            id = "2",
            authorId = "author2",
            authorName = "Peter K.",
            authorEmail = "peter.k@example.com",
            course = "Programovanie",
            price = 18.0f,
            description = "Ponúkam doučovanie z jazykov Java, Kotlin a Python. Pomôžem so zadaniami aj prípravou na skúšky.",
            timeFrom = createTimestamp(21, 8, 0),
            timeTo = createTimestamp(21, 9, 0),
            place = "Prešov / Online",
            type = TutoringPostType.OFFER,
            isOnline = true
        ),
        TutoringPost(
            id = "3",
            authorId = "author3",
            authorName = "Marek S.",
            authorEmail = "marek.s@example.com",
            course = "Fyzika",
            price = 12.0f,
            description = "Doučujem stredoškolskú a vysokoškolskú fyziku. Jasne a zrozumiteľne vysvetlím problematické témy.",
            timeFrom = createTimestamp(22, 17, 0),
            timeTo = createTimestamp(22, 19, 0),
            place = "Bratislava",
            type = TutoringPostType.OFFER,
            isOnline = false
        ),
        TutoringPost(
            id = "4",
            authorId = "author4",
            authorName = "Lucia B.",
            authorEmail = "lucia.b@example.com",
            course = "Angličtina",
            price = 20.0f,
            description = "Konverzácie v angličtine s certifikovanou lektorkou. Zameranie na business English a prípravu na pohovory.",
            timeFrom = createTimestamp(32, 15, 30),
            timeTo = createTimestamp(32, 16, 30),
            place = "Online",
            type = TutoringPostType.OFFER,
            isOnline = true
        ),
        TutoringPost(
            id = "5",
            authorId = "author5",
            authorName = "Andrej H.",
            authorEmail = "andrej.h@example.com",
            course = "Ekonómia",
            price = 14.0f,
            description = "Pomoc s mikroekonómiou a makroekonómiou. Príprava na štátnice and zápočty.",
            timeFrom = createTimestamp(57, 15, 0),
            timeTo = createTimestamp(57, 17, 0),
            place = "Košice",
            type = TutoringPostType.OFFER,
            isOnline = false
        ),
        TutoringPost(
            id = "6",
            authorId = "author6",
            authorName = "Simona V.",
            authorEmail = "simona.v@example.com",
            course = "Chémia",
            price = 16.0f,
            description = "Organická a anorganická chémia pre študentov VŠ aj SŠ. Laboratórne výpočty a protokoly.",
            timeFrom = createTimestamp(6, 15, 15),
            timeTo = createTimestamp(6, 17, 17),
            place = "Online",
            isOnline = true,
            type = TutoringPostType.OFFER
        )
    )

    fun getTutoringRequests(): List<TutoringPost> = listOf(
        TutoringPost(
            id = "r1",
            authorId = "author7",
            authorName = "Tomáš D.",
            authorEmail = "tomas.d@example.com",
            course = "Štatistika",
            timeFrom = createTimestamp(5, 15, 0),
            timeTo = createTimestamp(5, 17, 0),
            place = "Žilina",
            price = 10.0f,
            description = "Preferujem online.",
            type = TutoringPostType.REQUEST,
            isOnline = false
        ),
        TutoringPost(
            id = "r2",
            authorId = "author8",
            authorName = "Zuzana R.",
            authorEmail = "zuzana.r@example.com",
            course = "Právo",
            timeFrom = createTimestamp(7, 15, 0),
            timeTo = createTimestamp(7, 17, 0),
            place = "Trnava",
            description = "",
            price = 20.0f,
            type = TutoringPostType.REQUEST,
            isOnline = false
        ),
        TutoringPost(
            id = "r3",
            authorId = "author9",
            authorName = "Michal K.",
            authorEmail = "michal.k@example.com",
            course = "Databázy",
            timeFrom = createTimestamp(7, 15, 0),
            timeTo = createTimestamp(7, 17, 0),
            place = "Online",
            description = "Potrebujem pomoc s projektom.",
            price = 15.0f,
            type = TutoringPostType.REQUEST,
            isOnline = true
        )
    )

    private fun createTimestamp(days: Long, hour: Int, minute: Int): Timestamp {
        val odt = OffsetDateTime.of(
            LocalDate.now().plusDays(days),
            LocalTime.of(hour, minute),
            ZoneOffset.UTC
        )
        return Timestamp(odt.toInstant().epochSecond, odt.toInstant().nano)
    }
}
