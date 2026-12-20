package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.remote.onGoogleSignInClicked
import com.example.model.AppLanguage
import com.example.model.EducationBoard
import com.example.model.GradeBand
import com.example.model.LearningLevel
import com.example.ui.components.EduTopBar
import com.example.ui.components.MascotAvatar
import com.example.ui.viewmodel.OnboardingDraft

@Composable
fun WelcomeScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(20.dp)
            .testTag("welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_learning_1797587223631),
                contentDescription = "EduMitra AI learning illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(20.dp))
            MascotAvatar(sizeDp = 76)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Welcome to EduMitra AI",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "A safe, multilingual AI learning companion for LKG to Grade 12 across Tamil, English, Hindi, Telugu, Malayalam, and Kannada.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SafetyFeatureRow("Child-Safe by Design", "No targeted ads, no secret recording, and strict parental consent.")
                    SafetyFeatureRow("Phonics to Grade 12", "Step-by-step math, science, homework hints, and adaptive quizzes.")
                    SafetyFeatureRow("Tamil, Tanglish & Multilingual", "Speak naturally or switch languages mid-lesson.")
                }
            }

            Spacer(Modifier.height(20.dp))

            errorMessage?.let { msg ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            errorMessage = "Sign-in was cancelled. Please select a parent Google account to continue."
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Signing in...")
                } else {
                    Icon(Icons.Default.Security, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("Parent Sign in with Google", style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Parent Google Sign-In protects student records and enables verifiable parental consent.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SafetyFeatureRow(title: String, detail: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ParentConsentScreen(
    defaultParentName: String,
    parentEmail: String,
    isSaving: Boolean,
    onConfirmConsent: (
        parentName: String,
        pinCode: String,
        dailyLimit: Long,
        micEnabled: Boolean,
        cameraEnabled: Boolean,
        voicePlaybackEnabled: Boolean,
        floatingAssistantEnabled: Boolean
    ) -> Unit
) {
    var parentName by remember(defaultParentName) { mutableStateOf(defaultParentName.ifBlank { "Parent" }) }
    var pinCode by remember { mutableStateOf("1234") }
    var dailyLimit by remember { mutableFloatStateOf(60f) }
    var micEnabled by remember { mutableStateOf(true) }
    var cameraEnabled by remember { mutableStateOf(true) }
    var voicePlayback by remember { mutableStateOf(true) }
    var floatingAssistant by remember { mutableStateOf(false) }
    var consentChecked by remember { mutableStateOf(true) }

    Scaffold(
        topBar = { EduTopBar(title = "Parent Consent & Setup") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("parent_consent_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.width(8.dp))
                            Text("Verifiable Parental Consent", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text(
                            text = "Signed in as: ${parentEmail.ifBlank { "Verified Google Account" }}. EduMitra AI stores only permitted learning records, shows no ads, and operates in Curriculum Demo Mode until you configure a verified child-safe AI server.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Parent / Guardian Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("parent_name_input")
                )

                OutlinedTextField(
                    value = pinCode,
                    onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) pinCode = it },
                    label = { Text("Parent Gate PIN (4-6 digits)") },
                    supportingText = { Text("Protects Parent Dashboard & privacy controls from accidental taps") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("parent_pin_input")
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Daily Learning Time Goal: ${dailyLimit.toInt()} mins", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = dailyLimit,
                            onValueChange = { dailyLimit = it },
                            valueRange = 15f..180f,
                            steps = 10
                        )
                        ConsentToggleRow("Allow Microphone for Voice Teacher", "Only active when tapped with runtime permission", micEnabled) { micEnabled = it }
                        ConsentToggleRow("Allow Camera for Homework Scanner", "Used only when scanning textbook pages", cameraEnabled) { cameraEnabled = it }
                        ConsentToggleRow("Spoken Answers (Text-to-Speech)", "Read explanations aloud naturally", voicePlayback) { voicePlayback = it }
                        ConsentToggleRow("Visible Floating Mitra Button", "Permission-based quick access on student home", floatingAssistant) { floatingAssistant = it }
                    }
                }

                Surface(
                    onClick = { consentChecked = !consentChecked },
                    shape = RoundedCornerShape(16.dp),
                    color = if (consentChecked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().testTag("consent_checkbox_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Consent agreement",
                            tint = if (consentChecked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "I confirm I am the parent or legal guardian and consent to creating a child learning profile.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Button(
                    onClick = {
                        onConfirmConsent(
                            parentName,
                            pinCode.ifBlank { "1234" },
                            dailyLimit.toLong(),
                            micEnabled,
                            cameraEnabled,
                            voicePlayback,
                            floatingAssistant
                        )
                    },
                    enabled = consentChecked && pinCode.length >= 4 && !isSaving,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("confirm_consent_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("Grant Consent & Continue", style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ConsentToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentRegistrationScreen(
    draft: OnboardingDraft,
    onUpdateDraft: ((OnboardingDraft) -> OnboardingDraft) -> Unit,
    onNext: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val allSubjectChoices = listOf(
        "Mathematics", "Science", "English", "Tamil", "Phonics",
        "Physics", "Chemistry", "Biology", "Coding", "Social Studies", "Commerce"
    )

    Scaffold(
        topBar = { EduTopBar(title = "Student Registration", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("student_registration_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MascotAvatar(sizeDp = 56)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Who is learning today?", style = MaterialTheme.typography.headlineSmall)
                        Text("Personalize Mitra's tone, vocabulary, and subjects.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                OutlinedTextField(
                    value = draft.studentName,
                    onValueChange = { name -> onUpdateDraft { it.copy(studentName = name) } },
                    label = { Text("Student's First Name or Nickname") },
                    placeholder = { Text("e.g., Kavin, Ananya") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("student_name_input")
                )

                Text("Current Learning Level", style = MaterialTheme.typography.titleMedium)
                LearningLevel.entries.forEach { level ->
                    val selected = draft.learningLevel == level
                    Surface(
                        onClick = { onUpdateDraft { it.copy(learningLevel = level) } },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth().testTag("level_card_${level.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(level.title, style = MaterialTheme.typography.titleMedium)
                            Text(level.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Text("Subjects of Interest (pick up to 6)", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allSubjectChoices.forEach { subject ->
                        val active = subject in draft.subjects
                        FilterChip(
                            selected = active,
                            onClick = {
                                onUpdateDraft { current ->
                                    val updated = if (active) current.subjects - subject else (current.subjects + subject).take(6).toSet()
                                    current.copy(subjects = updated)
                                }
                            },
                            label = { Text(subject) }
                        )
                    }
                }

                Button(
                    onClick = onNext,
                    enabled = draft.studentName.trim().isNotBlank(),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("student_reg_next_button")
                ) {
                    Text("Next: Select Grade & Board", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradeBoardSelectionScreen(
    draft: OnboardingDraft,
    onUpdateDraft: ((OnboardingDraft) -> OnboardingDraft) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { EduTopBar(title = "Grade & Board", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("grade_board_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Select Grade Band", style = MaterialTheme.typography.titleLarge)
                GradeBand.entries.forEach { band ->
                    val selected = draft.gradeBand == band
                    Surface(
                        onClick = {
                            onUpdateDraft {
                                it.copy(
                                    gradeBand = band,
                                    gradeLabel = band.gradeOptions.first(),
                                    subjects = band.coreSubjects.take(4).toSet()
                                )
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth().testTag("grade_band_${band.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("${band.title} • ${band.subtitle}", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(band.teachingStyle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Text("Exact Grade", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    draft.gradeBand.gradeOptions.forEach { g ->
                        FilterChip(
                            selected = draft.gradeLabel == g,
                            onClick = { onUpdateDraft { it.copy(gradeLabel = g) } },
                            label = { Text(g) }
                        )
                    }
                }

                Text("School Board", style = MaterialTheme.typography.titleMedium)
                EducationBoard.entries.forEach { board ->
                    val selected = draft.board == board
                    Surface(
                        onClick = { onUpdateDraft { it.copy(board = board) } },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth().testTag("board_${board.name.lowercase()}")
                    ) {
                        Text(
                            text = board.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("grade_board_next_button")
                ) {
                    Text("Next: Choose Language", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun LanguageSelectionScreen(
    selectedLanguage: AppLanguage,
    isSaving: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onTestVoice: (AppLanguage) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    finishButtonLabel: String = "Start Learning with Mitra"
) {
    Scaffold(
        topBar = { EduTopBar(title = "Language Selection", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("language_selection_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Preferred Teaching Language", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Mitra automatically detects Tamil, English, Tanglish, Hindi, Telugu, Malayalam, and Kannada — and lets you switch anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AppLanguage.entries.forEach { lang ->
                    val isSelected = selectedLanguage == lang
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth().testTag("lang_card_${lang.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${lang.nativeName} (${lang.displayName})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(lang.sampleGreeting, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = { onTestVoice(lang) }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Hear ${lang.displayName} greeting", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hear")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onFinish,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("finish_language_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(finishButtonLabel, style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
