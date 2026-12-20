package com.example.domain.curriculum

import com.example.data.local.OfflineLessonEntity
import com.example.model.EducationBoard
import com.example.model.GradeBand

data class CurriculumLesson(
    val lessonId: String,
    val gradeBand: GradeBand,
    val subject: String,
    val title: String,
    val summary: String,
    val simpleExplanation: String,
    val advancedExplanation: String,
    val realWorldExample: String,
    val revisionNotes: List<String>,
    val oralPracticePrompt: String,
    val estimatedMinutes: Int
) {
    fun toOfflineEntity(): OfflineLessonEntity = OfflineLessonEntity(
        lessonId = lessonId,
        gradeBand = gradeBand.name,
        subject = subject,
        title = title,
        summary = summary,
        explanation = simpleExplanation,
        realWorldExample = realWorldExample,
        revisionNotes = revisionNotes.joinToString("\n• ", prefix = "• "),
        completed = false
    )
}

object CurriculumEngine {

    val lessonsCatalog: List<CurriculumLesson> = listOf(
        // LKG - UKG
        CurriculumLesson(
            lessonId = "lkg_phonics_sounds",
            gradeBand = GradeBand.LKG_UKG,
            subject = "Alphabet & Phonics",
            title = "Happy Letter Sounds (A to Z)",
            summary = "Meet letters by their friendly sounds and joyful rhymes.",
            simpleExplanation = "Every letter has a special voice! 'A' says /a/ as in Apple, 'B' says /b/ as in Ball, and 'S' says /s/ like a gentle snake.",
            advancedExplanation = "Phonemic awareness pairs each grapheme (letter shape) with its primary phoneme (sound) for early decoding.",
            realWorldExample = "Look around your room: 'B' is for Book, 'C' is for Cup!",
            revisionNotes = listOf("A = /a/ Apple", "B = /b/ Ball", "C = /k/ Cat", "S = /s/ Sun"),
            oralPracticePrompt = "Say aloud: 'Ants on an Apple, /a/ /a/ /a/!'",
            estimatedMinutes = 8
        ),
        CurriculumLesson(
            lessonId = "lkg_colors_shapes",
            gradeBand = GradeBand.LKG_UKG,
            subject = "Colors & Shapes",
            title = "Circle, Square & Mango Colors",
            summary = "Spot circles, triangles, and bright fruits around home.",
            simpleExplanation = "A Circle is round like a coin or idli! A Triangle has 3 corners like a samosa. A Square has 4 equal sides.",
            advancedExplanation = "Identify 2D geometric attributes (sides and vertices) using everyday Indian household objects.",
            realWorldExample = "Bangles are circles, a chessboard square has 4 equal sides, and ripe mangoes are golden yellow.",
            revisionNotes = listOf("Circle = 0 corners", "Triangle = 3 sides", "Square = 4 equal sides"),
            oralPracticePrompt = "Point to one circle and one yellow fruit in your home or picture book!",
            estimatedMinutes = 6
        ),

        // Grades 1 - 2
        CurriculumLesson(
            lessonId = "g1_reading_cvc",
            gradeBand = GradeBand.GRADE_1_2,
            subject = "Reading & Phonics",
            title = "Blending 3-Letter Words (CVC)",
            summary = "Blend consonant-vowel-consonant sounds smoothly to read fast.",
            simpleExplanation = "Put 3 sounds together like train cars! /c/ + /a/ + /t/ becomes 'cat'. /s/ + /u/ + /n/ becomes 'sun'.",
            advancedExplanation = "CVC decoding blends onset consonant, short medial vowel, and coda consonant smoothly without pausing.",
            realWorldExample = "Reading short signs like 'BUS', 'PEN', and 'MAP' on family trips.",
            revisionNotes = listOf("Short a: cat, mat, bat", "Short e: pen, hen", "Short u: sun, cup"),
            oralPracticePrompt = "Read aloud smoothly: 'The red hen sat in the sun.'",
            estimatedMinutes = 10
        ),
        CurriculumLesson(
            lessonId = "g1_math_place_value",
            gradeBand = GradeBand.GRADE_1_2,
            subject = "Mathematics",
            title = "Tens and Ones Bundles",
            summary = "Count faster by grouping sticks into bundles of ten.",
            simpleExplanation = "24 means 2 bundles of Ten sticks and 4 single Ones sticks! Grouping by 10 makes adding super easy.",
            advancedExplanation = "Base-10 place value represents two-digit numbers as 10 × tens + 1 × ones.",
            realWorldExample = "Two ₹10 notes plus four ₹1 coins equals ₹24!",
            revisionNotes = listOf("10 ones = 1 ten", "35 = 3 tens + 5 ones", "Count by 10s: 10, 20, 30..."),
            oralPracticePrompt = "How many tens and ones are in the number 47?",
            estimatedMinutes = 10
        ),

        // Grades 3 - 5
        CurriculumLesson(
            lessonId = "g4_science_photosynthesis",
            gradeBand = GradeBand.GRADE_3_5,
            subject = "Science",
            title = "How Plants Cook Food (Photosynthesis)",
            summary = "Discover how green leaves turn sunlight, water, and air into food.",
            simpleExplanation = "Green leaves contain Chlorophyll which traps sunlight. Using water from roots and carbon dioxide from air, plants make glucose and release oxygen.",
            advancedExplanation = "6CO₂ + 6H₂O + Sunlight -> C₆H₁₂O₆ + 6O₂ inside chloroplasts.",
            realWorldExample = "Leaves are solar-powered kitchens! Without sunlight, leaves turn pale because they cannot make food.",
            revisionNotes = listOf("Inputs: Sunlight, Water, CO₂", "Pigment: Chlorophyll", "Outputs: Glucose + Oxygen"),
            oralPracticePrompt = "Explain in Tamil or English: Why do plants need sunlight?",
            estimatedMinutes = 12
        ),
        CurriculumLesson(
            lessonId = "g4_math_fractions",
            gradeBand = GradeBand.GRADE_3_5,
            subject = "Mathematics",
            title = "Fractions in Everyday Sharing",
            summary = "Understand numerators, denominators, and equivalent fractions.",
            simpleExplanation = "A fraction names equal parts of a whole. In 3/4, 4 is the total equal parts (denominator) and 3 is the parts we took (numerator).",
            advancedExplanation = "Equivalent fractions represent the same proportion (e.g., 1/2 = 2/4 = 4/8) by multiplying numerator and denominator by the same nonzero integer.",
            realWorldExample = "Cutting a watermelon into 8 equal slices and sharing 4 slices gives 4/8 = 1/2 of the watermelon.",
            revisionNotes = listOf("Numerator = top", "Denominator = bottom", "Like fractions share the same denominator"),
            oralPracticePrompt = "If you eat 2 slices out of 6 equal cake slices, what fraction is left?",
            estimatedMinutes = 12
        ),
        CurriculumLesson(
            lessonId = "g4_tamil_thirukkural",
            gradeBand = GradeBand.GRADE_3_5,
            subject = "Tamil",
            title = "திருக்குறள் — கல்வி (Education)",
            summary = "Learn timeless Tamil couplets on lifelong learning and good character.",
            simpleExplanation = "கற்க கசடறக் கற்பவை கற்றபின் நிற்க அதற்குத் தக — குற்றமறக் கற்று, கற்றபடி நன்னெறியில் வாழ வேண்டும்.",
            advancedExplanation = "Thiruvalluvar emphasizes both flaw-free mastery (கசடறக் கற்றல்) and ethical application (நிற்க அதற்குத் தக).",
            realWorldExample = "Practicing honesty and kindness at school after reading stories about truth.",
            revisionNotes = listOf("கசடற = குற்றமில்லாமல்", "தக = தகுந்தபடி"),
            oralPracticePrompt = "Recite the couplet slowly and share one meaning in your own words.",
            estimatedMinutes = 10
        ),

        // Grades 6 - 8
        CurriculumLesson(
            lessonId = "g7_coding_loops",
            gradeBand = GradeBand.GRADE_6_8,
            subject = "Introductory Coding",
            title = "Algorithms, Variables & Loops",
            summary = "Write clean step-by-step instructions and repeat tasks with loops.",
            simpleExplanation = "A variable is a labeled box storing data (like score = 10). A loop repeats steps cleanly without copy-pasting code!",
            advancedExplanation = "Iteration structures (for/while loops) execute blocks deterministically until a termination condition is met, reducing code duplication.",
            realWorldExample = "An automatic washing machine uses a loop to rinse 3 times before spinning.",
            revisionNotes = listOf("Variable stores a value", "For-loop repeats known count", "While-loop repeats while condition is true"),
            oralPracticePrompt = "Describe a daily morning routine as a 4-step algorithm!",
            estimatedMinutes = 15
        ),
        CurriculumLesson(
            lessonId = "g7_science_electricity",
            gradeBand = GradeBand.GRADE_6_8,
            subject = "Science",
            title = "Electric Circuits & Conductors",
            summary = "Understand closed circuits, switches, conductors, and insulators.",
            simpleExplanation = "Electric current only flows in a complete closed loop from cell (+) through the bulb back to (-). Copper conducts electricity; rubber insulates.",
            advancedExplanation = "Conventional current flows from higher to lower potential when a closed conducting path exists with minimal resistance.",
            realWorldExample = "Electricians wear rubber gloves (insulators) while handling copper wires (conductors).",
            revisionNotes = listOf("Closed circuit = bulb glows", "Open switch = no current", "Metals conduct; plastic/wood insulate"),
            oralPracticePrompt = "Why are screwdriver handles covered in plastic?",
            estimatedMinutes = 14
        ),

        // Grades 9 - 10
        CurriculumLesson(
            lessonId = "g10_physics_newton",
            gradeBand = GradeBand.GRADE_9_10,
            subject = "Physics",
            title = "Laws of Motion & Momentum",
            summary = "Master inertia, F = ma, conservation of momentum, and board problems.",
            simpleExplanation = "Force changes motion: F = m × a. Momentum (p = m × v) is conserved in collisions when no external force acts.",
            advancedExplanation = "By Newton's Second Law, F_net = dp/dt. In an isolated system, total linear momentum before collision equals total linear momentum after collision.",
            realWorldExample = "Catching a fast cricket ball by pulling your hands backward increases impact time, reducing force on your palms.",
            revisionNotes = listOf("SI unit of Force = Newton (kg·m/s²)", "p = m × v", "Action = -Reaction on distinct bodies"),
            oralPracticePrompt = "Explain why a fielder pulls hands back while catching a cricket ball.",
            estimatedMinutes = 18
        ),
        CurriculumLesson(
            lessonId = "g10_math_quadratics",
            gradeBand = GradeBand.GRADE_9_10,
            subject = "Mathematics",
            title = "Quadratic Equations & Discriminant",
            summary = "Solve ax² + bx + c = 0 by factoring and quadratic formula.",
            simpleExplanation = "Check the discriminant D = b² - 4ac first! If D > 0, there are 2 real roots; if D = 0, equal roots; if D < 0, no real roots.",
            advancedExplanation = "Roots x = (-b ± √(b² - 4ac)) / 2a. Always verify sum of roots (-b/a) and product of roots (c/a) in board exams.",
            realWorldExample = "Calculating the parabolic path of a thrown ball or optimal rectangular garden area.",
            revisionNotes = listOf("D = b² - 4ac", "Sum of roots = -b/a", "Product of roots = c/a"),
            oralPracticePrompt = "What does D = 0 tell us about the roots of a quadratic equation?",
            estimatedMinutes = 20
        ),

        // Grades 11 - 12
        CurriculumLesson(
            lessonId = "g12_cs_complexity",
            gradeBand = GradeBand.GRADE_11_12,
            subject = "Computer Science",
            title = "Recursion & Binary Search Foundations",
            summary = "Analyze divide-and-conquer efficiency and O(log n) search.",
            simpleExplanation = "Binary Search splits a sorted list in half each step! Searching 1,000 items takes at most 10 comparisons instead of 1,000.",
            advancedExplanation = "Binary search recurrence T(n) = T(n/2) + O(1) yields O(log₂ n) time complexity, requiring a sorted random-access structure.",
            realWorldExample = "Opening a dictionary right in the middle to find a word faster instead of flipping from page 1.",
            revisionNotes = listOf("Precondition: Sorted array", "Time: O(log n)", "Always define a base case in recursion"),
            oralPracticePrompt = "Why does Binary Search fail if the array is unsorted?",
            estimatedMinutes = 20
        ),
        CurriculumLesson(
            lessonId = "g12_commerce_accounting",
            gradeBand = GradeBand.GRADE_11_12,
            subject = "Commerce",
            title = "Accounting Equation & Balance Sheet",
            summary = "Understand Assets = Liabilities + Owner's Equity with clarity.",
            simpleExplanation = "Everything a business owns (Assets) is funded either by loans (Liabilities) or the owner's investment (Capital/Equity).",
            advancedExplanation = "Dual-aspect concept ensures every financial transaction maintains Assets = Liabilities + Capital across ledger accounts.",
            realWorldExample = "Starting a bookshop with ₹50,000 savings + ₹20,000 bank loan gives ₹70,000 in Cash/Books Assets.",
            revisionNotes = listOf("Assets = Liabilities + Capital", "Debit what comes in, Credit what goes out (Real A/c)"),
            oralPracticePrompt = "If a business buys machinery for cash, how does the accounting equation stay balanced?",
            estimatedMinutes = 18
        )
    )

    fun lessonsFor(gradeBand: GradeBand, board: EducationBoard): List<CurriculumLesson> {
        val exact = lessonsCatalog.filter { it.gradeBand == gradeBand }
        return exact.ifEmpty { lessonsCatalog.take(4) }
    }
}
