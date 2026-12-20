package com.example.domain.quiz

import com.example.model.GradeBand
import com.example.model.LearningLevel
import com.example.model.LearningRecord
import kotlin.random.Random

data class QuizQuestion(
    val id: String,
    val subject: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val difficulty: LearningLevel
)

data class FillBlankItem(
    val id: String,
    val sentenceWithBlank: String,
    val answer: String,
    val hint: String
)

data class FlashcardItem(
    val id: String,
    val front: String,
    val back: String,
    val subject: String
)

data class ScienceExperimentItem(
    val id: String,
    val title: String,
    val materials: List<String>,
    val steps: List<String>,
    val safetyNote: String,
    val scientificPrinciple: String
)

data class EducationalStoryItem(
    val id: String,
    val title: String,
    val languageBadge: String,
    val paragraphs: List<String>,
    val takeaway: String
)

data class MemoryCardPair(
    val pairId: Int,
    val labelA: String,
    val labelB: String
)

object QuizAndChallengeEngine {

    fun adaptDifficulty(recentRecords: List<LearningRecord>, defaultLevel: LearningLevel): LearningLevel {
        if (recentRecords.isEmpty()) return defaultLevel
        val avg = recentRecords.take(5).map { it.score.toDouble() }.average()
        return when {
            avg >= 85.0 -> LearningLevel.ADVANCED
            avg >= 60.0 -> LearningLevel.INTERMEDIATE
            else -> LearningLevel.FOUNDATIONAL
        }
    }

    fun getQuizQuestions(gradeBand: GradeBand, level: LearningLevel, isMockExam: Boolean = false): List<QuizQuestion> {
        val basePool = when (gradeBand) {
            GradeBand.LKG_UKG, GradeBand.GRADE_1_2 -> listOf(
                QuizQuestion("q1", "Phonics", "Which letter makes the /s/ sound at the start of 'Sun'?", listOf("S", "M", "B", "T"), 0, "'S' makes the /s/ sound as in Sun.", LearningLevel.FOUNDATIONAL),
                QuizQuestion("q2", "Math", "What is 7 + 5?", listOf("11", "12", "13", "14"), 1, "Count 5 steps up from 7: 8, 9, 10, 11, 12!", LearningLevel.FOUNDATIONAL),
                QuizQuestion("q3", "EVS", "Which shape has 3 straight sides like a samosa?", listOf("Circle", "Square", "Triangle", "Oval"), 2, "A triangle always has 3 sides and 3 corners.", LearningLevel.FOUNDATIONAL),
                QuizQuestion("q4", "English", "Pick the rhyming word for 'CAT':", listOf("Dog", "Bat", "Sun", "Pen"), 1, "'Cat' and 'Bat' share the '-at' ending sound.", LearningLevel.INTERMEDIATE),
                QuizQuestion("q5", "Math", "How many Tens are in 36?", listOf("6", "3", "9", "30"), 1, "36 = 3 Tens + 6 Ones.", LearningLevel.INTERMEDIATE)
            )
            GradeBand.GRADE_3_5, GradeBand.GRADE_6_8 -> listOf(
                QuizQuestion("q6", "Science", "Which green pigment helps leaves capture sunlight?", listOf("Hemoglobin", "Chlorophyll", "Nitrogen", "Starch"), 1, "Chlorophyll absorbs sunlight for photosynthesis.", LearningLevel.FOUNDATIONAL),
                QuizQuestion("q7", "Math", "What is 1/2 + 1/4?", listOf("2/6", "3/4", "1/6", "2/4"), 1, "1/2 = 2/4, so 2/4 + 1/4 = 3/4.", LearningLevel.INTERMEDIATE),
                QuizQuestion("q8", "Tamil", "திருக்குறள் எழுதியவர் யார்?", listOf("பாரதியார்", "திருவள்ளுவர்", "கம்பர்", "ஔவையார்"), 1, "1330 குறட்பாக்களை இயற்றியவர் திருவள்ளுவர்.", LearningLevel.FOUNDATIONAL),
                QuizQuestion("q9", "Coding", "Which structure repeats an instruction in a program?", listOf("Loop", "Font", "Margin", "Comment"), 0, "Loops repeat instructions cleanly until a condition stops them.", LearningLevel.INTERMEDIATE),
                QuizQuestion("q10", "Science", "Which material is a good conductor of electricity?", listOf("Rubber", "Wood", "Copper", "Plastic"), 2, "Metals like copper allow electric current to flow easily.", LearningLevel.ADVANCED),
                QuizQuestion("q11", "Math", "What is 25% of 200?", listOf("25", "40", "50", "75"), 2, "25% = 1/4, and 200 ÷ 4 = 50.", LearningLevel.ADVANCED)
            )
            GradeBand.GRADE_9_10, GradeBand.GRADE_11_12 -> listOf(
                QuizQuestion("q12", "Physics", "What is the SI unit of Force?", listOf("Joule", "Newton", "Watt", "Pascal"), 1, "1 Newton = 1 kg·m/s² from F = ma.", LearningLevel.FOUNDATIONAL),
                QuizQuestion("q13", "Math", "If ax² + bx + c = 0 has equal real roots, what is b² - 4ac?", listOf("> 0", "< 0", "0", "1"), 2, "Equal real roots occur when discriminant D = 0.", LearningLevel.INTERMEDIATE),
                QuizQuestion("q14", "Biology", "In photosynthesis, oxygen gas comes from splitting:", listOf("CO₂", "Water (H₂O)", "Glucose", "ATP"), 1, "Photolysis of H₂O in thylakoids releases O₂.", LearningLevel.ADVANCED),
                QuizQuestion("q15", "Computer Science", "What is the time complexity of Binary Search on a sorted array?", listOf("O(n)", "O(n²)", "O(log n)", "O(1)"), 2, "Halving the search space each step takes O(log₂ n) steps.", LearningLevel.INTERMEDIATE),
                QuizQuestion("q16", "Chemistry", "What is the pH of pure neutral water at 25°C?", listOf("0", "5", "7", "14"), 2, "Pure neutral water has pH = 7.", LearningLevel.FOUNDATIONAL),
                QuizQuestion("q17", "Math", "Solve: 3x - 9 = 15", listOf("2", "6", "8", "24"), 2, "3x = 24, so x = 8.", LearningLevel.INTERMEDIATE)
            )
        }
        return if (isMockExam) basePool else basePool.take(4)
    }

