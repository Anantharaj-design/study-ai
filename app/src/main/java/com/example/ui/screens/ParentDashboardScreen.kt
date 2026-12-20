package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.EducationBoard
import com.example.model.GradeBand
import com.example.model.LearningRecord
import com.example.model.ParentAccount
import com.example.model.StudentProfile
import com.example.ui.components.EduTopBar
import java.text.DateFormat
import java.util.Date

@Composable
fun ParentDashboardScreen(
    parentAccount: ParentAccount?,
    students: List<StudentProfile>,
    activeStudentId: String,
    records: List<LearningRecord>,
    isUnlocked: Boolean,
    onVerifyPin: (String) -> Boolean,
    onLock: () -> Unit,
    onSwitchStudent: (StudentProfile) -> Unit,
    onAddChild: (String, GradeBand, String, EducationBoard, AppLanguage) -> Unit,
    onDeleteChild: (String) -> Unit,
    onUpdateControls: (dailyLimit: Long?, mic: Boolean?, camera: Boolean?, voicePlayback: Boolean?, floatingAssistant: Boolean?) -> Unit,
    onDeleteHistory: () -> Unit,
    onDeleteAllDataAndSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var pinAttempt by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showAddChildDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            EduTopBar(
                title = "Parent Dashboard",
                onBack = {
                    onLock()
                    onBack()
                }
            )
        }
    ) { padding ->
        if (!isUnlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .testTag("parent_pin_gate"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Enter Parent Gate PIN", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Signed in as ${parentAccount?.parentEmail.orEmpty().ifBlank { "Parent" }}. Enter your PIN to manage child profiles, consent, and privacy.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = pinAttempt,
                            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pinAttempt = it },
                            label = { Text("Parent PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("parent_gate_pin_input")
                        )
                        pinError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium) }
                        Button(
                            onClick = {
                                if (!onVerifyPin(pinAttempt)) {
                                    pinError = "Incorrect PIN. Please try again."
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("parent_unlock_button")
                        ) {
                            Text("Unlock Parent Dashboard")
                        }
                    }
                }
            }
            return@Scaffold
        }

        val dailyLimitInitial = (parentAccount?.dailyLearningLimitMinutes ?: 60L).toFloat()
        var sliderMinutes by remember(dailyLimitInitial) { mutableFloatStateOf(dailyLimitInitial) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("parent_dashboard_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Consent Status Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text("Verifiable Parental Consent Active", style = MaterialTheme.typography.titleMedium)
                        }
                        val dateText = parentAccount?.consentTimestampMillis?.takeIf { it > 0L }?.let {
                            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
                        } ?: "Confirmed"
                        Text("Account: ${parentAccount?.parentEmail.orEmpty()} • Verified: $dateText", style = MaterialTheme.typography.bodyMedium)
                        Text("Ad-Free Child Protection: No targeted advertising or third-party behavioral tracking.", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Child Profile Management
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Child Profiles (${students.size})", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = { showAddChildDialog = true }, modifier = Modifier.testTag("add_child_button")) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Child")
                    }
                }
            }

            items(students, key = { it.id }) { child ->
                val isActive = child.id == activeStudentId
                val childRecordCount = records.count { it.studentId == child.id }
                Surface(
                    onClick = { onSwitchStudent(child) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${child.studentName}${if (isActive) " (Active)" else ""}", style = MaterialTheme.typography.titleMedium)
                            Text("${child.gradeLabel} • ${child.boardEnum().shortCode} • ${child.totalXp} XP • $childRecordCount records", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (students.size > 1) {
                            IconButton(onClick = { onDeleteChild(child.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove child profile", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            // Learning-Time & Hardware Privacy Controls
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Learning-Time & Privacy Controls", style = MaterialTheme.typography.titleLarge)
                        Text("Daily Learning Time Limit: ${sliderMinutes.toInt()} minutes", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = sliderMinutes,
                            onValueChange = { sliderMinutes = it },
                            onValueChangeFinished = { onUpdateControls(sliderMinutes.toLong(), null, null, null, null) },
                            valueRange = 15f..240f,
                            steps = 14
                        )
                        ParentSwitchRow("Microphone Access", "Allow student to speak in Voice Teacher & Phonics", parentAccount?.micEnabled == true) {
                            onUpdateControls(null, it, null, null, null)
                        }
                        ParentSwitchRow("Camera Homework Scanner", "Allow student to capture textbook pages", parentAccount?.cameraEnabled == true) {
                            onUpdateControls(null, null, it, null, null)
                        }
                        ParentSwitchRow("Voice Answer Playback", "Speak AI explanations automatically", parentAccount?.voicePlaybackEnabled != false) {
                            onUpdateControls(null, null, null, it, null)
                        }
                        ParentSwitchRow("Floating Ask-Mitra Pill", "Show visible floating assistant button on dashboard", parentAccount?.floatingAssistantEnabled == true) {
                            onUpdateControls(null, null, null, null, it)
                        }
                    }
                }
            }

            // Data Deletion & Account Management
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Data Deletion & Account Control", style = MaterialTheme.typography.titleLarge)
                        OutlinedButton(
                            onClick = onDeleteHistory,
                            modifier = Modifier.fillMaxWidth().testTag("delete_history_button")
                        ) {
                            Text("Delete Learning & Conversation History")
                        }
                        Button(
                            onClick = { showDeleteAllDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth().testTag("delete_all_data_button")
                        ) {
                            Text("Delete All Cloud Data & Sign Out")
                        }
                    }
                }
            }
        }
    }

    if (showAddChildDialog) {
        var childName by remember { mutableStateOf("") }
        var band by remember { mutableStateOf(GradeBand.GRADE_3_5) }
        AlertDialog(
            onDismissRequest = { showAddChildDialog = false },
            title = { Text("Add Child Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = childName,
                        onValueChange = { childName = it },
                        label = { Text("Child Name") },
                        singleLine = true
                    )
                    Text("Grade Band", style = MaterialTheme.typography.labelLarge)
                    GradeBand.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { b ->
                                FilterChip(
                                    selected = band == b,
                                    onClick = { band = b },
                                    label = { Text(b.title) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (childName.isNotBlank()) {
                            onAddChild(childName, band, band.gradeOptions.first(), EducationBoard.TN_STATE_BOARD, AppLanguage.ENGLISH)
                            showAddChildDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddChildDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Delete All Data?") },
            text = { Text("This permanently deletes all student profiles, learning progress, tutor messages, and offline lessons, then signs you out.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteAllDialog = false
                        onDeleteAllDataAndSignOut()
                    }
                ) { Text("Delete Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ParentSwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
