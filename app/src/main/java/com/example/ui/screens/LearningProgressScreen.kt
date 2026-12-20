package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LearningRecord
import com.example.model.MasteryLevel
import com.example.model.StudentProfile
import com.example.ui.components.EduTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningProgressScreen(
    student: StudentProfile,
    records: List<LearningRecord>,
    offlineCount: Int,
    onBack: (() -> Unit)? = null
) {
    val studentRecords = records.filter { it.studentId == student.id || student.id.isBlank() }
    val avgScore = if (studentRecords.isNotEmpty()) {
        studentRecords.map { it.score }.average().toInt()
    } else 0

    Scaffold(
        topBar = { EduTopBar(title = "Learning Progress", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("learning_progress_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${student.studentName} • ${student.gradeLabel}", style = MaterialTheme.typography.headlineSmall)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            ProgressStat("Total XP", "${student.totalXp}")
                            ProgressStat("Avg Score", "$avgScore%")
                            ProgressStat("Lessons", "${student.lessonsCompleted}")
                            ProgressStat("Offline", "$offlineCount")
                        }
                    }
                }
            }

            // Custom Canvas Score Chart
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Recent Quiz & Practice Scores", style = MaterialTheme.typography.titleMedium)
                        }
                        if (studentRecords.isEmpty()) {
                            Text(
                                "Complete a Daily Quiz, Phonics exercise, or Lesson to see your score chart grow!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val recent = studentRecords.take(7).reversed()
                            val barColor = MaterialTheme.colorScheme.primary
                            val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .padding(top = 8.dp)
                            ) {
                                val count = recent.size.coerceAtLeast(1)
                                val slotWidth = size.width / count
                                val barWidth = (slotWidth * 0.5f).coerceAtMost(44f)
                                recent.forEachIndexed { idx, rec ->
                                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                                    drawRoundRect(
                                        color = trackColor,
                                        topLeft = Offset(x, 0f),
                                        size = Size(barWidth, size.height),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                    val h = (rec.score.coerceIn(5, 100) / 100f) * size.height
                                    drawRoundRect(
                                        color = barColor,
                                        topLeft = Offset(x, size.height - h),
                                        size = Size(barWidth, h),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Achievements & Badges
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(8.dp))
                            Text("Achievements", style = MaterialTheme.typography.titleMedium)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = {}, leadingIcon = { Icon(Icons.Default.Star, null, Modifier.size(16.dp)) }, label = { Text("Curious Starter") })
                            if (student.totalXp >= 100) {
                                AssistChip(onClick = {}, leadingIcon = { Icon(Icons.Default.Star, null, Modifier.size(16.dp)) }, label = { Text("100+ XP Scholar") })
                            }
                            if (studentRecords.any { it.masteryEnum() == MasteryLevel.MASTERED }) {
                                AssistChip(onClick = {}, leadingIcon = { Icon(Icons.Default.Star, null, Modifier.size(16.dp)) }, label = { Text("Topic Master") })
                            }
                            if (offlineCount > 0) {
                                AssistChip(onClick = {}, leadingIcon = { Icon(Icons.Default.Star, null, Modifier.size(16.dp)) }, label = { Text("Offline Ready") })
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Learning History",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                )
            }

            if (studentRecords.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                    ) {
                        Text(
                            "No completed quizzes or lessons logged yet. Jump into Phonics Academy or Quiz Centre to earn your first badge!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(studentRecords, key = { it.id }) { rec ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.topic, style = MaterialTheme.typography.titleMedium)
                                Text("${rec.recordTypeEnum().label} • ${rec.subject}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "${rec.score}% • ${rec.masteryEnum().label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
