package com.example.model

import java.util.Locale

enum class GradeBand(
    val title: String,
    val subtitle: String,
    val gradeOptions: List<String>,
    val teachingStyle: String,
    val coreSubjects: List<String>
) {
    LKG_UKG(
        title = "LKG – UKG",
        subtitle = "Early Foundations",
        gradeOptions = listOf("LKG", "UKG"),
        teachingStyle = "Playful stories, rhymes, sound games, colors, shapes, and joyful praise.",
        coreSubjects = listOf("Alphabet & Phonics", "Rhymes", "Numbers 1-50", "Colors & Shapes", "Animals & Fruits", "Basic Vocabulary")
    ),
    GRADE_1_2(
        title = "Grades 1 – 2",
        subtitle = "Early Primary",
        gradeOptions = listOf("Grade 1", "Grade 2"),
        teachingStyle = "Short sentences, picture-like real-life examples, guided reading, and gentle hints.",
        coreSubjects = listOf("Reading & Phonics", "Writing & Grammar", "Mathematics", "Basic Science", "Tamil / Language")
    ),
    GRADE_3_5(
        title = "Grades 3 – 5",
        subtitle = "Upper Primary",
        gradeOptions = listOf("Grade 3", "Grade 4", "Grade 5"),
        teachingStyle = "Curious discovery, everyday analogies, step-by-step problem solving, and quizzes.",
        coreSubjects = listOf("English", "Tamil", "Mathematics", "EVS", "Science", "Social Studies")
    ),
    GRADE_6_8(
        title = "Grades 6 – 8",
        subtitle = "Middle School",
        gradeOptions = listOf("Grade 6", "Grade 7", "Grade 8"),
        teachingStyle = "Structured concept building, experiments, logical reasoning, and intro coding.",
        coreSubjects = listOf("Mathematics", "Science", "Social Science", "Languages", "Introductory Coding")
    ),
    GRADE_9_10(
        title = "Grades 9 – 10",
        subtitle = "Board Prep",
        gradeOptions = listOf("Grade 9", "Grade 10"),
        teachingStyle = "Board-aligned rigor, derivation clarity, exam mark-scheme focus, and mock drills.",
        coreSubjects = listOf("Mathematics", "Physics", "Chemistry", "Biology", "Social Science", "Languages", "Board Exam Prep")
    ),
    GRADE_11_12(
        title = "Grades 11 – 12",
        subtitle = "Higher Secondary",
        gradeOptions = listOf("Grade 11", "Grade 12"),
        teachingStyle = "Deep analytical reasoning, formula derivations, conceptual links, and competitive prep.",
        coreSubjects = listOf("Physics", "Chemistry", "Mathematics", "Biology", "Computer Science", "Commerce", "Competitive Foundations")
    );

    companion object {
        fun fromRaw(raw: String?): GradeBand =
            entries.firstOrNull { it.name == raw } ?: GRADE_3_5
    }
}

enum class EducationBoard(val displayName: String, val shortCode: String) {
    TN_STATE_BOARD("Tamil Nadu State Board (Samacheer)", "TN State"),
    CBSE("CBSE (NCERT)", "CBSE"),
    ICSE("ICSE / ISC", "ICSE"),
    OTHER("Other State / International Board", "Other");

    companion object {
        fun fromRaw(raw: String?): EducationBoard =
            entries.firstOrNull { it.name == raw } ?: TN_STATE_BOARD
    }
}

enum class AppLanguage(
    val displayName: String,
    val nativeName: String,
    val bcp47Tag: String,
    val locale: Locale,
    val sampleGreeting: String
) {
    TAMIL("Tamil", "தமிழ்", "ta-IN", Locale("ta", "IN"), "வணக்கம்! இன்று நாம் என்ன கற்கலாம்?"),
    ENGLISH("English", "English", "en-IN", Locale("en", "IN"), "Hello! What would you like to learn today?"),
    HINDI("Hindi", "हिन्दी", "hi-IN", Locale("hi", "IN"), "नमस्ते! आज हम क्या सीखेंगे?"),
    TELUGU("Telugu", "తెలుగు", "te-IN", Locale("te", "IN"), "నమస్కారం! ఈరోజు మనం ఏమి నేర్చుకుందాం?"),
    MALAYALAM("Malayalam", "മലയാളം", "ml-IN", Locale("ml", "IN"), "നമസ്കാരം! ഇന്ന് നമുക്ക് എന്താണ് പഠിക്കേണ്ടത്?"),
    KANNADA("Kannada", "ಕನ್ನಡ", "kn-IN", Locale("kn", "IN"), "ನಮಸ್ಕಾರ! ಇಂದು ನಾವು ಏನು ಕಲಿಯೋಣ?");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.name == raw } ?: ENGLISH

        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.bcp47Tag.equals(tag, ignoreCase = true) || it.locale.language.equals(tag, ignoreCase = true) } ?: ENGLISH
    }
}

enum class LearningLevel(val title: String, val description: String) {
    FOUNDATIONAL("Foundational", "Gentle pace with extra examples and visual steps"),
    INTERMEDIATE("Intermediate", "Balanced school-pace explanations and practice"),
    ADVANCED("Advanced", "Challenge questions, deeper derivations, and speed drills");

    companion object {
        fun fromRaw(raw: String?): LearningLevel =
            entries.firstOrNull { it.name == raw } ?: INTERMEDIATE
    }
}

enum class ConsentMethod {
    GOOGLE_ACCOUNT_VERIFICATION,
    PARENT_PIN_VERIFICATION,
    PENDING;

    companion object {
        fun fromRaw(raw: String?): ConsentMethod =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class RecordType(val label: String) {
    QUIZ("Quiz"),
    PHONICS("Phonics"),
    SUBJECT_LESSON("Subject Lesson"),
    HOMEWORK("Homework"),
    VOICE_SESSION("Voice Tutor");

    companion object {
        fun fromRaw(raw: String?): RecordType =
            entries.firstOrNull { it.name == raw } ?: SUBJECT_LESSON
    }
}

enum class MasteryLevel(val label: String) {
    EXPLORING("Exploring"),
    PRACTICING("Practicing"),
    MASTERED("Mastered");

    companion object {
        fun fromRaw(raw: String?): MasteryLevel =
            entries.firstOrNull { it.name == raw } ?: EXPLORING
    }
}

enum class SessionMode {
    VOICE,
    TEXT,
    HOMEWORK;

    companion object {
        fun fromRaw(raw: String?): SessionMode =
            entries.firstOrNull { it.name == raw } ?: TEXT
    }
}

enum class MessageRole {
    STUDENT,
    TEACHER;

    companion object {
        fun fromRaw(raw: String?): MessageRole =
            entries.firstOrNull { it.name == raw } ?: TEACHER
    }
}

enum class ExplanationDepth(val label: String) {
    SIMPLE("Simple"),
    STEP_BY_STEP("Step-by-Step"),
    ADVANCED("Advanced")
}
