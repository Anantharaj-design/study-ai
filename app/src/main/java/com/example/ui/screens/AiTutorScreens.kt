package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.ai.TutorIntent
import com.example.domain.voice.VoiceTeacherController
import com.example.model.AppLanguage
import com.example.model.ExplanationDepth
import com.example.model.MessageRole
import com.example.ui.components.DemoModeAndNetworkBanner
import com.example.ui.components.EduTopBar
import com.example.ui.components.MascotAvatar
import com.example.ui.viewmodel.LocalTutorMessage

@Composable
fun AiVoiceTeacherScreen(
    messages: List<LocalTutorMessage>,
    activeLanguage: AppLanguage,
    isOnline: Boolean,
    isLiveBackend: Boolean,
    isThinking: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    voiceError: String?,
    micAllowedByParent: Boolean,
    voiceController: VoiceTeacherController,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSendQuery: (String) -> Unit,
    onReplayLast: () -> Unit,
    onRestart: () -> Unit,
    onToggleMuteMic: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var textInput by remember { mutableStateOf("") }
    var micMutedLocally by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceController.startListening(activeLanguage) { spoken ->
                onSendQuery(spoken)
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "voice_orb")
    val orbPulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    Scaffold(
        topBar = {
            EduTopBar(
                title = "AI Voice Teacher",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onRestart, modifier = Modifier.testTag("voice_restart_button")) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart conversation")
                    }
                    IconButton(
                        onClick = {
                            micMutedLocally = !micMutedLocally
                            if (micMutedLocally) voiceController.stopListening()
                            onToggleMuteMic(!micMutedLocally)
                        },
                        modifier = Modifier.testTag("voice_mute_button")
                    ) {
                        Icon(
                            imageVector = if (micMutedLocally || !micAllowedByParent) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Mute or unmute microphone"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .testTag("ai_voice_teacher_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DemoModeAndNetworkBanner(isOnline = isOnline, isLiveBackend = isLiveBackend)
            Spacer(Modifier.height(8.dp))

            // Language Switcher Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = activeLanguage == lang,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(lang.nativeName) }
                    )
                }
            }

            // Gemini Live-style Audio Orb Visualizer
            val orbPrimary = MaterialTheme.colorScheme.primary
            val orbSecondary = MaterialTheme.colorScheme.secondary
            val orbTertiary = MaterialTheme.colorScheme.tertiary
            Box(
                modifier = Modifier
                    .size(138.dp)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val baseR = size.minDimension / 2.6f
                    val scale = if (isListening || isSpeaking) orbPulse else 1.0f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                (if (isListening) orbSecondary else if (isSpeaking) orbTertiary else orbPrimary).copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        ),
                        radius = baseR * 1.35f * scale
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            listOf(
                                if (isListening) orbSecondary else orbPrimary,
                                if (isSpeaking) orbTertiary else orbSecondary
                            )
                        ),
                        radius = baseR * 0.88f
                    )
                }
                MascotAvatar(sizeDp = 64)
            }

            Text(
                text = when {
                    isListening -> "Listening in ${activeLanguage.displayName}..."
                    isSpeaking -> "Mitra is speaking..."
                    isThinking -> "Mitra is thinking..."
                    micMutedLocally || !micAllowedByParent -> "Microphone muted (Parent / Privacy control)"
                    else -> "Tap the mic and ask in Tamil, Tanglish, or English"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (partialTranscript.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(top = 6.dp).fillMaxWidth().widthIn(max = 560.dp)
                ) {
                    Text(
                        text = "Heard: \"$partialTranscript\"",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            voiceError?.let { err ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(top = 6.dp).fillMaxWidth().widthIn(max = 560.dp)
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Quick Multilingual Sample Prompts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onSendQuery("அம்மா, photosynthesis என்றால் என்ன?") },
                    label = { Text("அம்மா, photosynthesis என்றால் என்ன?") }
                )
                AssistChip(
                    onClick = { onSendQuery("Explain it in English.") },
                    label = { Text("Explain it in English.") }
                )
                AssistChip(
                    onClick = { onSendQuery("2x + 4 = 12") },
                    label = { Text("Solve 2x + 4 = 12") }
                )
            }

            // Conversation History
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Try tapping a sample question above, speaking into the microphone, or typing below. Mitra automatically detects Tamil, Tanglish, English, Hindi, Telugu, Malayalam, and Kannada.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                items(messages, key = { it.id }) { msg ->
                    TutorMessageBubble(
                        msg = msg,
                        onSpeak = { voiceController.speak(msg.content, msg.language) }
                    )
                }
            }

            // Voice Controls (Stop Speaking / Big Mic / Replay)
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { voiceController.stopSpeaking() },
                    enabled = isSpeaking,
                    modifier = Modifier.testTag("stop_speaking_button")
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop speaking", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stop")
                }

                Button(
                    onClick = {
                        if (!micAllowedByParent || micMutedLocally) return@Button
                        if (isListening) {
                            voiceController.stopListening()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                voiceController.startListening(activeLanguage) { spoken ->
                                    onSendQuery(spoken)
                                }
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    enabled = micAllowedByParent && !micMutedLocally,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.size(72.dp).testTag("voice_big_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.GraphicEq else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Tap to speak",
                        modifier = Modifier.size(32.dp)
                    )
                }

                OutlinedButton(
                    onClick = onReplayLast,
                    modifier = Modifier.testTag("replay_answer_button")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = "Replay answer", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Replay")
                }
            }

            // Text Fallback Input
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Or type your question...") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).testTag("voice_text_input")
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            onSendQuery(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier.size(48.dp).testTag("voice_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question")
                }
            }
        }
    }
}

