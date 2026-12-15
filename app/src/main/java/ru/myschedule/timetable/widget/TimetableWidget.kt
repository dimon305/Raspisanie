package ru.myschedule.timetable.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.text.TextAlign
import androidx.glance.unit.ColorProvider
import ru.myschedule.timetable.MainActivity
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.data.ScheduleRepository
import ru.myschedule.timetable.logic.BreakRow
import ru.myschedule.timetable.logic.DayUi
import ru.myschedule.timetable.logic.LessonRow
import ru.myschedule.timetable.logic.buildDayUi
import ru.myschedule.timetable.ui.theme.DesignStyles
import ru.myschedule.timetable.ui.theme.SchedulePalette
import ru.myschedule.timetable.ui.theme.paletteFor
import java.time.LocalDate
import java.time.LocalTime

class TimetableWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(160.dp, 100.dp),
            DpSize(240.dp, 170.dp),
            DpSize(320.dp, 240.dp),
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = ScheduleRepository(context).stateOnce()
        val dayUi = buildDayUi(state, LocalDate.now(), LocalTime.now())
        val palette = paletteFor(state.design)
        val corner = when (state.design) {
            DesignStyles.PREMIUM -> 12.dp
            DesignStyles.GLASS -> 26.dp
            DesignStyles.COLORFUL -> 23.dp
            else -> 19.dp
        }
        provideContent {
            val size = LocalSize.current
            val compact = when (state.widgetSize) {
                ScheduleState.SIZE_COMPACT -> true
                ScheduleState.SIZE_EXPANDED -> false
                else -> size.width < 230.dp
            }
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(palette.cream))
                    .cornerRadius(corner)
                    .clickable(actionStartActivity<MainActivity>())
            ) {
                if (compact) CompactContent(dayUi, palette)
                else ExpandedContent(dayUi, palette, state.design)
            }
        }
    }
}

@Composable
private fun CompactContent(ui: DayUi, palette: SchedulePalette) {
    Column(modifier = GlanceModifier.fillMaxSize().padding(11.dp)) {
        Text(
            text = if (ui.isSchoolDay) "${ui.dayTitle} · ${ui.dateText}" else ui.dayTitle,
            style = TextStyle(color = ColorProvider(palette.beige), fontSize = 10.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(5.dp))
        if (!ui.isSchoolDay) {
            Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Сегодня уроков нет",
                    style = TextStyle(
                        color = ColorProvider(palette.brown),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        } else {
            val focus = ui.lessons.firstOrNull { it.isCurrent }
                ?: ui.lessons.firstOrNull { it.isNext }
                ?: ui.lessons.last()
            val tag = when {
                focus.isCurrent -> "Сейчас"
                focus.isNext -> "Далее"
                else -> "Урок ${focus.number}"
            }
            Text(
                text = tag,
                style = TextStyle(color = ColorProvider(palette.beige), fontSize = 10.sp, fontWeight = FontWeight.Bold),
            )
            Text(
                text = focus.name,
                style = TextStyle(color = ColorProvider(palette.brown), fontSize = 15.sp, fontWeight = FontWeight.Bold),
                maxLines = 2,
            )
            Text(
                text = focus.time,
                style = TextStyle(color = ColorProvider(palette.beige), fontSize = 11.sp),
            )
            Spacer(modifier = GlanceModifier.height(5.dp))
            Text(
                text = ui.statusLine,
                style = TextStyle(color = ColorProvider(palette.brown), fontSize = 10.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ExpandedContent(ui: DayUi, palette: SchedulePalette, design: String) {
    Column(modifier = GlanceModifier.fillMaxSize().padding(10.dp)) {
        Text(
            text = ui.dayTitle,
            style = TextStyle(color = ColorProvider(palette.brown), fontSize = 14.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        Text(
            text = if (ui.isSchoolDay) "${ui.dateText} · ${ui.statusLine}" else ui.statusLine,
            style = TextStyle(color = ColorProvider(palette.beige), fontSize = 10.sp),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(6.dp))
        if (!ui.isSchoolDay) {
            Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Сегодня уроков нет",
                    style = TextStyle(
                        color = ColorProvider(palette.brown),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                ui.lessons.forEachIndexed { position, lesson ->
                    item { LessonRowItem(lesson, palette, design, position) }
                    ui.breaksByPosition[position]?.let { breakRow ->
                        item { BreakRowItem(breakRow, palette) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonRowItem(lesson: LessonRow, palette: SchedulePalette, design: String, position: Int) {
    val rowColor = when {
        lesson.isCurrent -> palette.green
        design == DesignStyles.COLORFUL && position % 2 == 1 -> palette.alternate
        else -> palette.card
    }
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(ColorProvider(rowColor))
            .cornerRadius(if (design == DesignStyles.PREMIUM) 8.dp else 11.dp)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = lesson.number.toString(),
            style = TextStyle(
                color = ColorProvider(if (lesson.isCurrent) palette.brown else palette.beige),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
            modifier = GlanceModifier.width(18.dp),
        )
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = lesson.name,
                style = TextStyle(color = ColorProvider(palette.brown), fontSize = 12.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
            )
            Text(
                text = lesson.time,
                style = TextStyle(color = ColorProvider(palette.beige), fontSize = 10.sp),
            )
        }
        when {
            lesson.isCurrent -> Text(
                text = "Сейчас",
                style = TextStyle(color = ColorProvider(palette.brown), fontSize = 10.sp, fontWeight = FontWeight.Bold),
            )
            lesson.isNext -> Text(
                text = "Далее",
                style = TextStyle(color = ColorProvider(palette.beige), fontSize = 10.sp),
            )
        }
    }
}

@Composable
private fun BreakRowItem(breakRow: BreakRow, palette: SchedulePalette) {
    Row(modifier = GlanceModifier.fillMaxWidth().padding(start = 18.dp, top = 1.dp, bottom = 1.dp)) {
        Text(
            text = breakRow.label(),
            style = TextStyle(color = ColorProvider(palette.beige), fontSize = 9.sp),
            maxLines = 1,
        )
    }
}
