package com.example.domain.ai

import com.example.model.AppLanguage

data class LanguageDetectionResult(
    val detectedLanguage: AppLanguage,
    val isTanglishCodeSwitched: Boolean,
    val explicitSwitchRequested: Boolean
)

object LanguageDetector {

    private val tanglishMarkers = setOf(
        "amma", "appa", "vanakkam", "nanri", "enna", "epdi", "eppadi",
        "sollunga", "sollu", "puriyala", "purinjiduchu", "vilakkam",
        "ithu", "athu", "irukku", "panna", "padikkalam", "karpom",
        "la", "da", "pa", "thaan", "konjam", "tamil", "tanglish"
    )

    fun detect(input: String, currentPreferred: AppLanguage): LanguageDetectionResult {
        val text = input.trim()
        if (text.isEmpty()) {
            return LanguageDetectionResult(currentPreferred, false, false)
        }
        val lower = text.lowercase()

        // 1. Check explicit language switch commands first
        val explicitSwitch = when {
            lower.contains("in english") || lower.contains("english la") || lower.contains("speak english") -> AppLanguage.ENGLISH
            lower.contains("in tamil") || lower.contains("tamil la") || lower.contains("தமிழில்") -> AppLanguage.TAMIL
            lower.contains("in hindi") || lower.contains("hindi mein") || lower.contains("हिंदी में") -> AppLanguage.HINDI
            lower.contains("in telugu") || lower.contains("telugu lo") || lower.contains("తెలుగులో") -> AppLanguage.TELUGU
            lower.contains("in malayalam") || lower.contains("malayalam") || lower.contains("മലയാളത്തിൽ") -> AppLanguage.MALAYALAM
            lower.contains("in kannada") || lower.contains("kannada") || lower.contains("ಕನ್ನಡದಲ್ಲಿ") -> AppLanguage.KANNADA
            else -> null
        }
        if (explicitSwitch != null) {
            return LanguageDetectionResult(
                detectedLanguage = explicitSwitch,
                isTanglishCodeSwitched = lower.contains(" la ") || lower.contains("sollunga"),
                explicitSwitchRequested = true
            )
        }

        // 2. Unicode script detection for Indian languages
        var tamilCount = 0
        var hindiCount = 0
        var teluguCount = 0
        var malayalamCount = 0
        var kannadaCount = 0
        var latinCount = 0

        for (ch in text) {
            val code = ch.code
            when {
                code in 0x0B80..0x0BFF -> tamilCount++
                code in 0x0900..0x097F -> hindiCount++
                code in 0x0C00..0x0C7F -> teluguCount++
                code in 0x0D00..0x0D7F -> malayalamCount++
                code in 0x0C80..0x0CFF -> kannadaCount++
                ch in 'a'..'z' || ch in 'A'..'Z' -> latinCount++
            }
        }

        val tokens = lower.split(Regex("[^a-zA-Z0-9']+")).filter { it.isNotBlank() }
        val tanglishMatches = tokens.count { it in tanglishMarkers }

        val scriptMax = listOf(
            AppLanguage.TAMIL to tamilCount,
            AppLanguage.HINDI to hindiCount,
            AppLanguage.TELUGU to teluguCount,
            AppLanguage.MALAYALAM to malayalamCount,
            AppLanguage.KANNADA to kannadaCount
        ).maxByOrNull { it.second }

        if (scriptMax != null && scriptMax.second > 0) {
            val hasMixedEnglish = latinCount >= 3
            return LanguageDetectionResult(
                detectedLanguage = scriptMax.first,
                isTanglishCodeSwitched = scriptMax.first == AppLanguage.TAMIL && hasMixedEnglish,
                explicitSwitchRequested = false
            )
        }

        if (tanglishMatches >= 1) {
            return LanguageDetectionResult(
                detectedLanguage = AppLanguage.TAMIL,
                isTanglishCodeSwitched = true,
                explicitSwitchRequested = false
            )
        }

        if (latinCount > 0) {
            return LanguageDetectionResult(
                detectedLanguage = AppLanguage.ENGLISH,
                isTanglishCodeSwitched = false,
                explicitSwitchRequested = false
            )
        }

        return LanguageDetectionResult(currentPreferred, false, false)
    }
}
