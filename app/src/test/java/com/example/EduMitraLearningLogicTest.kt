package com.example

import com.example.domain.ai.CurriculumDemoAiProvider
import com.example.domain.ai.LanguageDetector
import com.example.domain.ai.MathStepSolver
import com.example.domain.ai.PluggableAiTutorRouter
import com.example.domain.ai.TutorIntent
import com.example.domain.ai.TutorRequest
import com.example.domain.curriculum.CurriculumEngine
import com.example.domain.phonics.PhonicsAcademyData
import com.example.domain.quiz.QuizAndChallengeEngine
import com.example.model.AppLanguage
import com.example.model.EducationBoard
import com.example.model.GradeBand
import com.example.model.LearningLevel
import com.example.model.LearningRecord
import com.example.model.StudentProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EduMitraLearningLogicTest {

    @Test
    fun `language detector recognizes Tamil script and Tanglish code-switching`() {
        val tamilResult = LanguageDetector.detect("அம்மா, photosynthesis என்றால் என்ன?", AppLanguage.ENGLISH)
        assertEquals(AppLanguage.TAMIL, tamilResult.detectedLanguage)
        assertTrue(tamilResult.isTanglishCodeSwitched)

        val tanglishResult = LanguageDetector.detect("photosynthesis enna sollunga", AppLanguage.ENGLISH)
        assertEquals(AppLanguage.TAMIL, tanglishResult.detectedLanguage)
        assertTrue(tanglishResult.isTanglishCodeSwitched)

        val switchResult = LanguageDetector.detect("Explain it in English.", AppLanguage.TAMIL)
        assertEquals(AppLanguage.ENGLISH, switchResult.detectedLanguage)
        assertTrue(switchResult.explicitSwitchRequested)

        val hindiResult = LanguageDetector.detect("नमस्ते मित्र, विज्ञान समझाएं", AppLanguage.ENGLISH)
        assertEquals(AppLanguage.HINDI, hindiResult.detectedLanguage)
    }

    @Test
    fun `math step solver solves linear equations fractions and percentages deterministically`() {
        val linear = MathStepSolver.trySolve("2x + 4 = 12")
        assertNotNull(linear)
        assertEquals("x = 4", linear!!.finalAnswer)
        assertTrue(linear.hints.isNotEmpty())
        assertTrue(linear.steps.size >= 3)

        val fraction = MathStepSolver.trySolve("1/2 + 1/3")
        assertNotNull(fraction)
        assertEquals("5/6", fraction!!.finalAnswer)

        val percent = MathStepSolver.trySolve("25% of 200")
        assertNotNull(percent)
        assertEquals("50", percent!!.finalAnswer)

        val divZero = MathStepSolver.trySolve("10 / 0")
        assertNotNull(divZero)
        assertEquals("Undefined", divZero!!.finalAnswer)
    }

    @Test
    fun `phonics word evaluation accurately matches and gives honest feedback`() {
        val exact = PhonicsAcademyData.evaluateSpokenWord("Apple", "apple")
        assertTrue(exact.isWordMatched)
        assertEquals(100, exact.similarityPercent)
        assertTrue(exact.honestFeedback.contains("word matching"))

        val miss = PhonicsAcademyData.evaluateSpokenWord("banana", "apple")
        assertFalse(miss.isWordMatched)
        assertTrue(miss.similarityPercent < 50)
    }

    @Test
    fun `adaptive quiz difficulty scales based on student scores`() {
        val highScores = listOf(
            LearningRecord(score = 90L),
            LearningRecord(score = 95L)
        )
        assertEquals(LearningLevel.ADVANCED, QuizAndChallengeEngine.adaptDifficulty(highScores, LearningLevel.FOUNDATIONAL))

        val lowScores = listOf(
            LearningRecord(score = 40L),
            LearningRecord(score = 50L)
        )
        assertEquals(LearningLevel.FOUNDATIONAL, QuizAndChallengeEngine.adaptDifficulty(lowScores, LearningLevel.INTERMEDIATE))
    }

    @Test
    fun `curriculum demo provider labels demo mode and stays honest on unknown topics`() = runTest {
        val router = PluggableAiTutorRouter(CurriculumDemoAiProvider())
        val provider = router.resolveProvider(configuredServerUrl = "", isOnline = false)
        assertFalse(provider.isLiveServerBackend)

        val student = StudentProfile(
            studentName = "Kavin",
            gradeBand = GradeBand.GRADE_3_5.name,
            gradeLabel = "Grade 4",
            board = EducationBoard.TN_STATE_BOARD.name
        )

        val tamilPhoto = provider.generateReply(
            TutorRequest(
                query = "அம்மா, photosynthesis என்றால் என்ன?",
                student = student,
                activeLanguage = AppLanguage.TAMIL
            )
        )
        assertTrue(tamilPhoto.isDemoMode)
        assertEquals(AppLanguage.TAMIL, tamilPhoto.detectedLanguage)
        assertTrue(tamilPhoto.replyText.contains("ஒளிச்சேர்க்கை"))

        val unknownTopic = provider.generateReply(
            TutorRequest(
                query = "Explain quantum chromodynamics lattice perturbation theory",
                student = student,
                activeLanguage = AppLanguage.ENGLISH,
                intent = TutorIntent.EXPLAIN_CONCEPT
            )
        )
        assertTrue(unknownTopic.isDemoMode)
        assertTrue(unknownTopic.replyText.contains("Demo Mode"))
    }

    @Test
    fun `curriculum engine provides grade-specific modules for all grade bands`() {
        GradeBand.entries.forEach { band ->
            val lessons = CurriculumEngine.lessonsFor(band, EducationBoard.CBSE)
            assertTrue("Expected lessons for $band", lessons.isNotEmpty())
        }
    }
}
