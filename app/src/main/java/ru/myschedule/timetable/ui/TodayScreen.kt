package ru.myschedule.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.myschedule.timetable.R
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.logic.BreakRow
import ru.myschedule.timetable.logic.DayUi
import ru.myschedule.timetable.logic.LessonRow
import ru.myschedule.timetable.logic.buildDayUi
import ru.myschedule.timetable.ui.theme.Palette
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Composable
fun TodayScreen(state: ScheduleState, onOpenSettings: () -> Unit) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            val current = LocalDateTime.now()
            now = current
            val nextMinute = current.plusMinutes(1).truncatedTo(ChronoUnit.MINUTES)
            delay(Duration.between(current, nextMinute).toMillis() + 150)
        }
    }

    val ui = buildDayUi(state, now.toLocalDate(), now.toLocalTime())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.cream)
            .systemBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Моё расписание",
                color = Palette.brown,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onOpenSettings) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings),
                    contentDescription = "Настройки",
                    tint = Palette.brown,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TodayHeaderCard(ui)
        Spacer(modifier = Modifier.height(12.dp))
        if (!ui.isSchoolDay) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Сегодня уроков нет",
                    color = Palette.brown,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(ui.lessons) { position, lesson ->
                    LessonCard(lesson)
                    ui.breaksByPosition[position]?.let { breakRow ->
                        BreakLabel(breakRow)
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun TodayHeaderCard(ui: DayUi) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = ui.dayTitle,
                color = Palette.brown,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = ui.dateText, color = Palette.beige, fontSize = 13.sp)
            if (ui.isSchoolDay) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = ui.statusLine, color = Palette.brown, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun LessonCard(lesson: LessonRow) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (lesson.isCurrent) Palette.green else Palette.card,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = if (lesson.isCurrent) Palette.brown else Palette.green,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = lesson.number.toString(),
                    color = if (lesson.isCurrent) Palette.cream else Palette.brown,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.name,
                    color = Palette.brown,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = lesson.time, color = Palette.beige, fontSize = 12.sp)
            }
            when {
                lesson.isCurrent -> LessonTag("Сейчас", Palette.brown, Palette.cream)
                lesson.isNext -> LessonTag("Далее", Palette.beige, Palette.card)
            }
        }
    }
}

@Composable
private fun LessonTag(text: String, contentColor: androidx.compose.ui.graphics.Color, containerColor: androidx.compose.ui.graphics.Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = containerColor) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun BreakLabel(breakRow: BreakRow) {
    Text(
        text = breakRow.label(),
        color = Palette.beige,
        fontSize = 12.sp,
        modifier = Modifier.padding(start = 46.dp, top = 2.dp, bottom = 2.dp),
    )
}