    val fillBlanks: List<FillBlankItem> = listOf(
        FillBlankItem("fb1", "Green plants release ____ during photosynthesis.", "oxygen", "Humans breathe this gas!"),
        FillBlankItem("fb2", "In the fraction 3/5, the number 5 is the ____.", "denominator", "Starts with 'd' — bottom number."),
        FillBlankItem("fb3", "Water vapor cooling into clouds is called ____.", "condensation", "Opposite of evaporation."),
        FillBlankItem("fb4", "Force = Mass × ____.", "acceleration", "Newton's second law: F = m × a.")
    )

    val flashcards: List<FlashcardItem> = listOf(
        FlashcardItem("fc1", "Photosynthesis Equation", "6CO₂ + 6H₂O + Light → C₆H₁₂O₆ + 6O₂", "Science"),
        FlashcardItem("fc2", "Quadratic Formula", "x = (-b ± √(b² - 4ac)) / 2a", "Mathematics"),
        FlashcardItem("fc3", "திருக்குறள் (Kural 391)", "கற்க கசடறக் கற்பவை கற்றபின் நிற்க அதற்குத் தக.", "Tamil"),
        FlashcardItem("fc4", "Accounting Equation", "Assets = Liabilities + Owner's Equity", "Commerce"),
        FlashcardItem("fc5", "Binary Search Rule", "Requires a sorted array; halves search interval each step → O(log n).", "Computer Science")
    )

