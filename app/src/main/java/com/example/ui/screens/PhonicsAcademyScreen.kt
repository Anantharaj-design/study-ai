package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.phonics.PhonicsAcademyData
import com.example.domain.phonics.PronunciationCheckResult
import com.example.domain.voice.VoiceTeacherController
import com.example.model.AppLanguage
import com.example.model.RecordType
import com.example.ui.components.EduTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhonicsAcademyScreen(
    voiceController: VoiceTeacherController,
    isListening: Boolean,
    micAllowedByParent: Boolean,
    onRecordPhonicsProgress: (topic: String, score: Int) -> Unit,
    onBack: () -> Unit
) {
    val tabs = listOf("Letters & Vowels", "CVC & Blends", "Sight & Syllables", "Read & Spell", "Listen & Speak")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = { EduTopBar(title = "Phonics Academy", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("phonics_academy_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> LettersAndVowelsTab(voiceController)
                1 -> CvcAndBlendsTab(voiceController)
                2 -> SightAndSyllablesTab(voiceController)
                3 -> ReadAndSpellTab(voiceController, onRecordPhonicsProgress)
                4 -> ListenAndSpeakTab(voiceController, isListening, micAllowedByParent, onRecordPhonicsProgress)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LettersAndVowelsTab(voiceController: VoiceTeacherController) {
    var selectedLetter by remember { mutableStateOf(PhonicsAcademyData.alphabetCards.first()) }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.img_phonics_academy_1797587223520),
                contentDescription = "Phonics Academy banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(20.dp))
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${selectedLetter.uppercase} ${selectedLetter.lowercase} — ${selectedLetter.exampleWord}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(selectedLetter.phoneticCue, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tamil sound cue: ${selectedLetter.tamilHelper}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(
                        onClick = {
                            voiceController.speak(
                                "${selectedLetter.uppercase}. ${selectedLetter.phoneticCue}. ${selectedLetter.exampleWord}",
                                AppLanguage.ENGLISH
                            )
                        },
                        modifier = Modifier.testTag("phonics_hear_letter_button")
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Hear letter sound")
                        Spacer(Modifier.width(6.dp))
                        Text("Hear")
                    }
                }
            }
        }
        item {
            Text("Alphabet Recognition & Letter Sounds (A–Z)", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PhonicsAcademyData.alphabetCards.forEach { card ->
                    val active = card.uppercase == selectedLetter.uppercase
                    Surface(
                        onClick = {
                            selectedLetter = card
                            voiceController.speak("${card.uppercase} for ${card.exampleWord}", AppLanguage.ENGLISH)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            active -> MaterialTheme.colorScheme.primary
                            card.isVowel -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.size(54.dp).testTag("letter_tile_${card.uppercase}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${card.uppercase}${card.lowercase}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        item {
            Text("Short Vowels & Long Vowels", style = MaterialTheme.typography.titleLarge)
        }
        items(PhonicsAcademyData.vowelItems) { vowel ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${vowel.symbol.uppercase()} • ${vowel.type}", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { voiceController.speak(vowel.words.joinToString(", "), AppLanguage.ENGLISH) }) {
                            Icon(Icons.Default.VolumeUp, contentDescription = "Hear vowel examples", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hear")
                        }
                    }
                    Text(vowel.soundCue, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        vowel.words.forEach { w ->
                            FilterChip(
                                selected = false,
                                onClick = { voiceController.speak(w, AppLanguage.ENGLISH) },
                                label = { Text(w) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CvcAndBlendsTab(voiceController: VoiceTeacherController) {
    var activeCvc by remember { mutableStateOf(PhonicsAcademyData.cvcWords.first()) }
    var blended by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
    ) {
        item {
            Text("Interactive CVC Blending & Segmenting", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(activeCvc.clue, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(activeCvc.onset, activeCvc.vowel, activeCvc.coda).forEach { sound ->
                            Surface(
                                onClick = { voiceController.speak(sound, AppLanguage.ENGLISH) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(sound.uppercase(), style = MaterialTheme.typography.headlineMedium)
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            blended = true
                            voiceController.speak("${activeCvc.onset}, ${activeCvc.vowel}, ${activeCvc.coda}. ${activeCvc.word}!", AppLanguage.ENGLISH)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("blend_cvc_button")
                    ) {
                        Text(if (blended) "Blended: ${activeCvc.word.uppercase()}! (Tap to hear)" else "Blend Sounds Together")
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhonicsAcademyData.cvcWords.forEach { cvc ->
                            FilterChip(
                                selected = cvc.word == activeCvc.word,
                                onClick = {
                                    activeCvc = cvc
                                    blended = false
                                },
                                label = { Text(cvc.word) }
                            )
                        }
                    }
                }
            }
        }
        item {
            Text("Digraphs & Consonant Blends", style = MaterialTheme.typography.titleLarge)
        }
        items(PhonicsAcademyData.digraphsAndBlends) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("\"${item.pattern}\" • ${item.category}", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { voiceController.speak(item.examples.joinToString(", "), AppLanguage.ENGLISH) }) {
                            Text("Hear Words")
                        }
                    }
                    Text(item.soundHint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item.examples.forEach { ex ->
                            FilterChip(selected = false, onClick = { voiceController.speak(ex, AppLanguage.ENGLISH) }, label = { Text(ex) })
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SightAndSyllablesTab(voiceController: VoiceTeacherController) {
    var clappedCount by remember { mutableIntStateOf(0) }
    var activeSyllableWord by remember { mutableStateOf(PhonicsAcademyData.syllableWords.first()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
    ) {
        item {
            Text("High-Frequency Sight Words (Tap to Hear)", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PhonicsAcademyData.sightWords.forEach { word ->
                    Surface(
                        onClick = { voiceController.speak(word, AppLanguage.ENGLISH) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(word, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Default.VolumeUp, contentDescription = "Hear $word", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
        item {
            Text("Syllables Studio (Tap Parts to Clap)", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(activeSyllableWord.word.uppercase(), style = MaterialTheme.typography.headlineMedium)
                    Text("${activeSyllableWord.parts.size} syllables • ${activeSyllableWord.meaning}", style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeSyllableWord.parts.forEach { part ->
                            Button(onClick = {
                                clappedCount++
                                voiceController.speak(part, AppLanguage.ENGLISH)
                            }) {
                                Text(part)
                            }
                        }
                    }
                    OutlinedButton(onClick = { voiceController.speak(activeSyllableWord.word, AppLanguage.ENGLISH) }) {
                        Text("Hear Full Word (${activeSyllableWord.word})")
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhonicsAcademyData.syllableWords.forEach { sw ->
                            FilterChip(
                                selected = sw.word == activeSyllableWord.word,
                                onClick = { activeSyllableWord = sw },
                                label = { Text(sw.word) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReadAndSpellTab(
    voiceController: VoiceTeacherController,
    onRecordProgress: (String, Int) -> Unit
) {
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var spellingIndex by remember { mutableIntStateOf(0) }
    var builtWord by remember { mutableStateOf("") }
    var spellingFeedback by remember { mutableStateOf<String?>(null) }

    val currentSpelling = PhonicsAcademyData.spellingChallenges[spellingIndex]
    val scrambledLetters = remember(spellingIndex) {
        (currentSpelling.first.toList() + listOf('x', 'm')).shuffled()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
    ) {
        item {
            Text("Sentence Reading & Comprehension", style = MaterialTheme.typography.titleLarge)
        }
        items(PhonicsAcademyData.readingPassages) { passage ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(passage.title, style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { voiceController.speak(passage.sentences.joinToString(" "), AppLanguage.ENGLISH) }) {
                            Text("Read Aloud")
                        }
                    }
                    passage.sentences.forEach { s ->
                        Text(s, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Check Comprehension: ${passage.question}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    passage.options.forEachIndexed { idx, opt ->
                        val isCorrect = idx == passage.correctIndex
                        FilterChip(
                            selected = selectedAnswer == idx,
                            onClick = {
                                selectedAnswer = idx
                                if (isCorrect) onRecordProgress("Reading: ${passage.title}", 100)
                            },
                            label = {
                                Text(
                                    if (selectedAnswer == idx) {
                                        if (isCorrect) "$opt ✓ Correct!" else "$opt (Try again)"
                                    } else opt
                                )
                            }
                        )
                    }
                }
            }
        }
        item {
            Text("Interactive Spelling Exercise", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Clue: ${currentSpelling.second}", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { voiceController.speak(currentSpelling.first, AppLanguage.ENGLISH) }) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hear Word")
                        }
                        OutlinedButton(onClick = { builtWord = ""; spellingFeedback = null }) {
                            Text("Clear")
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = builtWord.ifBlank { "_ ".repeat(currentSpelling.first.length) }.uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        scrambledLetters.forEach { ch ->
                            Button(onClick = { builtWord += ch }) {
                                Text(ch.uppercase())
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (builtWord.equals(currentSpelling.first, ignoreCase = true)) {
                                    spellingFeedback = "Awesome! '${currentSpelling.first.uppercase()}' is spelled right!"
                                    onRecordProgress("Spelling: ${currentSpelling.first}", 100)
                                } else {
                                    spellingFeedback = "Not quite '$builtWord'. Tap 'Hear Word' and try again!"
                                }
                            }
                        ) {
                            Text("Check Spelling")
                        }
                        OutlinedButton(
                            onClick = {
                                spellingIndex = (spellingIndex + 1) % PhonicsAcademyData.spellingChallenges.size
                                builtWord = ""
                                spellingFeedback = null
                            }
                        ) {
                            Text("Next Word")
                        }
                    }
                    spellingFeedback?.let { fb ->
                        Text(fb, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ListenAndSpeakTab(
    voiceController: VoiceTeacherController,
    isListening: Boolean,
    micAllowedByParent: Boolean,
    onRecordProgress: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val listeningTargets = remember { listOf("ship", "cat", "tree", "star") }
    var targetListenWord by remember { mutableStateOf("ship") }
    var listenFeedback by remember { mutableStateOf<String?>(null) }

    var speakTarget by remember { mutableStateOf("apple") }
    var pronunciationResult by remember { mutableStateOf<PronunciationCheckResult?>(null) }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceController.startListening(AppLanguage.ENGLISH) { spoken ->
                val result = PhonicsAcademyData.evaluateSpokenWord(spoken, speakTarget)
                pronunciationResult = result
                if (result.isWordMatched) {
                    onRecordProgress("Speaking: $speakTarget", 95)
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Hearing, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Listening Exercise", style = MaterialTheme.typography.titleLarge)
                    }
                    Text("Tap 'Play Sound' and pick the matching word card.", style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = { voiceController.speak(targetListenWord, AppLanguage.ENGLISH) }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Play Sound")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listeningTargets.forEach { option ->
                            OutlinedButton(
                                onClick = {
                                    if (option == targetListenWord) {
                                        listenFeedback = "Correct! You heard '$option'!"
                                        onRecordProgress("Listening: $option", 100)
                                        targetListenWord = listeningTargets.filter { it != targetListenWord }.random()
                                    } else {
                                        listenFeedback = "That was '$option'. Tap 'Play Sound' to listen again!"
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(option)
                            }
                        }
                    }
                    listenFeedback?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary) }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.width(8.dp))
                        Text("Speaking & Pronunciation Practice", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        "Say the word: \"${speakTarget.uppercase()}\"",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Transparency note: Speech recognition checks word matching; it does not claim exact phoneme-level accent scoring.",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { voiceController.speak(speakTarget, AppLanguage.ENGLISH) }) {
                            Text("Hear Example")
                        }
                        Button(
                            onClick = {
                                if (!micAllowedByParent) return@Button
                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    voiceController.startListening(AppLanguage.ENGLISH) { spoken ->
                                        val result = PhonicsAcademyData.evaluateSpokenWord(spoken, speakTarget)
                                        pronunciationResult = result
                                        if (result.isWordMatched) {
                                            onRecordProgress("Speaking: $speakTarget", 95)
                                        }
                                    }
                                } else {
                                    micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            enabled = micAllowedByParent,
                            modifier = Modifier.testTag("phonics_speak_button")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isListening) "Listening..." else "Speak Word")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("apple", "sun", "chair", "dolphin").forEach { w ->
                            FilterChip(
                                selected = speakTarget == w,
                                onClick = { speakTarget = w; pronunciationResult = null },
                                label = { Text(w) }
                            )
                        }
                    }
                    pronunciationResult?.let { res ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (res.isWordMatched) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(res.honestFeedback, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
