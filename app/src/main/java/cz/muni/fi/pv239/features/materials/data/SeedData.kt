package cz.muni.fi.pv239.features.materials.data

import cz.muni.fi.pv239.features.materials.data.model.Material

internal object SeedData {
    val MATERIALS: List<Material> = listOf(
        Material(
            title = "Matematická analýza - Poznámky k skúške",
            course = "MA101 Matematická analýza",
            category = "Matematika",
            description = "Kompletné poznámky z prednášok vrátane riešených príkladov.",
            fileName = "matematicka-analyza-poznamky.pdf",
            fileFormat = "PDF",
            uploaderId = "",
            uploaderName = "Zuzana Kováčová",
            uploaderFaculty = "Prírodovedecká fakulta",
            createdAt = baseTime - DAY * 3,
        ),
        Material(
            title = "Java - Vzorové zadania a riešenia",
            course = "PV239 Mobilné aplikácie",
            category = "Programovanie",
            description = "Zbierka vzorových zadaní z objektovo orientovaného programovania.",
            fileName = "java-vzorove-zadania.pdf",
            fileFormat = "PDF",
            uploaderId = "",
            uploaderName = "Martin Šimek",
            uploaderFaculty = "Fakulta informatiky",
            createdAt = baseTime - DAY * 7,
        ),
        Material(
            title = "Fyzika 1 - Mechanika",
            course = "FY101 Fyzika 1",
            category = "Fyzika",
            description = "Ručne písané poznámky z mechaniky vrátane odvodení vzorcov.",
            fileName = "fyzika-mechanika-scan.pdf",
            fileFormat = "PDF",
            uploaderId = "",
            uploaderName = "Tomáš Urban",
            uploaderFaculty = "Prírodovedecká fakulta",
            createdAt = baseTime - DAY * 5,
        ),
        Material(
            title = "Mikroekonómia - Príprava na skúšku",
            course = "EC202 Mikroekonómia",
            category = "Ekonómia",
            description = "Prehľad tém a riešené úlohy z mikroekonómie.",
            fileName = "mikroekonomia-priprava.pdf",
            fileFormat = "PDF",
            uploaderId = "",
            uploaderName = "Lucia Marešová",
            uploaderFaculty = "Ekonomicko-správna fakulta",
            createdAt = baseTime - DAY * 14,
        ),
        Material(
            title = "Organická chémia - Reakcie a mechanizmy",
            course = "CH305 Organická chémia",
            category = "Chémia",
            description = "Detailný prehľad organických reakcií a ich mechanizmov.",
            fileName = "organicka-chemia-mechanizmy.pdf",
            fileFormat = "PDF",
            uploaderId = "",
            uploaderName = "Veronika Krištofová",
            uploaderFaculty = "Prírodovedecká fakulta",
            createdAt = baseTime - DAY * 4,
        ),
        Material(
            title = "Databázové systémy - SQL cheat sheet",
            course = "PB138 Databázové systémy",
            category = "Programovanie",
            description = "Prehľadný sprievodca SQL príkazmi a syntaxou.",
            fileName = "sql-cheatsheet.pdf",
            fileFormat = "PDF",
            uploaderId = "",
            uploaderName = "Filip Hronec",
            uploaderFaculty = "Fakulta informatiky",
            createdAt = baseTime - DAY,
        ),
    )
}

private const val DAY = 24L * 60L * 60L * 1000L
private val baseTime: Long get() = System.currentTimeMillis()
