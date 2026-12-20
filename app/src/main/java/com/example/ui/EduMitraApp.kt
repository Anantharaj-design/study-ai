package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.AppPreferencesDataStore
import com.example.data.local.AppPreferencesState
import com.example.data.local.EduMitraDatabase
import com.example.data.remote.FirestoreRepository
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.signOut
import com.example.domain.ai.TutorIntent
import com.example.domain.voice.NetworkConnectivityMonitor
import com.example.domain.voice.VoiceTeacherController
import com.example.model.ExplanationDepth
import com.example.model.RecordType
import com.example.model.StudentProfile
import com.example.ui.components.FloatingMitraAssistantPill
import com.example.ui.screens.AiTextAssistantScreen
import com.example.ui.screens.AiVoiceTeacherScreen
import com.example.ui.screens.GradeBoardSelectionScreen
import com.example.ui.screens.HomeworkScannerScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.LearningProgressScreen
import com.example.ui.screens.ParentConsentScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.PhonicsAcademyScreen
import com.example.ui.screens.QuizCentreScreen
import com.example.ui.screens.SettingsPrivacyScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentHomeDashboardScreen
import com.example.ui.screens.StudentRegistrationScreen
import com.example.ui.screens.SubjectLearningScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.EduMitraTheme
import com.example.ui.viewmodel.EduMitraViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object EduRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val PARENT_CONSENT = "parent_consent"
    const val STUDENT_REGISTRATION = "student_registration"
    const val GRADE_BOARD = "grade_board"
    const val LANGUAGE_SELECT = "language_select"
    const val HOME = "home"
    const val VOICE_TEACHER = "voice_teacher"
    const val TEXT_ASSISTANT = "text_assistant"
    const val PHONICS_ACADEMY = "phonics_academy"
    const val SUBJECT_LEARNING = "subject_learning"
    const val HOMEWORK_SCANNER = "homework_scanner"
    const val QUIZ_CENTRE = "quiz_centre"
    const val LEARNING_PROGRESS = "learning_progress"
    const val PARENT_DASHBOARD = "parent_dashboard"
    const val SETTINGS_PRIVACY = "settings_privacy"
}

