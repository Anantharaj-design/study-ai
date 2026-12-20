package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.quiz.QuizAndChallengeEngine
import com.example.model.GradeBand
import com.example.model.LearningLevel
import com.example.ui.components.EduTopBar

@Composable
fun QuizCentreScreen(
    gradeBand: GradeBand,
    adaptiveLevel: LearningLevel,
    onQuizCompleted: (subject: String, topic: String, scorePercent: Int) -> Unit,
    onBack: () -> Unit
) {
    val tabs = listOf("Daily Quiz", "Mock Exam", "Fill Blanks", "Flashcards", "Math Game", "Memory", "Experiments", "Stories")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = { EduTopBar(title = "Quiz & Games Centre", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("quiz_centre_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Text(
                    text = "Adaptive Difficulty: ${adaptiveLevel.title} • ${gradeBand.title}",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(10.dp)
                )
            }

            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, title ->
                    Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
                }
            }

            when (selectedTab) {
                0 -> McqQuizView(gradeBand, adaptiveLevel, isMock = false, onQuizCompleted = onQuizCompleted)
                1 -> McqQuizView(gradeBand, adaptiveLevel, isMock = true, onQuizCompleted = onQuizCompleted)
                2 -> FillBlanksView(onComplete = { onQuizCompleted("Revision", "Fill in the Blanks", it) })
                3 -> FlashcardsView()
                4 -> MathChallengeView(adaptiveLevel, onComplete = { onQuizCompleted("Mathematics", "Speed Challenge", it) })
                5 -> MemoryGameView(onComplete = { onQuizCompleted("Brain Gym", "Memory Match", 100) })
                6 -> ScienceExperimentsView()
                7 -> EducationalStoriesView()
            }
        }
    }
}

