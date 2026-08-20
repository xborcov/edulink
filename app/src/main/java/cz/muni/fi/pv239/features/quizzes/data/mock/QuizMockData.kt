package cz.muni.fi.pv239.features.quizzes.data.mock

import cz.muni.fi.pv239.features.quizzes.data.model.Question
import cz.muni.fi.pv239.features.quizzes.data.model.Quiz
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.features.quizzes.data.model.QuizDifficulty
import cz.muni.fi.pv239.features.quizzes.data.model.QuizHistory

object QuizMockData {

    val categories = listOf(
        QuizCategory(id = "cat_math", name = "Matematika"),
        QuizCategory(id = "cat_it", name = "Informatika"),
        QuizCategory(id = "cat_art", name = "Umenie"),
        QuizCategory(id = "cat_chem", name = "Chémia"),
        QuizCategory(id = "cat_phys", name = "Fyzika")
    )

    val mathQuestions = listOf(
        Question(
            id = "m1",
            text = "Aká je derivácia funkcie f(x) = sin(x)?",
            options = listOf("cos(x)", "-cos(x)", "sin(x)", "-sin(x)"),
            correctAnswerIndex = 0
        ), Question(
            id = "m2",
            text = "Vypočítajte limitu lim(x->0) sin(x)/x.",
            options = listOf("0", "1", "nekonečno", "neexistuje"),
            correctAnswerIndex = 1
        ), Question(
            id = "m3",
            text = "Čomu sa rovná integrál z 1/x dx?",
            options = listOf("x", "ln|x| + C", "e^x", "1"),
            correctAnswerIndex = 1
        ), Question(
            id = "m4",
            text = "Ktorá z uvedených je Eulerova identita?",
            options = listOf("e^(iπ) + 1 = 0", "a² + b² = c²", "F = ma", "E = mc²"),
            correctAnswerIndex = 0
        ), Question(
            id = "m5",
            text = "Ako sa nazýva bod, v ktorom sa druhá derivácia rovná nule a mení znamienko?",
            options = listOf("Extrém", "Lokálne maximum", "Inflexný bod", "Asymptota"),
            correctAnswerIndex = 2
        )
    )

    val artQuestions = listOf(
        Question(
            id = "a1",
            text = "V ktorom meste sa nachádza galéria Uffizi?",
            options = listOf("Rím", "Paríž", "Florencia", "Madrid"),
            correctAnswerIndex = 2
        ), Question(
            id = "a2", text = "Kto namaľoval strop Sixtínskej kaplnky?", options = listOf(
                "Sandro Botticelli", "Michelangelo Buonarroti", "Raffael", "Caravaggio"
            ), correctAnswerIndex = 1
        ), Question(
            id = "a3",
            text = "Ktoré umelecké obdobie predchádzalo Renesancii?",
            options = listOf("Baroko", "Gotika", "Klasicizmus", "Rokoko"),
            correctAnswerIndex = 1
        ), Question(
            id = "a4",
            text = "Ktorý z týchto umelcov je predstaviteľom vrcholnej renesancie?",
            options = listOf(
                "Leonardo da Vinci", "Salvador Dalí", "Claude Monet", "Vincent van Gogh"
            ),
            correctAnswerIndex = 0
        ), Question(
            id = "a5", text = "Aké je hlavné dielo Sandra Botticelliho?", options = listOf(
                "Zrodenie Venuše", "Posledná večera", "Stvorenie Adama", "Nočná hliadka"
            ), correctAnswerIndex = 0
        )
    )

    val kotlinQuestions = listOf(
        Question(
            id = "k1",
            text = "Akým kľúčovým slovom deklarujeme nemennú premennú v Kotline?",
            options = listOf("var", "const", "val", "let"),
            correctAnswerIndex = 2
        ), Question(
            id = "k2",
            text = "Čo v Kotline znamená skratka 'Elvis operator'?",
            options = listOf("!!", "?:", "?.", "->"),
            correctAnswerIndex = 1
        ), Question(
            id = "k3",
            text = "Ktorá trieda je v Kotline predvolene finálna (final)?",
            options = listOf("Všetky triedy", "Len abstract triedy", "Len open triedy", "Žiadna"),
            correctAnswerIndex = 0
        ), Question(
            id = "k4", text = "Ako vytvoríme 'data class' v Kotline?", options = listOf(
                "class MyData",
                "data class MyData(val x: Int)",
                "pojo class MyData",
                "record MyData"
            ), correctAnswerIndex = 1
        ), Question(
            id = "k5", text = "Čo robí funkcia 'let' v Kotline?", options = listOf(
                "Cyklicky prechádza pole",
                "Umožňuje vykonanie bloku kódu nad objektom",
                "Vytvára novú inštanciu",
                "Ukončí program"
            ), correctAnswerIndex = 1
        )
    )

