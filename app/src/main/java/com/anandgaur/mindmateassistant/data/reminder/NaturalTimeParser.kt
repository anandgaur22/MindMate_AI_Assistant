package com.anandgaur.mindmateassistant.data.reminder

import java.util.Calendar
import javax.inject.Inject
import java.util.Locale
import java.util.regex.Pattern

/**
 * Best-effort natural-language time parser for the setReminder tool. Handles the common phrasings a
 * user would speak: "in 10 minutes", "in 2 hours", "tomorrow at 9am", "today at 5pm", "at 18:30",
 * "next monday at 8". Falls back to "one hour from now" if nothing matches.
 *
 * TODO: For fuller coverage (recurring reminders, "the 3rd", relative weekdays with counts), plug in
 * a dedicated NLP date library or Gemini structured output. This deterministic parser keeps the
 * offline path working and avoids a network round-trip for simple cases.
 */
class NaturalTimeParser @Inject constructor() {

    data class ParseResult(val triggerAtMillis: Long, val humanReadable: String)

    fun parse(input: String, now: Long = System.currentTimeMillis()): ParseResult {
        val text = input.trim().lowercase(Locale.US)
        val cal = Calendar.getInstance().apply { timeInMillis = now }

        // "in N minutes/hours/days"
        val relative = Pattern.compile("in\\s+(\\d+)\\s*(min|minute|minutes|hour|hours|day|days)")
            .matcher(text)
        if (relative.find()) {
            val amount = relative.group(1)!!.toInt()
            when (relative.group(2)!!) {
                "min", "minute", "minutes" -> cal.add(Calendar.MINUTE, amount)
                "hour", "hours" -> cal.add(Calendar.HOUR_OF_DAY, amount)
                "day", "days" -> cal.add(Calendar.DAY_OF_YEAR, amount)
            }
            return result(cal)
        }

        // day offset: today / tomorrow
        when {
            text.contains("day after tomorrow") -> cal.add(Calendar.DAY_OF_YEAR, 2)
            text.contains("tomorrow") -> cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        // weekday: "next monday", "on friday"
        WEEKDAYS.forEach { (name, dow) ->
            if (text.contains(name)) {
                advanceToWeekday(cal, dow)
            }
        }

        // clock time: "at 9am", "at 9:30 pm", "at 18:30"
        val clock = Pattern.compile("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?").matcher(text)
        var timeSet = false
        while (clock.find()) {
            val hourRaw = clock.group(1)!!.toInt()
            if (hourRaw > 23) continue
            val minute = clock.group(2)?.toIntOrNull() ?: 0
            val meridian = clock.group(3)
            var hour = hourRaw
            if (meridian == "pm" && hour < 12) hour += 12
            if (meridian == "am" && hour == 12) hour = 0
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0)
            timeSet = true
            break
        }

        if (!timeSet) {
            // No explicit clock time and no relative amount -> default one hour out.
            if (cal.timeInMillis <= now) cal.timeInMillis = now
            cal.add(Calendar.HOUR_OF_DAY, 1)
        }

        // If the resolved time is already in the past today, push to tomorrow.
        if (cal.timeInMillis <= now) cal.add(Calendar.DAY_OF_YEAR, 1)

        return result(cal)
    }

    private fun advanceToWeekday(cal: Calendar, targetDow: Int) {
        var guard = 0
        while (cal.get(Calendar.DAY_OF_WEEK) != targetDow && guard < 8) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            guard++
        }
    }

    private fun result(cal: Calendar): ParseResult {
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val fmt = java.text.SimpleDateFormat("EEE, d MMM 'at' h:mm a", Locale.US)
        return ParseResult(cal.timeInMillis, fmt.format(cal.time))
    }

    private companion object {
        val WEEKDAYS = mapOf(
            "sunday" to Calendar.SUNDAY,
            "monday" to Calendar.MONDAY,
            "tuesday" to Calendar.TUESDAY,
            "wednesday" to Calendar.WEDNESDAY,
            "thursday" to Calendar.THURSDAY,
            "friday" to Calendar.FRIDAY,
            "saturday" to Calendar.SATURDAY
        )
    }
}
