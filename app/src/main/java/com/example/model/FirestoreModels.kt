package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ParentAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val parentName: String = "",
    val parentEmail: String = "",
    val consentGranted: Boolean = false,
    val consentMethod: String = ConsentMethod.PENDING.name,
    val consentTimestampMillis: Long = 0L,
    val dailyLearningLimitMinutes: Long = 60L,
    val micEnabled: Boolean = false,
    val cameraEnabled: Boolean = false,
    val voicePlaybackEnabled: Boolean = true,
    val floatingAssistantEnabled: Boolean = false,
    val demoModeAcknowledged: Boolean = true,
    val parentPinHash: String = "",
    val activeStudentId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun consentMethodEnum(): ConsentMethod = ConsentMethod.fromRaw(consentMethod)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "parentName" to parentName.take(80).ifBlank { "Parent" },
        "parentEmail" to parentEmail.take(120),
        "consentGranted" to consentGranted,
        "consentMethod" to consentMethod,
        "consentTimestampMillis" to consentTimestampMillis.coerceAtLeast(0L),
        "dailyLearningLimitMinutes" to dailyLearningLimitMinutes.coerceIn(15L, 240L),
        "micEnabled" to micEnabled,
        "cameraEnabled" to cameraEnabled,
        "voicePlaybackEnabled" to voicePlaybackEnabled,
        "floatingAssistantEnabled" to floatingAssistantEnabled,
        "demoModeAcknowledged" to demoModeAcknowledged,
        "parentPinHash" to parentPinHash.take(128),
        "activeStudentId" to activeStudentId.take(128),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val gradeBand: String = GradeBand.GRADE_3_5.name,
    val gradeLabel: String = "Grade 4",
    val board: String = EducationBoard.TN_STATE_BOARD.name,
    val preferredLanguage: String = AppLanguage.ENGLISH.name,
    val learningLevel: String = LearningLevel.INTERMEDIATE.name,
    val subjectsOfInterest: List<String> = emptyList(),
    val totalXp: Long = 0L,
    val streakDays: Long = 1L,
    val lessonsCompleted: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun gradeBandEnum(): GradeBand = GradeBand.fromRaw(gradeBand)
    fun boardEnum(): EducationBoard = EducationBoard.fromRaw(board)
    fun languageEnum(): AppLanguage = AppLanguage.fromRaw(preferredLanguage)
    fun levelEnum(): LearningLevel = LearningLevel.fromRaw(learningLevel)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "studentName" to studentName.trim().take(60).ifBlank { "Student" },
        "gradeBand" to gradeBandEnum().name,
        "gradeLabel" to gradeLabel.trim().take(30).ifBlank { "Grade 4" },
        "board" to boardEnum().name,
        "preferredLanguage" to languageEnum().name,
        "learningLevel" to levelEnum().name,
        "subjectsOfInterest" to subjectsOfInterest.take(10),
        "totalXp" to totalXp.coerceIn(0L, 1_000_000L),
        "streakDays" to streakDays.coerceIn(0L, 3650L),
        "lessonsCompleted" to lessonsCompleted.coerceIn(0L, 10_000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class LearningRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val recordType: String = RecordType.QUIZ.name,
    val subject: String = "",
    val topic: String = "",
    val score: Long = 0L,
    val maxScore: Long = 100L,
    val durationSeconds: Long = 0L,
    val masteryLevel: String = MasteryLevel.EXPLORING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun recordTypeEnum(): RecordType = RecordType.fromRaw(recordType)
    fun masteryEnum(): MasteryLevel = MasteryLevel.fromRaw(masteryLevel)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "studentId" to studentId.take(128),
        "recordType" to recordTypeEnum().name,
        "subject" to subject.trim().take(60).ifBlank { "General" },
        "topic" to topic.trim().take(120).ifBlank { "Practice" },
        "score" to score.coerceIn(0L, 100L),
        "maxScore" to maxScore.coerceIn(1L, 100L),
        "durationSeconds" to durationSeconds.coerceIn(0L, 86400L),
        "masteryLevel" to masteryEnum().name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class TutorMessageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val sessionMode: String = SessionMode.TEXT.name,
    val role: String = MessageRole.TEACHER.name,
    val languageCode: String = "en-IN",
    val content: String = "",
    val providerLabel: String = "Curriculum Demo Engine",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun sessionModeEnum(): SessionMode = SessionMode.fromRaw(sessionMode)
    fun roleEnum(): MessageRole = MessageRole.fromRaw(role)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "studentId" to studentId.take(128),
        "sessionMode" to sessionModeEnum().name,
        "role" to roleEnum().name,
        "languageCode" to languageCode.take(20).ifBlank { "en-IN" },
        "content" to content.trim().take(4000).ifBlank { " " },
        "providerLabel" to providerLabel.take(80).ifBlank { "Curriculum Demo Engine" },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
