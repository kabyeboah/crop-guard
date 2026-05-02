package com.cropguard.ai.util

/**
 * Splits a treatment paragraph into up to [maxSteps] steps for UI display.
 */
object TreatmentSteps {
    fun splitIntoSteps(text: String, maxSteps: Int = 4): List<String> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()
        val sentences = cleaned.split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.length >= 12 }
        if (sentences.size >= 2) return sentences.take(maxSteps)
        val parts = cleaned.split(";").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size >= 2) return parts.take(maxSteps)
        return listOf(cleaned)
    }
}
