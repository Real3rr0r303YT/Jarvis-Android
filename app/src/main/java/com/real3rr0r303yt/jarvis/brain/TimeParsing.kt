package com.real3rr0r303yt.jarvis.brain

/** Pulls durations and clock times out of German or English command text. */
object TimeParsing {

    private val DURATION = Regex(
        """(\d+)\s*(stunden?|std|hours?|hrs?|h|minuten?|minutes?|mins?|m|sekunden?|seconds?|secs?|sek|s)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val CLOCK = Regex("""\b(\d{1,2})(?:[:.](\d{2}))?\s*(am|pm|a\.m\.|p\.m\.)?(?![\d%])""", RegexOption.IGNORE_CASE)

    /** "5 minuten", "1h 30min", "90 sekunden" → seconds; a bare number means minutes. Null if nothing usable. */
    fun durationSeconds(text: String): Int? {
        val parts = DURATION.findAll(text).toList()
        val total = if (parts.isNotEmpty()) {
            parts.sumOf { m ->
                val n = m.groupValues[1].toLong()
                val unit = m.groupValues[2].lowercase()
                n * when {
                    unit.startsWith("st") || unit.startsWith("h") -> 3600
                    unit.startsWith("s") -> 1
                    else -> 60
                }
            }
        } else {
            Regex("""\b(\d+)\b""").find(text)?.groupValues?.get(1)?.toLong()?.times(60) ?: return null
        }
        return total.takeIf { it in 1..24 * 3600 }?.toInt()
    }

    /** "7:30", "um 7 uhr", "6.45", "7 pm" → (hour, minute) in 24 h. Null if no valid time. */
    fun clockTime(text: String): Pair<Int, Int>? {
        val m = CLOCK.find(text) ?: return null
        var hour = m.groupValues[1].toInt()
        val minute = m.groupValues[2].ifEmpty { "0" }.toInt()
        val suffix = m.groupValues[3].lowercase().replace(".", "")
        if (suffix == "pm" && hour in 1..11) hour += 12
        if (suffix == "am" && hour == 12) hour = 0
        return if (hour in 0..23 && minute in 0..59) hour to minute else null
    }
}
