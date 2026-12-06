package ru.myschedule.timetable.logic

import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.data.Slot
import ru.myschedule.timetable.data.formatTime
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class LessonRow(
    val slot: Int,
    val number: Int,
    val name: String,
    val start: LocalTime,
    val end: LocalTime,
    val isCurrent: Boolean,
    val isNext: Boolean,
) {
    val time: String get() = "${formatTime(start)}–${formatTime(end)}"
}

data class BreakRow(
    val afterLesson: Int,
    val durationMinutes: Int,
    val place: String?,
    val isNow: Boolean,
) {
    fun label(): String {
        val placePart = place?.let { " · $it" } ?: ""
        return "Перемена · $durationMinutes мин$placePart"
    }
}

data class DayUi(
    val isSchoolDay: Boolean,
    val dayTitle: String,
    val dateText: String,
    val lessons: List<LessonRow>,
    val breaksByPosition: Map<Int, BreakRow>,
    val currentLessonNumber: Int?,
    val nextLessonNumber: Int?,
    val currentBreakAfter: Int?,
    val statusLine: String,
)

val RU_DAY_NAMES = listOf(
    "Понедельник",
    "Вторник",
    "Среда",
    "Четверг",
    "Пятница",
    "Суббота",
    "Воскресенье",
)

private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))

private fun breakPlace(afterLesson: Int): String? = when (afterLesson) {
    3 -> "Столовая начальных классов"
    4 -> "Столовая старших классов"
    else -> null
}

private fun ceilMinutes(duration: Duration): Int = ((duration.seconds + 59) / 60).toInt()

fun buildDayUi(state: ScheduleState, date: LocalDate, now: LocalTime): DayUi {
    val dayIndex = date.dayOfWeek.value - 1
    val dayTitle = RU_DAY_NAMES[dayIndex]
    val dateText = date.format(DATE_FORMAT)
    val noSchool = DayUi(
        isSchoolDay = false,
        dayTitle = dayTitle,
        dateText = dateText,
        lessons = emptyList(),
        breaksByPosition = emptyMap(),
        currentLessonNumber = null,
        nextLessonNumber = null,
        currentBreakAfter = null,
        statusLine = "Сегодня уроков нет",
    )

    if (dayIndex >= 5) return noSchool

    val pairs = state.activeDayLessons(dayIndex)
    if (pairs.isEmpty()) return noSchool

    var currentLessonNumber: Int? = null
    var nextLessonNumber: Int? = null
    var currentBreakAfter: Int? = null
    val lessons = mutableListOf<LessonRow>()
    val breaks = mutableMapOf<Int, BreakRow>()

    pairs.forEachIndexed { position, (slot, name) ->
        if (slot >= state.slots.size) return@forEachIndexed
        val lessonSlot: Slot = state.slots[slot]
        val isCurrent = !now.isBefore(lessonSlot.start) && now.isBefore(lessonSlot.end)
        if (isCurrent) currentLessonNumber = position + 1

        val next = pairs.getOrNull(position + 1)
        val nextSlot = next?.let { if (it.first < state.slots.size) state.slots[it.first] else null }

        if (nextLessonNumber == null && now.isBefore(lessonSlot.start)) {
            nextLessonNumber = position + 1
        }

        lessons += LessonRow(
            slot = slot,
            number = position + 1,
            name = name,
            start = lessonSlot.start,
            end = lessonSlot.end,
            isCurrent = isCurrent,
            isNext = isCurrent.not() && nextLessonNumber == position + 1,
        )

        val followingStart = nextSlot?.start
        if (followingStart != null && lessonSlot.end.isBefore(followingStart)) {
            val isBreakNow = !now.isBefore(lessonSlot.end) && now.isBefore(followingStart)
            if (isBreakNow) {
                currentBreakAfter = position + 1
                if (nextLessonNumber == null) nextLessonNumber = position + 2
            }
            breaks[position] = BreakRow(
                afterLesson = position + 1,
                durationMinutes = Duration.between(lessonSlot.end, followingStart).toMinutes().toInt(),
                place = breakPlace(position + 1),
                isNow = isBreakNow,
            )
        }
    }

    val statusLine = when {
        currentLessonNumber != null -> {
            val lesson = lessons.first { it.number == currentLessonNumber }
            "До конца урока: ${ceilMinutes(Duration.between(now, lesson.end))} мин"
        }
        currentBreakAfter != null -> {
            val next = lessons.firstOrNull { it.number == nextLessonNumber }
            if (next != null) {
                "Перемена · до начала урока ${ceilMinutes(Duration.between(now, next.start))} мин"
            } else {
                "Перемена"
            }
        }
        nextLessonNumber != null -> {
            val next = lessons.first { it.number == nextLessonNumber }
            "До начала урока: ${ceilMinutes(Duration.between(now, next.start))} мин"
        }
        else -> "Уроки на сегодня закончились"
    }

    return DayUi(
        isSchoolDay = true,
        dayTitle = dayTitle,
        dateText = dateText,
        lessons = lessons,
        breaksByPosition = breaks,
        currentLessonNumber = currentLessonNumber,
        nextLessonNumber = nextLessonNumber,
        currentBreakAfter = currentBreakAfter,
        statusLine = statusLine,
    )
}
