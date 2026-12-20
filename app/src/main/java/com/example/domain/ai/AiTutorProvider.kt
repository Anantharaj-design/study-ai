package com.example.domain.ai

import com.example.model.AppLanguage
import com.example.model.ExplanationDepth
import com.example.model.StudentProfile

enum class TutorIntent {
    EXPLAIN_CONCEPT,
    HINTS_FIRST,
    REVISION_NOTES,
    PRACTICE_QUESTIONS,
    STUDY_PLAN,
    CHECK_ANSWER
}

data class TutorRequest(
    val query: String,
    val student: StudentProfile,
    val activeLanguage: AppLanguage,
    val depth: ExplanationDepth = ExplanationDepth.STEP_BY_STEP,
    val intent: TutorIntent = TutorIntent.EXPLAIN_CONCEPT,
    val isVoiceMode: Boolean = false,
    val tanglishAutoDetect: Boolean = true,
    val studentAttempt: String = ""
)

data class TutorResponse(
    val replyText: String,
    val spokenText: String,
    val detectedLanguage: AppLanguage,
    val isCodeSwitched: Boolean,
    val hints: List<String> = emptyList(),
    val stepByStep: List<String> = emptyList(),
    val realWorldExample: String? = null,
    val followUpQuestion: String? = null,
    val providerBadge: String,
    val isDemoMode: Boolean,
    val verifiedSourceNote: String
)

interface AiTutorProvider {
    val providerId: String
    val providerDisplayName: String
    val isLiveServerBackend: Boolean

    suspend fun generateReply(request: TutorRequest): TutorResponse
}
