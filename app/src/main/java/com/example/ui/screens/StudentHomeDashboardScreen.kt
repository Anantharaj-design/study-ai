package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.curriculum.CurriculumEngine
import com.example.model.AppLanguage
import com.example.model.ParentAccount
import com.example.model.StudentProfile
import com.example.ui.components.DemoModeAndNetworkBanner
import com.example.ui.components.MascotAvatar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeDashboardScreen(
    student: StudentProfile,
    parentAccount: ParentAccount?,
    activeLanguage: AppLanguage,
    isOnline: Boolean,
    isLiveBackend: Boolean,
    onOpenVoiceTeacher: () -> Unit,
    onOpenTextAssistant: () -> Unit,
    onOpenPhonicsAcademy: () -> Unit,
    onOpenSubjects: () -> Unit,
    onOpenHomeworkScanner: () -> Unit,
    onOpenQuizCentre: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenLanguageSelect: () -> Unit,
    onOpenGradeBoard: () -> Unit,
    onOpenParentDashboard: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recommendedLesson = CurriculumEngine.lessonsFor(student.gradeBandEnum(), student.boardEnum()).first()
    val dailyGoalMinutes = (parentAccount?.dailyLearningLimitMinutes ?: 60L).toInt()
    val completedProgress = ((student.lessonsCompleted % 5).toFloat() / 5f).coerceIn(0.15f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_home_dashboard")
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MascotAvatar(sizeDp = 38)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Hi, ${student.studentName}!", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${student.gradeLabel} • ${student.boardEnum().shortCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            actions = {
                IconButton(onClick = onOpenLanguageSelect, modifier = Modifier.testTag("home_language_button")) {
                    Icon(Icons.Default.Language, contentDescription = "Change language")
                }
                IconButton(onClick = onOpenParentDashboard, modifier = Modifier.testTag("home_parent_button")) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = "Parent dashboard")
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("home_settings_button")) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings and privacy")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                DemoModeAndNetworkBanner(isOnline = isOnline, isLiveBackend = isLiveBackend)
            }

            // Hero Talk-to-Mitra Card
            item {
                Card(
                    onClick = onOpenVoiceTeacher,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .testTag("hero_voice_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1E3A8A), Color(0xFF0F766E))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${activeLanguage.nativeName} • Voice Ready",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Talk to Teacher Mitra",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Ask doubts in Tamil, Tanglish, English, Hindi & more — with voice & hints.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE0F2FE)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xFFFCD34D),
                                modifier = Modifier.size(62.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Start voice tutor",
                                        tint = Color(0xFF1E293B),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatChipCard(
                        icon = Icons.Default.EmojiEvents,
                        label = "XP Points",
                        value = "${student.totalXp}",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatChipCard(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "Streak",
                        value = "${student.streakDays}d",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatChipCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = "Lessons",
                        value = "${student.lessonsCompleted}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Daily Goal & Grade/Board Quick Card
            item {
                Card(
                    onClick = onOpenGradeBoard,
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
                            Text("Daily Goal • $dailyGoalMinutes min limit", style = MaterialTheme.typography.titleMedium)
                            Text("Change Grade/Board", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        LinearProgressIndicator(
                            progress = { completedProgress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "Teaching style: ${student.gradeBandEnum().teachingStyle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Learning Modules Grid (2x3)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Learning Studios", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleTile(
                            title = "Phonics Academy",
                            subtitle = "A-Z, CVC, Blends & Speech",
                            icon = Icons.Default.Abc,
                            tint = MaterialTheme.colorScheme.secondary,
                            onClick = onOpenPhonicsAcademy,
                            modifier = Modifier.weight(1f).testTag("tile_phonics")
                        )
                        ModuleTile(
                            title = "AI Text Tutor",
                            subtitle = "Notes, Hints & Study Plan",
                            icon = Icons.AutoMirrored.Filled.Chat,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onOpenTextAssistant,
                            modifier = Modifier.weight(1f).testTag("tile_text_tutor")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleTile(
                            title = "Homework Scan",
                            subtitle = "Camera & Step-by-Step",
                            icon = Icons.Default.CameraAlt,
                            tint = MaterialTheme.colorScheme.tertiary,
                            onClick = onOpenHomeworkScanner,
                            modifier = Modifier.weight(1f).testTag("tile_homework")
                        )
                        ModuleTile(
                            title = "Quiz Centre",
                            subtitle = "Games, Mock Tests & XP",
                            icon = Icons.Default.Quiz,
                            tint = MaterialTheme.colorScheme.error,
                            onClick = onOpenQuizCentre,
                            modifier = Modifier.weight(1f).testTag("tile_quiz")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleTile(
                            title = "Subjects",
                            subtitle = "Grade Modules & Offline",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onOpenSubjects,
                            modifier = Modifier.weight(1f).testTag("tile_subjects")
                        )
                        ModuleTile(
                            title = "My Progress",
                            subtitle = "Scores, Badges & History",
                            icon = Icons.Default.BarChart,
                            tint = MaterialTheme.colorScheme.secondary,
                            onClick = onOpenProgress,
                            modifier = Modifier.weight(1f).testTag("tile_progress")
                        )
                    }
                }
            }

            // Recommended Next Lesson Card
            item {
                Card(
                    onClick = onOpenSubjects,
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).testTag("recommended_lesson_card")
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_phonics_academy_1797587223520),
                            contentDescription = "Recommended lesson preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(120.dp)
                        )
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Recommended Next • ${recommendedLesson.subject}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(recommendedLesson.title, style = MaterialTheme.typography.titleLarge)
                            Text(recommendedLesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChipCard(
    icon: ImageVector,
    label: String,
    value: String,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = tint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
