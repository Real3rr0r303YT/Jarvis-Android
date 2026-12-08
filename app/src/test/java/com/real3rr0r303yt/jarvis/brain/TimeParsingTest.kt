package com.real3rr0r303yt.jarvis.brain

import com.real3rr0r303yt.jarvis.brain.model.JarvisAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeParsingTest {

    @Test fun durations() {
        assertEquals(300, TimeParsing.durationSeconds("timer 5 minuten"))
        assertEquals(5400, TimeParsing.durationSeconds("set a timer for 1h 30min"))
        assertEquals(90, TimeParsing.durationSeconds("timer 90 sekunden"))
        assertEquals(600, TimeParsing.durationSeconds("timer 10"))
        assertNull(TimeParsing.durationSeconds("timer"))
        assertNull(TimeParsing.durationSeconds("timer 30 stunden"))
    }

    @Test fun clockTimes() {
        assertEquals(7 to 30, TimeParsing.clockTime("wecker um 7:30"))
        assertEquals(6 to 45, TimeParsing.clockTime("weck mich um 6.45 uhr"))
        assertEquals(19 to 0, TimeParsing.clockTime("alarm at 7 pm"))
        assertEquals(0 to 15, TimeParsing.clockTime("alarm 12:15 am"))
        assertNull(TimeParsing.clockTime("wecker um 25 uhr"))
        assertNull(TimeParsing.clockTime("wecker"))
    }

    @Test fun parserRoutesClockCommands() {
        val p = IntentParser()
        assertEquals(listOf(JarvisAction.SetTimer(300)), p.parse("starte timer 5 minuten").actions)
        assertEquals(listOf(JarvisAction.SetAlarm(7, 30)), p.parse("stell den wecker auf 7:30").actions)
        assertEquals(listOf(JarvisAction.SetAlarm(19, 0)), p.parse("wake me at 7 pm").actions)
    }
}
