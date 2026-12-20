package com.example.domain.phonics

import kotlin.math.min

data class PhonicsLetterCard(
    val uppercase: String,
    val lowercase: String,
    val phoneticCue: String,
    val exampleWord: String,
    val tamilHelper: String,
    val isVowel: Boolean
)

data class VowelPairItem(
    val symbol: String,
    val type: String, // "Short Vowel" or "Long Vowel"
    val soundCue: String,
    val words: List<String>
)

data class CvcBlendWord(
    val onset: String,
    val vowel: String,
    val coda: String,
    val word: String,
    val clue: String
)

data class DigraphOrBlendItem(
    val pattern: String,
    val category: String, // "Digraph" or "Consonant Blend"
    val soundHint: String,
    val examples: List<String>
)

data class SyllableWord(
    val word: String,
    val parts: List<String>,
    val meaning: String
)

data class ReadingPassage(
    val id: String,
    val title: String,
    val level: String,
    val sentences: List<String>,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

data class PronunciationCheckResult(
    val recognizedText: String,
    val targetWord: String,
    val isWordMatched: Boolean,
    val similarityPercent: Int,
    val honestFeedback: String
)

object PhonicsAcademyData {

    val alphabetCards: List<PhonicsLetterCard> = listOf(
        PhonicsLetterCard("A", "a", "/æ/ as in Apple", "Apple", "அ / ஆப்பிள்", true),
        PhonicsLetterCard("B", "b", "/b/ as in Ball", "Ball", "ப / பந்து", false),
        PhonicsLetterCard("C", "c", "/k/ as in Cat", "Cat", "க / பூனை", false),
        PhonicsLetterCard("D", "d", "/d/ as in Drum", "Drum", "ட / மேளம்", false),
        PhonicsLetterCard("E", "e", "/ɛ/ as in Egg", "Egg", "எ / முட்டை", true),
        PhonicsLetterCard("F", "f", "/f/ as in Fish", "Fish", "ஃப / மீன்", false),
        PhonicsLetterCard("G", "g", "/g/ as in Goat", "Goat", "க / ஆடு", false),
        PhonicsLetterCard("H", "h", "/h/ as in Hat", "Hat", "ஹ / தொப்பி", false),
        PhonicsLetterCard("I", "i", "/ɪ/ as in Igloo", "Igloo", "இ / பனி வீடு", true),
        PhonicsLetterCard("J", "j", "/dʒ/ as in Jug", "Jug", "ஜ / குடம்", false),
        PhonicsLetterCard("K", "k", "/k/ as in Kite", "Kite", "க / பட்டம்", false),
        PhonicsLetterCard("L", "l", "/l/ as in Lamp", "Lamp", "ல / விளக்கு", false),
        PhonicsLetterCard("M", "m", "/m/ as in Mango", "Mango", "ம / மாம்பழம்", false),
        PhonicsLetterCard("N", "n", "/n/ as in Nest", "Nest", "ந / கூடு", false),
        PhonicsLetterCard("O", "o", "/ɒ/ as in Orange", "Orange", "ஆ / ஆரஞ்சு", true),
        PhonicsLetterCard("P", "p", "/p/ as in Pen", "Pen", "ப / பேனா", false),
        PhonicsLetterCard("Q", "q", "/kw/ as in Queen", "Queen", "க்வ / அரசி", false),
        PhonicsLetterCard("R", "r", "/r/ as in Rain", "Rain", "ர / மழை", false),
        PhonicsLetterCard("S", "s", "/s/ as in Sun", "Sun", "ச / சூரியன்", false),
        PhonicsLetterCard("T", "t", "/t/ as in Tree", "Tree", "ட / மரம்", false),
        PhonicsLetterCard("U", "u", "/ʌ/ as in Umbrella", "Umbrella", "அ / குடை", true),
        PhonicsLetterCard("V", "v", "/v/ as in Van", "Van", "வ / வாகனம்", false),
        PhonicsLetterCard("W", "w", "/w/ as in Water", "Water", "வ / நீர்", false),
        PhonicsLetterCard("X", "x", "/ks/ as in Box", "Box", "க்ஸ் / பெட்டி", false),
        PhonicsLetterCard("Y", "y", "/j/ as in Yam", "Yam", "ய / கிழங்கு", false),
        PhonicsLetterCard("Z", "z", "/z/ as in Zebra", "Zebra", "ஸ / வரிக்குதிரை", false)
    )

    val vowelItems: List<VowelPairItem> = listOf(
        VowelPairItem("a", "Short Vowel", "/æ/ short open mouth", listOf("cat", "map", "bag", "hat")),
        VowelPairItem("a_e / ai", "Long Vowel", "/eɪ/ says its letter name A", listOf("cake", "rain", "lake", "train")),
        VowelPairItem("e", "Short Vowel", "/ɛ/ relaxed smile sound", listOf("pen", "bed", "red", "nest")),
        VowelPairItem("ee / ea", "Long Vowel", "/iː/ long happy E", listOf("tree", "read", "seed", "leaf")),
        VowelPairItem("i", "Short Vowel", "/ɪ/ quick bright sound", listOf("sit", "pin", "milk", "fish")),
        VowelPairItem("i_e / igh", "Long Vowel", "/aɪ/ says its letter name I", listOf("kite", "bike", "light", "night")),
        VowelPairItem("o", "Short Vowel", "/ɒ/ round mouth sound", listOf("hop", "pot", "box", "dog")),
        VowelPairItem("o_e / oa", "Long Vowel", "/oʊ/ says its letter name O", listOf("home", "boat", "coat", "rope")),
        VowelPairItem("u", "Short Vowel", "/ʌ/ short gentle sound", listOf("sun", "cup", "bus", "rug")),
        VowelPairItem("u_e / oo", "Long Vowel", "/juː/ or /uː/", listOf("tube", "moon", "cube", "tune"))
    )

    val cvcWords: List<CvcBlendWord> = listOf(
        CvcBlendWord("c", "a", "t", "cat", "A furry pet that purrs"),
        CvcBlendWord("p", "e", "n", "pen", "Used for writing"),
        CvcBlendWord("s", "i", "t", "sit", "Rest on a chair"),
        CvcBlendWord("h", "o", "p", "hop", "Jump like a frog"),
        CvcBlendWord("s", "u", "n", "sun", "Shines bright in the sky"),
        CvcBlendWord("m", "a", "p", "map", "Shows roads and places"),
        CvcBlendWord("r", "u", "g", "rug", "A soft mat on the floor"),
        CvcBlendWord("b", "o", "x", "box", "Holds toys or books")
    )

    val digraphsAndBlends: List<DigraphOrBlendItem> = listOf(
        DigraphOrBlendItem("sh", "Digraph", "One soft quiet sound /ʃ/", listOf("ship", "shop", "fish", "brush")),
        DigraphOrBlendItem("ch", "Digraph", "Crisp train sound /tʃ/", listOf("chair", "chin", "lunch", "rich")),
        DigraphOrBlendItem("th", "Digraph", "Tip of tongue on teeth /θ/ or /ð/", listOf("think", "this", "bath", "math")),
        DigraphOrBlendItem("wh", "Digraph", "Airy question sound /w/", listOf("what", "where", "wheel", "whale")),
        DigraphOrBlendItem("ph", "Digraph", "Sounds like /f/", listOf("phone", "photo", "dolphin", "graph")),
        DigraphOrBlendItem("bl", "Consonant Blend", "Blend /b/ + /l/ smoothly", listOf("blue", "black", "bloom", "block")),
        DigraphOrBlendItem("st", "Consonant Blend", "Blend /s/ + /t/ smoothly", listOf("star", "stop", "fast", "nest")),
        DigraphOrBlendItem("tr", "Consonant Blend", "Blend /t/ + /r/ smoothly", listOf("tree", "train", "try", "trip")),
        DigraphOrBlendItem("gr", "Consonant Blend", "Blend /g/ + /r/ smoothly", listOf("green", "grape", "grow", "great"))
    )

    val sightWords: List<String> = listOf(
        "the", "and", "said", "because", "friend", "where",
        "there", "could", "would", "through", "people", "always"
    )

    val syllableWords: List<SyllableWord> = listOf(
        SyllableWord("apple", listOf("ap", "ple"), "A sweet red or green fruit"),
        SyllableWord("banana", listOf("ba", "na", "na"), "A curved yellow fruit"),
        SyllableWord("elephant", listOf("el", "e", "phant"), "The largest land animal"),
        SyllableWord("butterfly", listOf("but", "ter", "fly"), "An insect with colorful wings"),
        SyllableWord("photosynthesis", listOf("pho", "to", "syn", "the", "sis"), "How plants make food from sunlight"),
        SyllableWord("education", listOf("ed", "u", "ca", "tion"), "The process of learning and growing")
    )

    val readingPassages: List<ReadingPassage> = listOf(
        ReadingPassage(
            id = "passage_sun",
            title = "Sam and the Red Kite",
            level = "Foundational",
            sentences = listOf(
                "Sam has a bright red kite.",
                "He runs on the green hill in the cool wind.",
                "Up goes the red kite near the white clouds!"
            ),
            question = "Where does Sam fly his red kite?",
            options = listOf("Inside a dark room", "On the green hill", "Under the sea"),
            correctIndex = 1
        ),
        ReadingPassage(
            id = "passage_leaf",
            title = "The Helpful Green Leaf",
            level = "Intermediate",
            sentences = listOf(
                "Every morning, green leaves catch warm sunlight.",
                "They mix sunlight, water, and air to feed the whole tree.",
                "In return, trees give us cool shade and fresh oxygen."
            ),
            question = "What do trees give us in return?",
            options = listOf("Shade and fresh oxygen", "Plastic toys", "Snowstorms"),
            correctIndex = 0
        )
    )

    val spellingChallenges: List<Pair<String, String>> = listOf(
        "cat" to "A small pet that says meow",
        "ship" to "A big boat that sails on the ocean",
        "star" to "Shines bright in the night sky",
        "tree" to "A tall plant with leaves and a trunk",
        "friend" to "Someone you like to learn and play with"
    )

    fun evaluateSpokenWord(recognized: String, targetWord: String): PronunciationCheckResult {
        val cleanRecognized = recognized.trim().lowercase().replace(Regex("[^a-z\\s]"), "")
        val cleanTarget = targetWord.trim().lowercase()
        if (cleanRecognized.isBlank()) {
            return PronunciationCheckResult(
                recognizedText = "",
                targetWord = targetWord,
                isWordMatched = false,
                similarityPercent = 0,
                honestFeedback = "No speech was detected. Please tap the mic and speak clearly near your device."
            )
        }
        val words = cleanRecognized.split(Regex("\\s+")).filter { it.isNotBlank() }
        val exactMatch = words.any { it == cleanTarget }
        val bestDistance = words.minOfOrNull { levenshtein(it, cleanTarget) } ?: cleanTarget.length
        val maxLen = maxOf(cleanTarget.length, 1)
        val similarity = (((maxLen - bestDistance).coerceAtLeast(0)) * 100 / maxLen).coerceIn(0, 100)

        val feedback = when {
            exactMatch -> "Great! Speech recognition matched the word '$targetWord'. (Note: standard speech recognition checks word matching, not exact accent perfection.)"
            similarity >= 65 -> "Close! Recognized '$cleanRecognized' ($similarity% match to '$targetWord'). Listen to the audio button once more and try again!"
            else -> "Recognized '$cleanRecognized' instead of '$targetWord'. Tap 'Hear Sound' to listen slowly, then try again."
        }
        return PronunciationCheckResult(
            recognizedText = cleanRecognized,
            targetWord = targetWord,
            isWordMatched = exactMatch,
            similarityPercent = if (exactMatch) 100 else similarity,
            honestFeedback = feedback
        )
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost)
            }
        }
        return dp[a.length][b.length]
    }
}
