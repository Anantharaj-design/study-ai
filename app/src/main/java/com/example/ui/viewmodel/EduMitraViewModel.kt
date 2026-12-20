package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferencesDataStore
import com.example.data.local.AppPreferencesState
import com.example.data.local.CachedProgressEntity
import com.example.data.local.EduMitraDao
import com.example.data.local.OfflineLessonEntity
import com.example.data.remote.FirestoreRepository
import com.example.domain.ai.PluggableAiTutorRouter
import com.example.domain.ai.TutorIntent
import com.example.domain.ai.TutorRequest
import com.example.domain.ai.TutorResponse
import com.example.domain.curriculum.CurriculumLesson
import com.example.domain.quiz.QuizAndChallengeEngine
import com.example.domain.voice.NetworkConnectivityMonitor
import com.example.domain.voice.VoiceTeacherController
import com.example.model.AppLanguage
import com.example.model.EducationBoard
import com.example.model.ExplanationDepth
import com.example.model.GradeBand
import com.example.model.LearningLevel
import com.example.model.LearningRecord
import com.example.model.MasteryLevel
import com.example.model.MessageRole
import com.example.model.ParentAccount
import com.example.model.RecordType
import com.example.model.SessionMode
import com.example.model.StudentProfile
import com.example.model.TutorMessageRecord
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class LocalTutorMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val language: AppLanguage,
    val isCodeSwitched: Boolean = false,
    val providerBadge: String = "Demo Mode • Curriculum Engine",
    val isDemoMode: Boolean = true,
    val realWorldExample: String? = null,
    val followUpQuestion: String? = null,
    val hints: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val sourceNote: String = ""
)

data class OnboardingDraft(
    val studentName: String = "",
    val gradeBand: GradeBand = GradeBand.GRADE_3_5,
    val gradeLabel: String = "Grade 4",
    val board: EducationBoard = EducationBoard.TN_STATE_BOARD,
    val preferredLanguage: AppLanguage = AppLanguage.ENGLISH,
    val learningLevel: LearningLevel = LearningLevel.INTERMEDIATE,
    val subjects: Set<String> = setOf("Mathematics", "Science", "English")
)

