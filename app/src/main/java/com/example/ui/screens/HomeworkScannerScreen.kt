package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.domain.ai.MathStepSolver
import com.example.ui.components.EduTopBar
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeworkScannerScreen(
    cameraAllowedByParent: Boolean,
    onCheckWithTutor: (question: String, studentAttempt: String, hintsOnly: Boolean) -> Unit,
    onRecordHomeworkPractice: (topic: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var questionText by remember { mutableStateOf("") }
    var studentAttempt by remember { mutableStateOf("") }
    var hintStage by remember { mutableIntStateOf(0) }
    var guidanceOutput by remember { mutableStateOf<String?>(null) }
    var statusNote by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            capturedUri = uri
            statusNote = "Textbook page selected! Confirm or edit the question text below so Mitra can guide you step-by-step."
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            capturedUri = pendingCameraUri
            statusNote = "Photo captured! Review or type the question below for hints-first guidance."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempScanUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            statusNote = "Camera permission denied. You can still pick a photo using the Photo Picker or type the question."
        }
    }

    Scaffold(
        topBar = { EduTopBar(title = "Homework & Camera Helper", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .testTag("homework_scanner_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 600.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Learn the Method First!", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Mitra gives hints before full solutions and checks your attempt so you master every step.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Camera & Photo Picker Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (!cameraAllowedByParent) {
                                statusNote = "Camera access is currently disabled in Parent Controls."
                                return@Button
                            }
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                val uri = createTempScanUri(context)
                                pendingCameraUri = uri
                                takePictureLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        enabled = cameraAllowedByParent,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).testTag("homework_camera_button")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Scan Page")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).testTag("homework_gallery_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                }

                statusNote?.let { note ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(note, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                }

                capturedUri?.let { uri ->
                    AsyncImage(
                        model = uri,
                        contentDescription = "Captured homework page preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Text("Quick Textbook Question Templates", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { questionText = "2x + 4 = 12"; hintStage = 0; guidanceOutput = null }, label = { Text("2x + 4 = 12") })
                    AssistChip(onClick = { questionText = "1/2 + 1/3"; hintStage = 0; guidanceOutput = null }, label = { Text("1/2 + 1/3") })
                    AssistChip(onClick = { questionText = "25% of 200"; hintStage = 0; guidanceOutput = null }, label = { Text("25% of 200") })
                    AssistChip(onClick = { questionText = "Photosynthesis diagram"; hintStage = 0; guidanceOutput = null }, label = { Text("Science Diagram: Leaf") })
                }

                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it; guidanceOutput = null; hintStage = 0 },
                    label = { Text("Homework / Textbook Question") },
                    placeholder = { Text("Type or paste printed/handwritten question...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("homework_question_input")
                )

                OutlinedTextField(
                    value = studentAttempt,
                    onValueChange = { studentAttempt = it },
                    label = { Text("Your Attempt (optional — Mitra checks it!)") },
                    placeholder = { Text("e.g., x = 4 or 5/6") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("homework_attempt_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            if (questionText.isBlank()) return@OutlinedButton
                            val math = MathStepSolver.trySolve(questionText)
                            if (math != null) {
                                hintStage = (hintStage + 1).coerceAtMost(math.hints.size)
                                guidanceOutput = math.hints.take(hintStage).joinToString("\n")
                            } else if (questionText.contains("diagram", ignoreCase = true) || questionText.contains("photosynthesis", ignoreCase = true)) {
                                guidanceOutput = "Diagram Hint: Identify the 3 main parts of a leaf cross-section — Stomata (air entry), Xylem (water pipe), and Chloroplasts (sunlight kitchen)."
                            } else {
                                guidanceOutput = "Hint: Break the question into Knowns (what is given) and Unknowns (what we need to find)."
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("homework_hint_button")
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Get Hint")
                    }

                    Button(
                        onClick = {
                            if (questionText.isBlank()) return@Button
                            val math = MathStepSolver.trySolve(questionText)
                            if (math != null) {
                                val attemptOk = studentAttempt.trim().isNotBlank() &&
                                    (studentAttempt.trim().equals(math.finalAnswer, true) ||
                                        studentAttempt.trim().equals(math.finalAnswer.replace("x =", "").trim(), true))
                                guidanceOutput = buildString {
                                    if (studentAttempt.isNotBlank()) {
                                        appendLine(if (attemptOk) "✓ Great work! Your attempt '$studentAttempt' is correct!" else "Let's review your attempt '$studentAttempt' step by step:")
                                        appendLine()
                                    }
                                    math.steps.forEachIndexed { idx, s -> appendLine("${idx + 1}. $s") }
                                }
                                onRecordHomeworkPractice("Homework: ${math.expression}")
                            } else if (questionText.contains("photosynthesis", ignoreCase = true) || questionText.contains("diagram", ignoreCase = true)) {
                                guidanceOutput = "Science Diagram Walkthrough:\n1. Roots absorb H₂O -> travels up Xylem.\n2. Stomata pores take in CO₂.\n3. Chlorophyll captures Sunlight to produce Glucose + O₂."
                                onRecordHomeworkPractice("Science Diagram")
                            } else {
                                onCheckWithTutor(questionText, studentAttempt, false)
                                guidanceOutput = "Sent to AI Text Teacher for guided explanation!"
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("homework_solve_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Check & Steps")
                    }
                }

                guidanceOutput?.let { out ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                                Spacer(Modifier.width(6.dp))
                                Text("Guided Solution", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(out, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun createTempScanUri(context: Context): Uri {
    val dir = File(context.cacheDir, "homework_scans").apply { mkdirs() }
    val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
