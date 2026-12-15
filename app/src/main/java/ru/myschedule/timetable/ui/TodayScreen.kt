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
import androidx.compose.material3.TextButton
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
import ru.myschedule.timetable.ui.theme.DesignStyles
import ru.myschedule.timetable.ui.theme.SchedulePalette
import ru.myschedule.timetable.ui.theme.paletteFor
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Composable
fun TodayScreen(
    state: ScheduleState,
    onOpenSettings: () -> Unit,
    onOpenDesigns: () -> Unit,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            val current = LocalDateTime.now()
            now = current
            val nextMinute = current.plusMinutes(1).truncatedTo(ChronoUnit.MINUTES)
            delay(Duration.between(current, nextMinute).toMillis() + 150)
        }
    }

    val palette = paletteFor(state.design)
    val radius = when (state.design) {
        DesignStyles.PREMIUM -> 13.dp
        DesignStyles.GLASS -> 25.dp
        DesignStyles.COLORFUL -> 21.dp
        else -> 19.dp
    }
    val ui = buildDayUi(state, now.toLocalDate(), now.toLocalTime())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.cream)
            .systemBarsPadding()
            .padding(horizontal = 17.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Моё расписание",
                    color = palette.brown,
                    fontSize = if (state.design == DesignStyles.PREMIUM) 25.sp else 23.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = when (state.design) {
                        DesignStyles.PREMIUM -> "ПЛАН НА СЕГОДНЯ"
                        DesignStyles.GLASS -> "Твой день, без лишнего"
                        DesignStyles.COLORFUL -> "Всё по полочкам"
                        else -> "Твой учебный день"
                    },
                    color = palette.beige,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
            }
            TextButton(onClick = onOpenDesigns) {
                Text("Стили", color = palette.brown, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings),
                    contentDescription = "Настройки",
                    tint = palette.brown,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        TodayHeaderCard(ui, palette, state.design, radius)
        Spacer(modifier = Modifier.height(12.dp))
        if (!ui.isSchoolDay) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(radius),
                    color = palette.card,
                ) {
                    Text(
                        text = "Сегодня уроков нет",
                        color = palette.brown,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(ui.lessons) { position, lesson ->
                    LessonCard(lesson, position, palette, state.design, radius)
                    ui.breaksByPosition[position]?.let { breakRow ->
                        BreakLabel(breakRow, palette)
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun TodayHeaderCard(
    ui: DayUi,
    palette: SchedulePalette,
    design: String,
    radius: androidx.compose.ui.unit.Dp,
) {
    val headerColor = when (design) {
        DesignStyles.GLASS -> palette.card.copy(alpha = 0.82f)
        DesignStyles.PREMIUM -> palette.card
        else -> palette.green
    }
    Surface(
        shape = RoundedCornerShape(radius + 3.dp),
        color = headerColor,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = if (design == DesignStyles.GLASS) 5.dp else 1.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text(
                text = ui.dayTitle,
                color = palette.brown,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = ui.dateText,
                color = palette.beige,
                fontSize = 12.sp,
            )
            if (ui.isSchoolDay) {
                Spacer(modifier = Modifier.height(11.dp))
                Text(
                    text = ui.statusLine,
                    color = palette.brown,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            } else {
                Spacer(modifier = Modifier.height(5.dp))
                Text("Свободный день", color = palette.beige, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: LessonRow,
    position: Int,
    palette: SchedulePalette,
    design: String,
    radius: androidx.compose.ui.unit.Dp,
) {
    val background = when {
        lesson.isCurrent -> palette.green
        design == DesignStyles.COLORFUL && position % 2 == 1 -> palette.alternate
        design == DesignStyles.GLASS -> palette.card.copy(alpha = 0.88f)
        else -> palette.card
    }
    Surface(
        shape = RoundedCornerShape(radius),
        color = background,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = if (design == DesignStyles.GLASS) 2.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(if (design == DesignStyles.PREMIUM) 29.dp else 32.dp)
                    .background(
                        color = if (lesson.isCurrent) palette.brown else palette.green,
                        shape = if (design == DesignStyles.PREMIUM) RoundedCornerShape(9.dp) else CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = lesson.number.toString(),
                    color = if (lesson.isCurrent) palette.card else palette.brown,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.name,
                    color = palette.brown,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = lesson.time, color = palette.beige, fontSize = 11.sp)
            }
            when {
                lesson.isCurrent -> LessonTag("Сейчас", palette.brown, palette.card)
                lesson.isNext -> LessonTag("Далее", palette.beige, palette.alternate)
            }
        }
    }
}

@Composable
private fun LessonTag(
    text: String,
    contentColor: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color,
) {
    Surface(shape = RoundedCornerShape(10.dp), color = containerColor) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun BreakLabel(breakRow: BreakRow, palette: SchedulePalette) {
    Text(
        text = breakRow.label(),
        color = palette.beige,
        fontSize = 11.sp,
        modifier = Modifier.padding(start = 45.dp, top = 2.dp, bottom = 2.dp),
    )
}