@Composable
fun EduMitraApp() {
    val context = LocalContext.current
    val prefsStore = remember { AppPreferencesDataStore(context) }
    val prefs by prefsStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = AppPreferencesState())
    val darkTheme = prefs.darkThemeOverride ?: isSystemInDarkTheme()

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    val credentialManager = remember { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    EduMitraTheme(darkTheme = darkTheme) {
        if (showSplash) {
            SplashScreen(onSplashFinished = { showSplash = false })
        } else {
            val user = currentUser
            if (user == null) {
                WelcomeScreen(
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            } else {
                val uid = user.uid
                key(uid) {
                    val viewModel: EduMitraViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                val repo = FirestoreRepository(db, Firebase.auth)
                                val dao = EduMitraDatabase.getInstance(app).eduMitraDao()
                                val prefsData = AppPreferencesDataStore(app)
                                val voiceCtrl = VoiceTeacherController(app)
                                val netMon = NetworkConnectivityMonitor(app)
                                EduMitraViewModel(
                                    firestoreRepo = repo,
                                    dao = dao,
                                    prefs = prefsData,
                                    voiceController = voiceCtrl,
                                    networkMonitor = netMon,
                                    currentUserId = uid,
                                    userEmail = user.email.orEmpty(),
                                    userDisplayName = user.displayName.orEmpty()
                                )
                            }
                        }
                    )
                    AuthenticatedEduMitraHost(
                        viewModel = viewModel,
                        onSignOutRequested = {
                            signOut(credentialManager, scope) {
                                currentUser = null
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedEduMitraHost(
    viewModel: EduMitraViewModel,
    onSignOutRequested: () -> Unit
) {
    val parentState by viewModel.parentAccountState.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val recordsState by viewModel.learningRecordsState.collectAsStateWithLifecycle()
    val offlineLessons by viewModel.offlineLessons.collectAsStateWithLifecycle()
    val activeStudent by viewModel.activeStudent.collectAsStateWithLifecycle()
    val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val onboardingDraft by viewModel.onboardingDraft.collectAsStateWithLifecycle()
    val voiceMessages by viewModel.voiceMessages.collectAsStateWithLifecycle()
    val textMessages by viewModel.textMessages.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val isTutorThinking by viewModel.isTutorThinking.collectAsStateWithLifecycle()
    val isListening by viewModel.voiceController.isListening.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceController.isSpeaking.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.voiceController.partialTranscript.collectAsStateWithLifecycle()
    val voiceError by viewModel.voiceController.voiceError.collectAsStateWithLifecycle()
    val parentUnlocked by viewModel.parentUnlocked.collectAsStateWithLifecycle()
    val feedback by viewModel.actionFeedback.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionFeedback()
        }
    }

    val isLiveBackend = isOnline && prefs.aiBackendBaseUrl.startsWith("https://")

    when {
        parentState is UiState.Loading || studentsState is UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize().systemBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text("Loading your EduMitra AI learning space...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        parentState is UiState.Error || studentsState is UiState.Error -> {
            val errMsg = (parentState as? UiState.Error)?.message ?: (studentsState as? UiState.Error)?.message ?: "Unable to connect to Firestore"
            Box(
                modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Could not load account data", style = MaterialTheme.typography.headlineSmall)
                    Text(errMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onSignOutRequested) {
                        Text("Sign Out & Retry")
                    }
                }
            }
        }
        else -> {
            val parentAccount = (parentState as UiState.Success).data
            val students = (studentsState as UiState.Success).data
            val records = (recordsState as? UiState.Success)?.data.orEmpty()

            if (parentAccount == null || !parentAccount.consentGranted) {
                ParentConsentScreen(
                    defaultParentName = viewModel.userDisplayName,
                    parentEmail = viewModel.userEmail,
                    isSaving = isSaving,
                    onConfirmConsent = { name, pin, limit, mic, cam, voice, floating ->
                        viewModel.saveParentalConsent(
                            parentName = name,
                            pinCode = pin,
                            dailyLimitMinutes = limit,
                            micEnabled = mic,
                            cameraEnabled = cam,
                            voicePlaybackEnabled = voice,
                            floatingAssistantEnabled = floating,
                            onComplete = {}
                        )
                    }
                )
            } else if (students.isEmpty()) {
                val onboardingNav = rememberNavController()
                NavHost(navController = onboardingNav, startDestination = EduRoutes.STUDENT_REGISTRATION) {
                    composable(EduRoutes.STUDENT_REGISTRATION) {
                        StudentRegistrationScreen(
                            draft = onboardingDraft,
                            onUpdateDraft = viewModel::updateOnboardingDraft,
                            onNext = { onboardingNav.navigate(EduRoutes.GRADE_BOARD) }
                        )
                    }
                    composable(EduRoutes.GRADE_BOARD) {
                        GradeBoardSelectionScreen(
                            draft = onboardingDraft,
                            onUpdateDraft = viewModel::updateOnboardingDraft,
                            onNext = { onboardingNav.navigate(EduRoutes.LANGUAGE_SELECT) },
                            onBack = { onboardingNav.popBackStack() }
                        )
                    }
                    composable(EduRoutes.LANGUAGE_SELECT) {
                        LanguageSelectionScreen(
                            selectedLanguage = onboardingDraft.preferredLanguage,
                            isSaving = isSaving,
                            onSelectLanguage = { lang -> viewModel.updateOnboardingDraft { it.copy(preferredLanguage = lang) } },
                            onTestVoice = { lang -> viewModel.voiceController.speak(lang.sampleGreeting, lang) },
                            onFinish = { viewModel.saveOnboardingStudent {} },
                            onBack = { onboardingNav.popBackStack() }
                        )
                    }
                }
            } else {
                val student = activeStudent ?: students.first()
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: EduRoutes.HOME

                val bottomRoutes = listOf(
                    EduRoutes.HOME,
                    EduRoutes.VOICE_TEACHER,
                    EduRoutes.SUBJECT_LEARNING,
                    EduRoutes.LEARNING_PROGRESS
                )

                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (currentRoute in bottomRoutes) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == EduRoutes.HOME,
                                    onClick = {
                                        navController.navigate(EduRoutes.HOME) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == EduRoutes.VOICE_TEACHER,
                                    onClick = {
                                        navController.navigate(EduRoutes.VOICE_TEACHER) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Mic, contentDescription = "Voice AI") },
                                    label = { Text("Voice AI") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == EduRoutes.SUBJECT_LEARNING,
                                    onClick = {
                                        navController.navigate(EduRoutes.SUBJECT_LEARNING) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Subjects") },
                                    label = { Text("Subjects") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == EduRoutes.LEARNING_PROGRESS,
                                    onClick = {
                                        navController.navigate(EduRoutes.LEARNING_PROGRESS) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Progress") },
                                    label = { Text("Progress") }
                                )
                            }
                        }
                    },
                    floatingActionButton = {
                        if (currentRoute == EduRoutes.HOME && parentAccount.floatingAssistantEnabled) {
                            FloatingMitraAssistantPill(
                                onClick = { navController.navigate(EduRoutes.VOICE_TEACHER) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        NavHost(navController = navController, startDestination = EduRoutes.HOME) {
                            composable(EduRoutes.HOME) {
                                StudentHomeDashboardScreen(
                                    student = student,
                                    parentAccount = parentAccount,
                                    activeLanguage = activeLanguage,
                                    isOnline = isOnline,
                                    isLiveBackend = isLiveBackend,
                                    onOpenVoiceTeacher = { navController.navigate(EduRoutes.VOICE_TEACHER) },
                                    onOpenTextAssistant = { navController.navigate(EduRoutes.TEXT_ASSISTANT) },
                                    onOpenPhonicsAcademy = { navController.navigate(EduRoutes.PHONICS_ACADEMY) },
                                    onOpenSubjects = { navController.navigate(EduRoutes.SUBJECT_LEARNING) },
                                    onOpenHomeworkScanner = { navController.navigate(EduRoutes.HOMEWORK_SCANNER) },
                                    onOpenQuizCentre = { navController.navigate(EduRoutes.QUIZ_CENTRE) },
                                    onOpenProgress = { navController.navigate(EduRoutes.LEARNING_PROGRESS) },
                                    onOpenLanguageSelect = { navController.navigate(EduRoutes.LANGUAGE_SELECT) },
                                    onOpenGradeBoard = { navController.navigate(EduRoutes.GRADE_BOARD) },
                                    onOpenParentDashboard = { navController.navigate(EduRoutes.PARENT_DASHBOARD) },
                                    onOpenSettings = { navController.navigate(EduRoutes.SETTINGS_PRIVACY) }
                                )
                            }

                            composable(EduRoutes.VOICE_TEACHER) {
                                AiVoiceTeacherScreen(
                                    messages = voiceMessages,
                                    activeLanguage = activeLanguage,
                                    isOnline = isOnline,
                                    isLiveBackend = isLiveBackend,
                                    isThinking = isTutorThinking,
                                    isListening = isListening,
                                    isSpeaking = isSpeaking,
                                    partialTranscript = partialTranscript,
                                    voiceError = voiceError,
                                    micAllowedByParent = parentAccount.micEnabled,
                                    voiceController = viewModel.voiceController,
                                    onSelectLanguage = viewModel::setActiveLanguage,
                                    onSendQuery = { q ->
                                        viewModel.sendTutorPrompt(q, isVoiceMode = true)
                                    },
                                    onReplayLast = viewModel::replayLastAnswer,
                                    onRestart = { viewModel.restartConversation(isVoiceMode = true) },
                                    onToggleMuteMic = { /* handled locally + parent settings */ },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(EduRoutes.TEXT_ASSISTANT) {
                                AiTextAssistantScreen(
                                    messages = textMessages,
                                    activeLanguage = activeLanguage,
                                    isOnline = isOnline,
                                    isLiveBackend = isLiveBackend,
                                    isThinking = isTutorThinking,
                                    onSelectLanguage = viewModel::setActiveLanguage,
                                    onSendPrompt = { q, depth, intent ->
                                        viewModel.sendTutorPrompt(q, isVoiceMode = false, depth = depth, intent = intent)
                                    },
                                    onSpeakMessage = viewModel::speakMessage,
                                    onStopSpeaking = { viewModel.voiceController.stopSpeaking() },
                                    onRestart = { viewModel.restartConversation(isVoiceMode = false) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(EduRoutes.PHONICS_ACADEMY) {
                                PhonicsAcademyScreen(
                                    voiceController = viewModel.voiceController,
                                    isListening = isListening,
                                    micAllowedByParent = parentAccount.micEnabled,
                                    onRecordPhonicsProgress = { topic, score ->
                                        viewModel.recordLearningProgress(RecordType.PHONICS, "Phonics", topic, score)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(EduRoutes.SUBJECT_LEARNING) {
                                SubjectLearningScreen(
                                    student = student,
                                    offlineLessons = offlineLessons,
                                    onDownloadLesson = viewModel::downloadLessonOffline,
                                    onRemoveOfflineLesson = viewModel::removeOfflineLesson,
                                    onCompleteLesson = { lesson ->
                                        viewModel.recordLearningProgress(
                                            recordType = RecordType.SUBJECT_LESSON,
                                            subject = lesson.subject,
                                            topic = lesson.title,
                                            score = 100
                                        )
                                    },
                                    onSpeakText = viewModel::speakMessage
                                )
                            }

                            composable(EduRoutes.HOMEWORK_SCANNER) {
                                HomeworkScannerScreen(
                                    cameraAllowedByParent = parentAccount.cameraEnabled,
                                    onCheckWithTutor = { q, attempt, hints ->
                                        viewModel.sendTutorPrompt(
                                            query = q,
                                            isVoiceMode = false,
                                            depth = ExplanationDepth.STEP_BY_STEP,
                                            intent = if (hints) TutorIntent.HINTS_FIRST else TutorIntent.CHECK_ANSWER,
                                            studentAttempt = attempt
                                        )
                                        navController.navigate(EduRoutes.TEXT_ASSISTANT)
                                    },
                                    onRecordHomeworkPractice = { topic ->
                                        viewModel.recordLearningProgress(RecordType.HOMEWORK, "Homework", topic, 90)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(EduRoutes.QUIZ_CENTRE) {
                                QuizCentreScreen(
                                    gradeBand = student.gradeBandEnum(),
                                    adaptiveLevel = viewModel.adaptiveDifficulty(),
                                    onQuizCompleted = { subj, topic, pct ->
                                        viewModel.recordLearningProgress(RecordType.QUIZ, subj, topic, pct)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(EduRoutes.LEARNING_PROGRESS) {
                                LearningProgressScreen(
                                    student = student,
                                    records = records,
                                    offlineCount = offlineLessons.size
                                )
                            }

                            composable(EduRoutes.GRADE_BOARD) {
                                var draft by remember(student.id) {
                                    mutableStateOf(
                                        onboardingDraft.copy(
                                            studentName = student.studentName,
                                            gradeBand = student.gradeBandEnum(),
                                            gradeLabel = student.gradeLabel,
                                            board = student.boardEnum(),
                                            preferredLanguage = student.languageEnum()
                                        )
                                    )
                                }
                                GradeBoardSelectionScreen(
                                    draft = draft,
                                    onUpdateDraft = { transform -> draft = transform(draft) },
                                    onNext = {
                                        viewModel.updateStudentGradeBoardLanguage(
                                            gradeBand = draft.gradeBand,
                                            gradeLabel = draft.gradeLabel,
                                            board = draft.board,
                                            language = draft.preferredLanguage
                                        )
                                        navController.popBackStack()
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(EduRoutes.LANGUAGE_SELECT) {
                                LanguageSelectionScreen(
                                    selectedLanguage = activeLanguage,
                                    isSaving = isSaving,
                                    onSelectLanguage = { lang ->
                                        viewModel.setActiveLanguage(lang)
                                        viewModel.updateStudentGradeBoardLanguage(
                                            gradeBand = student.gradeBandEnum(),
                                            gradeLabel = student.gradeLabel,
                                            board = student.boardEnum(),
                                            language = lang
                                        )
                                    },
                                    onTestVoice = { lang -> viewModel.voiceController.speak(lang.sampleGreeting, lang) },
                                    onFinish = { navController.popBackStack() },
                                    onBack = { navController.popBackStack() },
                                    finishButtonLabel = "Save Language"
                                )
                            }

                            composable(EduRoutes.PARENT_DASHBOARD) {
                                ParentDashboardScreen(
                                    parentAccount = parentAccount,
                                    students = students,
                                    activeStudentId = student.id,
                                    records = records,
                                    isUnlocked = parentUnlocked,
                                    onVerifyPin = viewModel::verifyParentPin,
                                    onLock = viewModel::lockParentDashboard,
                                    onSwitchStudent = viewModel::switchActiveStudent,
                                    onAddChild = viewModel::addChildProfile,
                                    onDeleteChild = viewModel::deleteChildProfile,
                                    onUpdateControls = viewModel::updateParentControls,
                                    onDeleteHistory = { viewModel.deleteLearningHistory(student.id) },
                                    onDeleteAllDataAndSignOut = {
                                        viewModel.deleteAllCloudAndLocalData { onSignOutRequested() }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(EduRoutes.SETTINGS_PRIVACY) {
                                SettingsPrivacyScreen(
                                    prefs = prefs,
                                    isOnline = isOnline,
                                    offlineLessonCount = offlineLessons.size,
                                    onSetThemeMode = viewModel::updateThemeMode,
                                    onSetTtsRate = viewModel::updateTtsRate,
                                    onSetTanglishDetect = viewModel::updateTanglishDetect,
                                    onSaveBackendUrl = viewModel::updateBackendUrl,
                                    onSignOut = onSignOutRequested,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
