package cz.muni.fi.pv239.features.materials.presentation.mock

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.Download
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialStatUiModel
import cz.muni.fi.pv239.features.materials.presentation.model.MaterialPreviewUiModel
import cz.muni.fi.pv239.features.materials.presentation.model.StudyMaterialUiModel
import cz.muni.fi.pv239.ui.theme.Blue500
import cz.muni.fi.pv239.ui.theme.Green500
import cz.muni.fi.pv239.ui.theme.Purple500

object MaterialsMockDataProvider {

    private val materialPreviews = listOf(
        MaterialPreviewUiModel(
            id = "matematicka-analyza",
            title = "Matematická analýza - Poznámky k skúške",
            category = "Matematika",
            description = "Kompletné poznámky z prednášok vrátane riešených príkladov.",
            course = "MA101 Matematická analýza",
            fileName = "matematicka-analyza-poznamky.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 3 dňami",
            uploaderId = "",
            uploaderName = "Zuzana Kováčová",
            uploaderFaculty = "Prírodovedecká fakulta"
        ),
        MaterialPreviewUiModel(
            id = "java-vzorove-zadania",
            title = "Java - Vzorové zadania a riešenia",
            category = "Programovanie",
            description = "Zbierka vzorových zadaní z objektovo orientovaného programovania.",
            course = "PV239 Mobilné aplikácie",
            fileName = "java-vzorove-zadania.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 1 týždňom",
            uploaderId = "",
            uploaderName = "Martin Šimek",
            uploaderFaculty = "Fakulta informatiky"
        ),
        MaterialPreviewUiModel(
            id = "fyzika-mechanika",
            title = "Fyzika 1 - Mechanika",
            category = "Fyzika",
            description = "Ručne písané poznámky z mechaniky vrátane odvodení vzorcov.",
            course = "FY101 Fyzika 1",
            fileName = "fyzika-mechanika-scan.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 5 dňami",
            uploaderId = "",
            uploaderName = "Tomáš Urban",
            uploaderFaculty = "Prírodovedecká fakulta"
        ),
        MaterialPreviewUiModel(
            id = "mikroekonomia-skuska",
            title = "Mikroekonómia - Príprava na skúšku",
            category = "Ekonómia",
            description = "Prehľad tém a riešené úlohy z mikroekonómie.",
            course = "EC202 Mikroekonómia",
            fileName = "mikroekonomia-priprava.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 2 týždňami",
            uploaderId = "",
            uploaderName = "Lucia Marešová",
            uploaderFaculty = "Ekonomicko-správna fakulta"
        ),
        MaterialPreviewUiModel(
            id = "organicka-chemia",
            title = "Organická chémia - Reakcie a mechanizmy",
            category = "Chémia",
            description = "Detailný prehľad organických reakcií a ich mechanizmov.",
            course = "CH305 Organická chémia",
            fileName = "organicka-chemia-mechanizmy.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované pred 4 dňami",
            uploaderId = "",
            uploaderName = "Veronika Krištofová",
            uploaderFaculty = "Prírodovedecká fakulta"
        ),
        MaterialPreviewUiModel(
            id = "databazy-sql-cheatsheet",
            title = "Databázové systémy - SQL cheat sheet",
            category = "Programovanie",
            description = "Prehľadný sprievodca SQL príkazmi a syntaxou.",
            course = "PB138 Databázové systémy",
            fileName = "sql-cheatsheet.pdf",
            fileFormat = "PDF",
            updatedAt = "Aktualizované včera",
            uploaderId = "",
            uploaderName = "Filip Hronec",
            uploaderFaculty = "Fakulta informatiky"
        )
    )

    fun getMaterialStats(): List<MaterialStatUiModel> = listOf(
        MaterialStatUiModel(
            value = "3.8k",
            label = "PDF",
            icon = Icons.Outlined.Description,
            iconTint = Blue500
        ),
        MaterialStatUiModel(
            value = "1.4k",
            label = "Foto",
            icon = Icons.Outlined.Image,
            iconTint = Purple500
        ),
        MaterialStatUiModel(
            value = "45k",
            label = "Stiahnutí",
            icon = Icons.Rounded.Download,
            iconTint = Green500
        )
    )

    fun getStudyMaterials(): List<StudyMaterialUiModel> = materialPreviews.map { material ->
        StudyMaterialUiModel(
            id = material.id,
            title = material.title,
            category = material.category,
            description = material.description,
            course = material.course,
            fileFormat = material.fileFormat,
            updatedAt = material.updatedAt
        )
    }

    fun getMaterialCategories(): List<String> =
        materialPreviews
            .map(MaterialPreviewUiModel::category)
            .distinct()

    fun getMaterialPreview(materialId: String): MaterialPreviewUiModel? =
        materialPreviews.firstOrNull { it.id == materialId }
}
