package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Downloading
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflineLessonEntity
import com.example.domain.curriculum.CurriculumEngine
import com.example.domain.curriculum.CurriculumLesson
import com.example.model.AppLanguage
import com.example.model.RecordType
import com.example.model.StudentProfile
import com.example.ui.components.EduTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectLearningScreen(
    student: StudentProfile,
    offlineLessons: List<OfflineLessonEntity>,
    onDownloadLesson: (CurriculumLesson) -> Unit,
    onRemoveOfflineLesson: (String) -> Unit,
    onCompleteLesson: (CurriculumLesson) -> Unit,
    onSpeakText: (String, AppLanguage) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val gradeBand = student.gradeBandEnum()
    val lessons = remember(gradeBand, student.board) {
        CurriculumEngine.lessonsFor(gradeBand, student.boardEnum())
    }
    var selectedSubject by remember { mutableStateOf("All") }
    val subjects = remember(lessons) { listOf("All") + lessons.map { it.subject }.distinct() }
    val filteredLessons = remember(lessons, selectedSubject) {
        if (selectedSubject == "All") lessons else lessons.filter { it.subject == selectedSubject }
    }
    val offlineIds = remember(offlineLessons) { offlineLessons.map { it.lessonId }.toSet() }

    Scaffold(
        topBar = { EduTopBar(title = "Subjects • ${student.gradeLabel}", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("subject_learning_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${student.boardEnum().displayName}", style = MaterialTheme.typography.titleMedium)
                        Text(gradeBand.teachingStyle, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjects.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj) }
                        )
                    }
                }
            }

            items(filteredLessons, key = { it.lessonId }) { lesson ->
                val isOffline = lesson.lessonId in offlineIds
                LessonCardItem(
                    lesson = lesson,
                    isOfflineSaved = isOffline,
                    onToggleOffline = {
                        if (isOffline) onRemoveOfflineLesson(lesson.lessonId) else onDownloadLesson(lesson)
                    },
                    onComplete = { onCompleteLesson(lesson) },
                    onSpeak = { text -> onSpeakText(text, student.languageEnum()) }
                )
            }

            if (offlineLessons.isNotEmpty()) {
                item {
                    Text(
                        "Saved for Offline Study (${offlineLessons.size})",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).padding(top = 8.dp)
                    )
                }
                items(offlineLessons, key = { "offline_${it.lessonId}" }) { saved ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(saved.title, style = MaterialTheme.typography.titleMedium)
                                Text("${saved.subject} • Available offline", style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(onClick = { onSpeakText(saved.explanation, student.languageEnum()) }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Read offline lesson aloud")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonCardItem(
    lesson: CurriculumLesson,
    isOfflineSaved: Boolean,
    onToggleOffline: () -> Unit,
    onComplete: () -> Unit,
    onSpeak: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var advancedMode by remember { mutableStateOf(false) }
    var completedLocal by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${lesson.subject} • ${lesson.estimatedMinutes} min", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.title, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onToggleOffline) {
                    Icon(
                        imageVector = if (isOfflineSaved) Icons.Default.DownloadDone else Icons.Default.Downloading,
                        contentDescription = if (isOfflineSaved) "Remove offline copy" else "Download for offline",
                        tint = if (isOfflineSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse lesson" else "Expand lesson"
                    )
                }
            }

            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !advancedMode, onClick = { advancedMode = false }, label = { Text("Simple") })
                        FilterChip(selected = advancedMode, onClick = { advancedMode = true }, label = { Text("Advanced") })
                        OutlinedButton(onClick = {
                            onSpeak(if (advancedMode) lesson.advancedExplanation else lesson.simpleExplanation)
                        }) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Listen")
                        }
                    }
                    Text(
                        text = if (advancedMode) lesson.advancedExplanation else lesson.simpleExplanation,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Real-world example: ${lesson.realWorldExample}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Revision Notes", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            lesson.revisionNotes.forEach { note ->
                                Text("• $note", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Text(
                        text = "Oral Practice: ${lesson.oralPracticePrompt}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Button(
                        onClick = {
                            completedLocal = true
                            onComplete()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (completedLocal) "Completed! (+20 XP)" else "Mark Lesson Complete (+20 XP)")
                    }
                }
            }
        }
    }
}