class EduMitraViewModel(
    private val firestoreRepo: FirestoreRepository,
    private val dao: EduMitraDao,
    private val prefs: AppPreferencesDataStore,
    val voiceController: VoiceTeacherController,
    private val networkMonitor: NetworkConnectivityMonitor,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String
) : ViewModel() {

    private val aiRouter = PluggableAiTutorRouter()

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val preferences: StateFlow<AppPreferencesState> = prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppPreferencesState())

    val parentAccountState: StateFlow<UiState<ParentAccount?>> = firestoreRepo.observeParentAccount(currentUserId)
        .map<ParentAccount?, UiState<ParentAccount?>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError("parent account", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val studentsState: StateFlow<UiState<List<StudentProfile>>> = firestoreRepo.observeStudents(currentUserId)
        .map<List<StudentProfile>, UiState<List<StudentProfile>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError("students", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val learningRecordsState: StateFlow<UiState<List<LearningRecord>>> = firestoreRepo.observeLearningRecords(currentUserId)
        .map<List<LearningRecord>, UiState<List<LearningRecord>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError("learning records", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val offlineLessons: StateFlow<List<OfflineLessonEntity>> = dao.observeOfflineLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeStudent: StateFlow<StudentProfile?> = combine(parentAccountState, studentsState) { parentUi, studentsUi ->
        val students = (studentsUi as? UiState.Success)?.data.orEmpty()
        val activeId = (parentUi as? UiState.Success)?.data?.activeStudentId.orEmpty()
        students.firstOrNull { it.id == activeId } ?: students.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _activeLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val activeLanguage: StateFlow<AppLanguage> = _activeLanguage.asStateFlow()

    private val _onboardingDraft = MutableStateFlow(OnboardingDraft())
    val onboardingDraft: StateFlow<OnboardingDraft> = _onboardingDraft.asStateFlow()

    private val _voiceMessages = MutableStateFlow<List<LocalTutorMessage>>(emptyList())
    val voiceMessages: StateFlow<List<LocalTutorMessage>> = _voiceMessages.asStateFlow()

    private val _textMessages = MutableStateFlow<List<LocalTutorMessage>>(emptyList())
    val textMessages: StateFlow<List<LocalTutorMessage>> = _textMessages.asStateFlow()

    private val _isTutorThinking = MutableStateFlow(false)
    val isTutorThinking: StateFlow<Boolean> = _isTutorThinking.asStateFlow()

    private val _lastSpokenReply = MutableStateFlow<Pair<String, AppLanguage>?>(null)
    val lastSpokenReply: StateFlow<Pair<String, AppLanguage>?> = _lastSpokenReply.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _parentUnlocked = MutableStateFlow(false)
    val parentUnlocked: StateFlow<Boolean> = _parentUnlocked.asStateFlow()

    init {
        viewModelScope.launch {
            activeStudent.collect { student ->
                if (student != null) {
                    _activeLanguage.value = student.languageEnum()
                }
            }
        }
        viewModelScope.launch {
            preferences.collect { pref ->
                voiceController.setSpeechRate(pref.ttsSpeechRate)
            }
        }
    }

    private fun <T> unwrapFirestoreError(label: String, error: Throwable): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Error observing $label", root)
        return UiState.Error(root.localizedMessage ?: "Failed to load $label")
    }

    fun clearActionFeedback() {
        _actionFeedback.value = null
    }

    fun setActiveLanguage(language: AppLanguage) {
        _activeLanguage.value = language
    }

    fun updateOnboardingDraft(transform: (OnboardingDraft) -> OnboardingDraft) {
        _onboardingDraft.value = transform(_onboardingDraft.value)
    }

    fun saveParentalConsent(
        parentName: String,
        pinCode: String,
        dailyLimitMinutes: Long,
        micEnabled: Boolean,
        cameraEnabled: Boolean,
        voicePlaybackEnabled: Boolean,
        floatingAssistantEnabled: Boolean,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = firestoreRepo.saveOrUpdateParentConsent(
                parentName = parentName.ifBlank { userDisplayName.ifBlank { "Parent" } },
                parentEmail = userEmail,
                pinCode = pinCode,
                dailyLimitMinutes = dailyLimitMinutes,
                micEnabled = micEnabled,
                cameraEnabled = cameraEnabled,
                voicePlaybackEnabled = voicePlaybackEnabled,
                floatingAssistantEnabled = floatingAssistantEnabled
            )
            _isSaving.value = false
            res.onSuccess {
                _actionFeedback.value = "Parental consent verified & saved."
                onComplete()
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage ?: "Failed to save parental consent."
            }
        }
    }

    fun saveOnboardingStudent(onComplete: () -> Unit) {
        val draft = _onboardingDraft.value
        val profile = StudentProfile(
            userId = currentUserId,
            studentName = draft.studentName.trim().ifBlank { "Student" },
            gradeBand = draft.gradeBand.name,
            gradeLabel = draft.gradeLabel,
            board = draft.board.name,
            preferredLanguage = draft.preferredLanguage.name,
            learningLevel = draft.learningLevel.name,
            subjectsOfInterest = draft.subjects.toList().take(10),
            totalXp = 50L,
            streakDays = 1L,
            lessonsCompleted = 0L
        )
        viewModelScope.launch {
            _isSaving.value = true
            val res = firestoreRepo.createOrUpdateStudent(profile)
            _isSaving.value = false
            res.onSuccess {
                _activeLanguage.value = draft.preferredLanguage
                _actionFeedback.value = "Welcome ${profile.studentName}! Profile ready."
                onComplete()
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage ?: "Failed to save student profile."
            }
        }
    }

    fun addChildProfile(
        name: String,
        gradeBand: GradeBand,
        gradeLabel: String,
        board: EducationBoard,
        language: AppLanguage
    ) {
        val profile = StudentProfile(
            userId = currentUserId,
            studentName = name.trim().ifBlank { "Learner" },
            gradeBand = gradeBand.name,
            gradeLabel = gradeLabel,
            board = board.name,
            preferredLanguage = language.name,
            learningLevel = LearningLevel.INTERMEDIATE.name,
            subjectsOfInterest = gradeBand.coreSubjects.take(4),
            totalXp = 0L,
            streakDays = 1L,
            lessonsCompleted = 0L
        )
        viewModelScope.launch {
            _isSaving.value = true
            val res = firestoreRepo.createOrUpdateStudent(profile)
            _isSaving.value = false
            res.onSuccess { _actionFeedback.value = "Added profile for ${profile.studentName}" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Could not add child" }
        }
    }

    fun switchActiveStudent(student: StudentProfile) {
        viewModelScope.launch {
            firestoreRepo.updateParentSettings(activeStudentId = student.id)
                .onSuccess {
                    _activeLanguage.value = student.languageEnum()
                    _voiceMessages.value = emptyList()
                    _textMessages.value = emptyList()
                    _actionFeedback.value = "Switched to ${student.studentName}"
                }
        }
    }

    fun updateStudentGradeBoardLanguage(
        gradeBand: GradeBand,
        gradeLabel: String,
        board: EducationBoard,
        language: AppLanguage
    ) {
        val student = activeStudent.value ?: return
        viewModelScope.launch {
            val updated = student.copy(
                gradeBand = gradeBand.name,
                gradeLabel = gradeLabel,
                board = board.name,
                preferredLanguage = language.name
            )
            firestoreRepo.createOrUpdateStudent(updated, existingId = student.id)
                .onSuccess {
                    _activeLanguage.value = language
                    _actionFeedback.value = "Learning profile updated"
                }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun sendTutorPrompt(
        query: String,
        isVoiceMode: Boolean,
        depth: ExplanationDepth = ExplanationDepth.STEP_BY_STEP,
        intent: TutorIntent = TutorIntent.EXPLAIN_CONCEPT,
        studentAttempt: String = ""
    ) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        val student = activeStudent.value ?: StudentProfile(
            userId = currentUserId,
            studentName = "Student",
            gradeBand = GradeBand.GRADE_3_5.name,
            gradeLabel = "Grade 4",
            preferredLanguage = _activeLanguage.value.name
        )

        val studentBubble = LocalTutorMessage(
            role = MessageRole.STUDENT,
            content = trimmed,
            language = _activeLanguage.value
        )
        if (isVoiceMode) {
            _voiceMessages.value = _voiceMessages.value + studentBubble
        } else {
            _textMessages.value = _textMessages.value + studentBubble
        }

        viewModelScope.launch {
            _isTutorThinking.value = true
            val pref = preferences.value
            val provider = aiRouter.resolveProvider(pref.aiBackendBaseUrl, isOnline.value)
            val response: TutorResponse = provider.generateReply(
                TutorRequest(
                    query = trimmed,
                    student = student,
                    activeLanguage = _activeLanguage.value,
                    depth = depth,
                    intent = intent,
                    isVoiceMode = isVoiceMode,
                    tanglishAutoDetect = pref.tanglishAutoDetect,
                    studentAttempt = studentAttempt
                )
            )
            _activeLanguage.value = response.detectedLanguage
            val teacherBubble = LocalTutorMessage(
                role = MessageRole.TEACHER,
                content = response.replyText,
                language = response.detectedLanguage,
                isCodeSwitched = response.isCodeSwitched,
                providerBadge = response.providerBadge,
                isDemoMode = response.isDemoMode,
                realWorldExample = response.realWorldExample,
                followUpQuestion = response.followUpQuestion,
                hints = response.hints,
                steps = response.stepByStep,
                sourceNote = response.verifiedSourceNote
            )
            if (isVoiceMode) {
                _voiceMessages.value = _voiceMessages.value + teacherBubble
                val parentCfg = (parentAccountState.value as? UiState.Success)?.data
                if (parentCfg?.voicePlaybackEnabled != false) {
                    _lastSpokenReply.value = response.spokenText to response.detectedLanguage
                    voiceController.speak(response.spokenText, response.detectedLanguage)
                }
            } else {
                _textMessages.value = _textMessages.value + teacherBubble
                _lastSpokenReply.value = response.spokenText to response.detectedLanguage
            }
            _isTutorThinking.value = false

            if (student.id.isNotBlank()) {
                firestoreRepo.saveTutorMessage(
                    TutorMessageRecord(
                        userId = currentUserId,
                        studentId = student.id,
                        sessionMode = if (isVoiceMode) SessionMode.VOICE.name else SessionMode.TEXT.name,
                        role = MessageRole.STUDENT.name,
                        languageCode = response.detectedLanguage.bcp47Tag,
                        content = trimmed,
                        providerLabel = response.providerBadge
                    )
                )
                firestoreRepo.saveTutorMessage(
                    TutorMessageRecord(
                        userId = currentUserId,
                        studentId = student.id,
                        sessionMode = if (isVoiceMode) SessionMode.VOICE.name else SessionMode.TEXT.name,
                        role = MessageRole.TEACHER.name,
                        languageCode = response.detectedLanguage.bcp47Tag,
                        content = response.replyText,
                        providerLabel = response.providerBadge
                    )
                )
            }
        }
    }

    fun replayLastAnswer() {
        val last = _lastSpokenReply.value ?: return
        voiceController.speak(last.first, last.second)
    }

    fun speakMessage(text: String, language: AppLanguage) {
        _lastSpokenReply.value = text to language
        voiceController.speak(text, language)
    }

    fun restartConversation(isVoiceMode: Boolean) {
        voiceController.stopSpeaking()
        voiceController.stopListening()
        if (isVoiceMode) {
            _voiceMessages.value = emptyList()
        } else {
            _textMessages.value = emptyList()
        }
    }

    fun downloadLessonOffline(lesson: CurriculumLesson) {
        viewModelScope.launch {
            dao.upsertOfflineLesson(lesson.toOfflineEntity())
            _actionFeedback.value = "Saved '${lesson.title}' for offline learning"
        }
    }

    fun removeOfflineLesson(lessonId: String) {
        viewModelScope.launch {
            dao.deleteOfflineLesson(lessonId)
            _actionFeedback.value = "Removed offline download"
        }
    }

    fun recordLearningProgress(
        recordType: RecordType,
        subject: String,
        topic: String,
        score: Int,
        maxScore: Int = 100,
        durationSeconds: Int = 90
    ) {
        val student = activeStudent.value
        val studentId = student?.id?.ifBlank { "local_student" } ?: "local_student"
        val normalizedScore = score.coerceIn(0, 100)
        val xpEarned = (normalizedScore / 5).coerceAtLeast(10).toLong()

        viewModelScope.launch {
            dao.insertCachedProgress(
                CachedProgressEntity(
                    cacheKey = UUID.randomUUID().toString(),
                    studentId = studentId,
                    recordType = recordType.name,
                    subject = subject,
                    topic = topic,
                    score = normalizedScore,
                    maxScore = maxScore,
                    syncedToCloud = isOnline.value
                )
            )
            if (student != null && student.id.isNotBlank()) {
                val mastery = when {
                    normalizedScore >= 80 -> MasteryLevel.MASTERED.name
                    normalizedScore >= 50 -> MasteryLevel.PRACTICING.name
                    else -> MasteryLevel.EXPLORING.name
                }
                firestoreRepo.recordLearningActivity(
                    LearningRecord(
                        userId = currentUserId,
                        studentId = student.id,
                        recordType = recordType.name,
                        subject = subject,
                        topic = topic,
                        score = normalizedScore.toLong(),
                        maxScore = maxScore.toLong(),
                        durationSeconds = durationSeconds.toLong(),
                        masteryLevel = mastery
                    )
                )
                firestoreRepo.awardStudentProgress(student.id, xpDelta = xpEarned, lessonIncrement = 1L)
            }
            _actionFeedback.value = "Great job! +$xpEarned XP recorded for $topic"
        }
    }

    fun adaptiveDifficulty(): LearningLevel {
        val student = activeStudent.value
        val records = (learningRecordsState.value as? UiState.Success)?.data.orEmpty()
            .filter { student == null || it.studentId == student.id }
        return QuizAndChallengeEngine.adaptDifficulty(records, student?.levelEnum() ?: LearningLevel.INTERMEDIATE)
    }

    fun verifyParentPin(enteredPin: String): Boolean {
        val account = (parentAccountState.value as? UiState.Success)?.data ?: return true
        if (account.parentPinHash.isBlank()) {
            _parentUnlocked.value = true
            return true
        }
        val ok = FirestoreRepository.hashPin(enteredPin) == account.parentPinHash
        if (ok) _parentUnlocked.value = true
        return ok
    }

    fun lockParentDashboard() {
        _parentUnlocked.value = false
    }

    fun updateParentControls(
        dailyLimitMinutes: Long? = null,
        micEnabled: Boolean? = null,
        cameraEnabled: Boolean? = null,
        voicePlaybackEnabled: Boolean? = null,
        floatingAssistantEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            firestoreRepo.updateParentSettings(
                dailyLearningLimitMinutes = dailyLimitMinutes,
                micEnabled = micEnabled,
                cameraEnabled = cameraEnabled,
                voicePlaybackEnabled = voicePlaybackEnabled,
                floatingAssistantEnabled = floatingAssistantEnabled
            ).onFailure {
                _actionFeedback.value = it.localizedMessage ?: "Failed to update settings"
            }
        }
    }

    fun deleteChildProfile(studentId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteStudentProfile(studentId)
                .onSuccess { _actionFeedback.value = "Student profile removed." }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun deleteLearningHistory(studentId: String? = null) {
        viewModelScope.launch {
            firestoreRepo.deleteAllStudentHistory(studentId)
                .onSuccess {
                    if (!studentId.isNullOrBlank()) dao.clearStudentCache(studentId)
                    _actionFeedback.value = "Learning & conversation history deleted."
                }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun deleteAllCloudAndLocalData(onDone: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            dao.clearAllLessons()
            val res = firestoreRepo.deleteAllUserData()
            _isSaving.value = false
            res.onSuccess {
                _actionFeedback.value = "All cloud & local data deleted."
                onDone()
            }.onFailure {
                _actionFeedback.value = it.localizedMessage ?: "Could not delete all data"
            }
        }
    }

    fun updateThemeMode(darkOverride: Boolean?) {
        viewModelScope.launch { prefs.setThemeMode(darkOverride) }
    }

    fun updateTtsRate(rate: Float) {
        viewModelScope.launch {
            prefs.setTtsSpeechRate(rate)
            voiceController.setSpeechRate(rate)
        }
    }

    fun updateBackendUrl(url: String) {
        viewModelScope.launch {
            prefs.setAiBackendBaseUrl(url)
            _actionFeedback.value = if (url.isBlank()) "Switched to Verified Curriculum Demo Mode" else "AI Server URL updated"
        }
    }

    fun updateTanglishDetect(enabled: Boolean) {
        viewModelScope.launch { prefs.setTanglishAutoDetect(enabled) }
    }

    override fun onCleared() {
        super.onCleared()
        voiceController.release()
        networkMonitor.unregister()
    }

    private companion object {
        const val TAG = "EduMitraVM"
    }
}