    fun generateMathChallenge(level: LearningLevel, seed: Int = Random.nextInt(1000)): Pair<String, Int> {
        val rng = Random(seed)
        return when (level) {
            LearningLevel.FOUNDATIONAL -> {
                val a = rng.nextInt(4, 20)
                val b = rng.nextInt(3, 15)
                "$a + $b = ?" to (a + b)
            }
            LearningLevel.INTERMEDIATE -> {
                val a = rng.nextInt(6, 16)
                val b = rng.nextInt(3, 12)
                "$a × $b = ?" to (a * b)
            }
            LearningLevel.ADVANCED -> {
                val x = rng.nextInt(2, 12)
                val a = rng.nextInt(2, 6)
                val b = rng.nextInt(1, 10)
                val c = a * x + b
                "Solve for x: ${a}x + $b = $c" to x
            }
        }
    }

    val scienceExperiments: List<ScienceExperimentItem> = listOf(
        ScienceExperimentItem(
            id = "exp_water_cycle",
            title = "Mini Water Cycle in a Bowl",
            materials = listOf("Clear glass bowl", "Small empty cup", "Warm water", "Plastic wrap & 1 ice cube"),
            steps = listOf(
                "Pour a little warm water into the big bowl (with an adult's help).",
                "Place the small empty cup upright in the center.",
                "Cover the bowl tightly with plastic wrap and place an ice cube on top.",
                "Wait 10 minutes and observe droplets forming and dripping into the cup!"
            ),
            safetyNote = "Ask a parent or teacher to handle warm water safely.",
            scientificPrinciple = "Evaporation (warm water rising), Condensation (cooling on wrap), and Precipitation (droplets falling)."
        ),
        ScienceExperimentItem(
            id = "exp_density",
            title = "Floating & Sinking Lemon Test",
            materials = listOf("2 tall glasses of water", "1 whole lemon", "3 spoons of table salt"),
            steps = listOf(
                "Drop the lemon gently into plain tap water — notice it sinks or barely floats.",
                "Stir 3 spoons of salt into the second glass until dissolved.",
                "Place the lemon in salty water — watch it float higher!"
            ),
            safetyNote = "Wash hands after handling salt water; do not drink the experiment water.",
            scientificPrinciple = "Dissolved salt increases water density, increasing upward buoyant force."
        )
    )

    val educationalStories: List<EducationalStoryItem> = listOf(
        EducationalStoryItem(
            id = "story_banyan",
            title = "The Banyan Seed and Patience",
            languageBadge = "English • Moral Story",
            paragraphs = listOf(
                "Little Meera held a tiny banyan seed in her palm and wondered how something smaller than a grain of rice could grow into a giant shade tree.",
                "Her grandfather smiled: 'Every great scholar and every tall tree grows one steady day at a time. Water it gently, give it sunlight, and never rush.'",
                "That week, Meera practiced reading 15 minutes every morning. By the end of the month, she finished her first full storybook!"
            ),
            takeaway = "Consistent daily learning builds extraordinary strength over time."
        ),
        EducationalStoryItem(
            id = "story_thiruvalluvar",
            title = "அறிவு எனும் செல்வம் (Wealth of Wisdom)",
            languageBadge = "தமிழ் • Tamil Story",
            paragraphs = listOf(
                "மழையில் நனையாத, திருடரால் திருட முடியாத ஒரே செல்வம் கல்வி மட்டுமே என்று கவிமணி மாணவர்களிடம் கூறினார்.",
                "நாம் பகிர்ந்து கொள்ளக் கொள்ள குறையாமல் வளர்வது அறிவு மட்டுமே!"
            ),
            takeaway = "கல்விச் செல்வம் பகிரும் போது வளரும் (Knowledge grows when shared)."
        )
    )

    val memoryPairs: List<MemoryCardPair> = listOf(
        MemoryCardPair(1, "H₂O", "Water"),
        MemoryCardPair(2, "O₂", "Oxygen"),
        MemoryCardPair(3, "F = ma", "Force"),
        MemoryCardPair(4, "1/2", "50%"),
        MemoryCardPair(5, "வணக்கம்", "Hello"),
        MemoryCardPair(6, "Chlorophyll", "Green Leaf")
    )
}
