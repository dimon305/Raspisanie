package ru.myschedule.timetable.data

import java.time.LocalTime
import java.time.format.DateTimeFormatter

val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun formatTime(time: LocalTime): String = time.format(TIME_FORMAT)

data class Slot(val start: LocalTime, val end: LocalTime) {
    fun label(): String = "${formatTime(start)}–${formatTime(end)}"
}

data class ScheduleState(
    val days: List<List<String>>,
    val slots: List<Slot>,
    val showSeventh: Boolean,
    val widgetSize: String,
) {
    val lessonLimit: Int get() = if (showSeventh) MAX_LESSONS else MAX_LESSONS - 1

    fun activeDayLessons(dayIndex: Int): List<Pair<Int, String>> =
        days.getOrElse(dayIndex) { emptyList() }
            .mapIndexedNotNull { index, name ->
                if (index < lessonLimit && name.isNotBlank()) index to name else null
            }

    companion object {
        const val MAX_LESSONS = 7
        const val SIZE_AUTO = "auto"
        const val SIZE_COMPACT = "compact"
        const val SIZE_EXPANDED = "expanded"

        val DEFAULT_DAYS: List<List<String>> = listOf(
            listOf(
                "Разговоры о важном",
                "Русский язык",
                "Математика",
                "География",
                "Русский язык",
                "История",
            ),
            listOf(
                "История",
                "Литература",
                "Английский язык",
                "Труд",
                "Математика",
                "Русский язык",
            ),
            listOf(
                "Математика",
                "ИЗО",
                "Литература",
                "Биология",
                "Музыка",
                "Физкультура",
                "Психология",
            ),
            listOf(
                "Труд",
                "Английский язык",
                "Математика",
                "Русский язык",
                "Физкультура",
                "Финансовая грамотность",
            ),
            listOf(
                "Математика",
                "Литература",
                "Русский язык",
                "Английский язык",
                "Физкультура",
                "История",
            ),
        )

        val DEFAULT_SLOTS: List<Slot> = listOf(
            Slot(LocalTime.of(9, 0), LocalTime.of(9, 40)),
            Slot(LocalTime.of(9, 50), LocalTime.of(10, 30)),
            Slot(LocalTime.of(10, 40), LocalTime.of(11, 20)),
            Slot(LocalTime.of(11, 40), LocalTime.of(12, 20)),
            Slot(LocalTime.of(12, 35), LocalTime.of(13, 15)),
            Slot(LocalTime.of(13, 30), LocalTime.of(14, 10)),
            Slot(LocalTime.of(14, 20), LocalTime.of(15, 0)),
        )

        fun default(): ScheduleState = ScheduleState(DEFAULT_DAYS, DEFAULT_SLOTS, true, SIZE_AUTO)
    }
}