@Composable
private fun McqQuizView(
    gradeBand: GradeBand,
    level: LearningLevel,
    isMock: Boolean,
    onQuizCompleted: (String, String, Int) -> Unit
) {
    val questions = remember(gradeBand, level, isMock) {
        QuizAndChallengeEngine.getQuizQuestions(gradeBand, level, isMockExam = isMock)
    }
    var qIndex by remember(questions) { mutableIntStateOf(0) }
    var selectedOpt by remember(qIndex) { mutableIntStateOf(-1) }
    var correctCount by remember(questions) { mutableIntStateOf(0) }
    var finished by remember(questions) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (finished) {
            val pct = (correctCount * 100) / questions.size.coerceAtLeast(1)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isMock) "Mock Exam Complete!" else "Daily Quiz Complete!", style = MaterialTheme.typography.headlineSmall)
                    Text("Score: $correctCount / ${questions.size} ($pct%)", style = MaterialTheme.typography.titleLarge)
                    Button(
                        onClick = {
                            qIndex = 0
                            correctCount = 0
                            selectedOpt = -1
                            finished = false
                        }
                    ) {
                        Text("Play Again")
                    }
                }
            }
        } else {
            val q = questions[qIndex]
            Text("Question ${qIndex + 1} of ${questions.size} • ${q.subject}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(q.prompt, style = MaterialTheme.typography.titleLarge)
            q.options.forEachIndexed { idx, opt ->
                val isSelected = selectedOpt == idx
                val isRight = idx == q.correctIndex
                Surface(
                    onClick = {
                        if (selectedOpt == -1) {
                            selectedOpt = idx
                            if (isRight) correctCount++
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        selectedOpt == -1 -> MaterialTheme.colorScheme.surfaceVariant
                        isRight -> MaterialTheme.colorScheme.secondaryContainer
                        isSelected -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().testTag("quiz_option_$idx")
                ) {
                    Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
                }
            }
            if (selectedOpt != -1) {
                Text(q.explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                Button(
                    onClick = {
                        if (qIndex + 1 < questions.size) {
                            qIndex++
                            selectedOpt = -1
                        } else {
                            finished = true
                            val pct = (correctCount * 100) / questions.size.coerceAtLeast(1)
                            onQuizCompleted(q.subject, if (isMock) "Mock Exam" else "Daily Quiz", pct)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("quiz_next_button")
                ) {
                    Text(if (qIndex + 1 < questions.size) "Next Question" else "Finish & Save Score")
                }
            }
        }
    }
}

@Composable
private fun FillBlanksView(onComplete: (Int) -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    val item = QuizAndChallengeEngine.fillBlanks[index]

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Fill in the Blank (${index + 1}/${QuizAndChallengeEngine.fillBlanks.size})", style = MaterialTheme.typography.titleMedium)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.sentenceWithBlank, style = MaterialTheme.typography.titleLarge)
                Text("Hint: ${item.hint}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Missing word") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {
                if (input.trim().equals(item.answer, ignoreCase = true)) {
                    feedback = "Correct! '${item.answer}' fits perfectly!"
                    onComplete(100)
                } else {
                    feedback = "Not quite — use the hint and try again."
                }
            }) { Text("Check") }
            OutlinedButton(onClick = {
                index = (index + 1) % QuizAndChallengeEngine.fillBlanks.size
                input = ""
                feedback = null
            }) { Text("Next") }
        }
        feedback?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
    }
}

@Composable
private fun FlashcardsView() {
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val card = QuizAndChallengeEngine.flashcards[index]

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Flashcard ${index + 1} / ${QuizAndChallengeEngine.flashcards.size} • ${card.subject}", style = MaterialTheme.typography.titleMedium)
        Card(
            onClick = { flipped = !flipped },
            colors = CardDefaults.cardColors(
                containerColor = if (flipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().height(210.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (flipped) "Answer / Meaning" else "Tap Card to Flip", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (flipped) card.back else card.front,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = {
                index = (index - 1 + QuizAndChallengeEngine.flashcards.size) % QuizAndChallengeEngine.flashcards.size
                flipped = false
            }) { Text("Previous") }
            Button(onClick = {
                index = (index + 1) % QuizAndChallengeEngine.flashcards.size
                flipped = false
            }) { Text("Next Card") }
        }
    }
}

@Composable
private fun MathChallengeView(level: LearningLevel, onComplete: (Int) -> Unit) {
    var seed by remember { mutableIntStateOf(1) }
    val challenge = remember(level, seed) { QuizAndChallengeEngine.generateMathChallenge(level, seed) }
    var answerInput by remember { mutableStateOf("") }
    var resultMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Math Challenge (${level.title})", style = MaterialTheme.typography.titleLarge)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer), shape = RoundedCornerShape(20.dp)) {
            Text(challenge.first, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(20.dp))
        }
        OutlinedTextField(
            value = answerInput,
            onValueChange = { answerInput = it },
            label = { Text("Your numerical answer") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {
                val parsed = answerInput.trim().toIntOrNull()
                if (parsed == challenge.second) {
                    resultMsg = "Spot on! ${challenge.second} is correct!"
                    onComplete(100)
                } else {
                    resultMsg = "Keep trying! Check your calculation carefully."
                }
            }) { Text("Submit") }
            OutlinedButton(onClick = {
                seed++
                answerInput = ""
                resultMsg = null
            }) { Text("New Problem") }
        }
        resultMsg?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemoryGameView(onComplete: () -> Unit) {
    data class Tile(val id: Int, val pairId: Int, val text: String)
    val tiles = remember {
        QuizAndChallengeEngine.memoryPairs.flatMapIndexed { idx, p ->
            listOf(Tile(idx * 2, p.pairId, p.labelA), Tile(idx * 2 + 1, p.pairId, p.labelB))
        }.shuffled()
    }
    var matchedPairs by remember { mutableStateOf(setOf<Int>()) }
    var selectedIds by remember { mutableStateOf(listOf<Int>()) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Memory Match (${matchedPairs.size}/${QuizAndChallengeEngine.memoryPairs.size} pairs)", style = MaterialTheme.typography.titleLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tiles.forEach { tile ->
                val isMatched = tile.pairId in matchedPairs
                val isRevealed = tile.id in selectedIds || isMatched
                Surface(
                    onClick = {
                        if (isMatched || tile.id in selectedIds) return@Surface
                        val nextSel = if (selectedIds.size >= 2) listOf(tile.id) else selectedIds + tile.id
                        selectedIds = nextSel
                        if (nextSel.size == 2) {
                            val first = tiles.first { it.id == nextSel[0] }
                            val second = tiles.first { it.id == nextSel[1] }
                            if (first.pairId == second.pairId) {
                                val updated = matchedPairs + first.pairId
                                matchedPairs = updated
                                selectedIds = emptyList()
                                if (updated.size == QuizAndChallengeEngine.memoryPairs.size) {
                                    onComplete()
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isMatched -> MaterialTheme.colorScheme.secondaryContainer
                        isRevealed -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.widthIn(min = 100.dp).height(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = if (isRevealed) tile.text else "?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScienceExperimentsView() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
    ) {
        items(QuizAndChallengeEngine.scienceExperiments) { exp ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(exp.title, style = MaterialTheme.typography.titleLarge)
                    Text("Materials: ${exp.materials.joinToString(", ")}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    exp.steps.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                    }
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
                        Text("Safety: ${exp.safetyNote}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(10.dp))
                    }
                    Text("Why it works: ${exp.scientificPrinciple}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun EducationalStoriesView() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
    ) {
        items(QuizAndChallengeEngine.educationalStories) { story ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(story.languageBadge, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(story.title, style = MaterialTheme.typography.titleLarge)
                    story.paragraphs.forEach { p ->
                        Text(p, style = MaterialTheme.typography.bodyLarge)
                    }
                    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Text("Takeaway: ${story.takeaway}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}