    val chemistryQuestions = listOf(
        Question(
            id = "c1",
            text = "Aký je všeobecný vzorec alkánov?",
            options = listOf("CnH2n", "CnH2n+2", "CnH2n-2", "CnHn"),
            correctAnswerIndex = 1
        ), Question(
            id = "c2",
            text = "Ktorý plyn je hlavnou zložkou zemného plynu?",
            options = listOf("Metán", "Etán", "Propán", "Bután"),
            correctAnswerIndex = 0
        ), Question(
            id = "c3",
            text = "Ako sa nazýva väzba medzi uhlíkmi v alkánoch?",
            options = listOf("Dvojitá", "Trojitá", "Jednoduchá", "Vodíková"),
            correctAnswerIndex = 2
        ), Question(
            id = "c4",
            text = "Ktorý z týchto alkánov je za izbovej teploty plyn?",
            options = listOf("Pentán", "Hexán", "Propán", "Oktán"),
            correctAnswerIndex = 2
        )
    )

    val availableQuizzes = listOf(
        Quiz(
            id = "1",
            title = "Matematická analýza - Derivácie",
            description = "Test na precvičenie výpočtu derivácií funkcií.",
            category = categories[0].id, // Matematika
            difficulty = QuizDifficulty.MEDIUM.name,
            questionCount = mathQuestions.size,
            durationMinutes = 30,
            attemptCount = 145,
            averageScore = 78,
            creatorName = "Mária N.",
            questions = mathQuestions
        ), Quiz(
            id = "2",
            title = "Základy programovania v Kotline",
            description = "Overte si svoje znalosti syntaxe a základných konceptov jazyka Kotlin.",
            category = categories[1].id, // Informatika
            difficulty = QuizDifficulty.EASY.name,
            questionCount = kotlinQuestions.size,
            durationMinutes = 20,
            attemptCount = 89,
            averageScore = 82,
            creatorName = "Peter S.",
            questions = kotlinQuestions
        ), Quiz(
            id = "3",
            title = "Dejiny umenia - Renesancia",
            description = "Spoznajte najvýznamnejších umelcov a diela obdobia renesancie.",
            category = categories[2].id, // Umenie
            difficulty = QuizDifficulty.EASY.name,
            questionCount = artQuestions.size,
            durationMinutes = 15,
            attemptCount = 56,
            averageScore = 91,
            creatorName = "Lucia K.",
            questions = artQuestions
        ), Quiz(
            id = "4",
            title = "Organická chémia - Alkány",
            description = "Názvoslovie a reakcie alkánov pre pokročilých.",
            category = categories[3].id, // Chémia
            difficulty = QuizDifficulty.HARD.name,
            questionCount = chemistryQuestions.size,
            durationMinutes = 45,
            attemptCount = 34,
            averageScore = 65,
            creatorName = "Ján T.",
            questions = chemistryQuestions
        )
    )

    val historyQuizzes = listOf(
        Quiz(
            id = "1",
            title = "Matematická analýza - Derivácie",
            description = "",
            category = categories[0].id, // Matematika
            difficulty = QuizDifficulty.MEDIUM.name,
            questionCount = 20,
            durationMinutes = 30,
            attemptCount = 1,
            averageScore = 85,
            creatorName = "Mária N.",
            history = QuizHistory(
                score = 85,
                maxScore = 100,
                timeAgo = "Dnes",
                durationSpentMinutes = 28,
                scorePercentage = 85
            )
        ), Quiz(
            id = "2",
            title = "Java - Objektovo orientované programovanie",
            description = "",
            category = categories[1].id, // Informatika
            difficulty = QuizDifficulty.MEDIUM.name,
            questionCount = 15,
            durationMinutes = 25,
            attemptCount = 1,
            averageScore = 62,
            creatorName = "Peter S.",
            history = QuizHistory(
                score = 62,
                maxScore = 100,
                timeAgo = "Včera",
                durationSpentMinutes = 23,
                scorePercentage = 62
            )
        ), Quiz(
            id = "7",
            title = "Fyzika - Mechanika",
            description = "",
            category = categories[4].id, // Fyzika
            difficulty = QuizDifficulty.HARD.name,
            questionCount = 10,
            durationMinutes = 20,
            attemptCount = 1,
            averageScore = 90,
            creatorName = "Ján T.",
            history = QuizHistory(
                score = 9,
                maxScore = 10,
                timeAgo = "Pred 3 dňami",
                durationSpentMinutes = 18,
                scorePercentage = 90
            )
        )
    )
}
