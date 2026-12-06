package ru.myschedule.timetable

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.logic.buildDayUi
import java.time.LocalDate
import java.time.LocalTime

class ScheduleLogicTest {

    private val monday: LocalDate = LocalDate.of(2024, 11, 18)
    private val saturday: LocalDate = LocalDate.of(2024, 11, 16)

    @Test
    fun weekendHasNoLessons() {
        val ui = buildDayUi(ScheduleState.default(), saturday, LocalTime.of(10, 0))
        assertFalse(ui.isSchoolDay)
        assertEquals("Сегодня уроков нет", ui.statusLine)
        assertEquals("Суббота", ui.dayTitle)
    }

    @Test
    fun currentLessonIsHighlighted() {
        val ui = buildDayUi(ScheduleState.default(), monday, LocalTime.of(10, 0))
        assertTrue(ui.isSchoolDay)
        assertEquals(2, ui.currentLessonNumber)
        assertEquals("Русский язык", ui.lessons.first { it.number == 2 }.name)
        assertTrue(ui.lessons.first { it.number == 2 }.isCurrent)
        assertTrue(ui.statusLine.startsWith("До конца урока"))
    }

    @Test
    fun breakBetweenLessonsIsDetected() {
        val ui = buildDayUi(ScheduleState.default(), monday, LocalTime.of(10, 35))
        assertEquals(2, ui.currentBreakAfter)
        assertEquals(3, ui.nextLessonNumber)
        val breakRow = ui.breaksByPosition[1]!!
        assertEquals(10, breakRow.durationMinutes)
        assertNull(breakRow.place)
        assertTrue(breakRow.isNow)
    }

    @Test
    fun lunchBreaksHaveCanteenLabels() {
        val ui = buildDayUi(ScheduleState.default(), monday, LocalTime.of(11, 30))
        assertEquals("Столовая начальных классов", ui.breaksByPosition[2]!!.place)
        assertEquals("Столовая старших классов", ui.breaksByPosition[3]!!.place)
    }

    @Test
    fun beforeFirstLessonShowsCountdown() {
        val ui = buildDayUi(ScheduleState.default(), monday, LocalTime.of(8, 30))
        assertEquals(1, ui.nextLessonNumber)
        assertTrue(ui.statusLine.contains("До начала урока"))
        assertEquals(30, ui.statusLine.filter { it.isDigit() }.toInt())
    }

    @Test
    fun afterLastLessonIsFinished() {
        val ui = buildDayUi(ScheduleState.default(), monday, LocalTime.of(16, 0))
        assertNull(ui.currentLessonNumber)
        assertNull(ui.nextLessonNumber)
        assertEquals("Уроки на сегодня закончились", ui.statusLine)
    }

    @Test
    fun seventhLessonHiddenWhenDisabled() {
        val state = ScheduleState.default().copy(showSeventh = false)
        val wednesday = LocalDate.of(2024, 11, 20)
        val ui = buildDayUi(state, wednesday, LocalTime.of(10, 0))
        assertEquals(6, ui.lessons.size)
        val stateWithSeventh = ScheduleState.default()
        val uiWithSeventh = buildDayUi(stateWithSeventh, wednesday, LocalTime.of(10, 0))
        assertEquals(7, uiWithSeventh.lessons.size)
        assertEquals("Психология", uiWithSeventh.lessons.last().name)
    }
}