@Composable
fun AiTextAssistantScreen(
    messages: List<LocalTutorMessage>,
    activeLanguage: AppLanguage,
    isOnline: Boolean,
    isLiveBackend: Boolean,
    isThinking: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSendPrompt: (String, ExplanationDepth, TutorIntent) -> Unit,
    onSpeakMessage: (String, AppLanguage) -> Unit,
    onStopSpeaking: () -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedDepth by remember { mutableStateOf(ExplanationDepth.STEP_BY_STEP) }

    Scaffold(
        topBar = {
            EduTopBar(
                title = "AI Text Teacher",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onStopSpeaking) {
                        Icon(Icons.Default.VolumeOff, contentDescription = "Stop speaking")
                    }
                    IconButton(onClick = onRestart) {
                        Icon(Icons.Default.Refresh, contentDescription = "Clear chat")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .testTag("ai_text_assistant_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DemoModeAndNetworkBanner(isOnline = isOnline, isLiveBackend = isLiveBackend)
            Spacer(Modifier.height(6.dp))

            // Depth & Language Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExplanationDepth.entries.forEach { depth ->
                    FilterChip(
                        selected = selectedDepth == depth,
                        onClick = { selectedDepth = depth },
                        label = { Text(depth.label) }
                    )
                }
                AppLanguage.entries.take(3).forEach { lang ->
                    FilterChip(
                        selected = activeLanguage == lang,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(lang.nativeName) }
                    )
                }
            }

            // Pedagogical Action Chips (Hints, Notes, Practice, Plan)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onSendPrompt(query.ifBlank { "2x + 4 = 12" }, selectedDepth, TutorIntent.HINTS_FIRST) },
                    label = { Text("Hint First") }
                )
                AssistChip(
                    onClick = { onSendPrompt(query.ifBlank { "Photosynthesis" }, selectedDepth, TutorIntent.REVISION_NOTES) },
                    label = { Text("Revision Notes") }
                )
                AssistChip(
                    onClick = { onSendPrompt(query.ifBlank { "Practice" }, selectedDepth, TutorIntent.PRACTICE_QUESTIONS) },
                    label = { Text("Practice Qs") }
                )
                AssistChip(
                    onClick = { onSendPrompt("Create my 3-day study plan", selectedDepth, TutorIntent.STUDY_PLAN) },
                    label = { Text("Study Plan") }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Ask Mitra Anything in Your Curriculum", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Try: 'Photosynthesis', 'Newton's Laws', 'Water Cycle', 'Thirukkural', 'Coding Loops', '1/2 + 1/3', or '2x + 4 = 12'.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                items(messages, key = { it.id }) { msg ->
                    TutorMessageBubble(
                        msg = msg,
                        onSpeak = { onSpeakMessage(msg.content, msg.language) }
                    )
                }
                if (isThinking) {
                    item {
                        Text(
                            "Mitra is preparing a clear explanation...",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Ask in Tamil, Tanglish, English, Hindi...") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).testTag("text_tutor_input")
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = {
                        if (query.isNotBlank()) {
                            onSendPrompt(query, selectedDepth, TutorIntent.EXPLAIN_CONCEPT)
                            query = ""
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(),
                    modifier = Modifier.size(48.dp).testTag("text_tutor_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send prompt")
                }
            }
        }
    }
}

@Composable
fun TutorMessageBubble(
    msg: LocalTutorMessage,
    onSpeak: () -> Unit
) {
    val isStudent = msg.role == MessageRole.STUDENT
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isStudent) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isStudent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isStudent) 20.dp else 6.dp,
                bottomEnd = if (isStudent) 6.dp else 20.dp
            ),
            modifier = Modifier.widthIn(max = 480.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!isStudent) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buildString {
                                append(msg.providerBadge)
                                if (msg.isCodeSwitched) append(" • Tanglish")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onSpeak) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Read answer aloud",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Text(
                    text = msg.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isStudent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
                msg.realWorldExample?.let { ex ->
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Real-world example: $ex",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                msg.followUpQuestion?.let { fq ->
                    Text(
                        text = "Think & Try: $fq",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
