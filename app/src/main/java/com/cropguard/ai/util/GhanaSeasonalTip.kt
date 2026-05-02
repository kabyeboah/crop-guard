package com.cropguard.ai.util

import java.util.Calendar

/**
 * Static seasonal guidance for smallholder contexts in Ghana (not a forecast).
 */
object GhanaSeasonalTip {

    fun forNow(): String {
        val month = Calendar.getInstance().get(Calendar.MONTH) + 1
        return when (month) {
            11, 12, 1, 2 ->
                "Main dry season: irrigate consistently and watch maize/tomato for spider mites and leaf damage under heat stress."
            3, 4, 5 ->
                "Transition toward rains: fungal leaf spots often increase—scan early after wet spells on cassava and yam foliage."
            6, 7, 8, 9, 10 ->
                "Peak rainy season: high humidity raises blight risk on tomato and maize; improve drainage and scan often."
            else ->
                "Scan leaves in good light after rain or irrigation when diseases spread fastest."
        }
    }
}
