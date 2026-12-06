package ru.myschedule.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.delay
import ru.myschedule.timetable.R
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.data.Slot
import ru.myschedule.timetable.logic.RU_DAY_NAMES
import ru.myschedule.timetable.ui.theme.Palette

@Composable
fun DayEditScreen(
    state: ScheduleState,
    dayIndex: Int,
    onBack: () -> Unit,
    onLessonsChanged: (Int, List<String>) -> Unit,
    onResetDay: (Int) -> Unit,
) {
    val lessons = remember(dayIndex) {
        mutableStateListOf<String>().apply { addAll(state.days.getOrElse(dayIndex) { emptyList() }) }
    }

    LaunchedEffect(dayIndex) {
        snapshotFlow { lessons.toList() }
            .drop(1)
            .collectLatest { list ->
                delay(350)
                onLessonsChanged(dayIndex, list)
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.cream)
            .systemBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Назад",
                        tint = Palette.brown,
                    )
                }
                Column {
                    Text(
                        text = RU_DAY_NAMES[dayIndex],
                        color = Palette.brown,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Названия предметов. Время уроков задаётся в разделе «Время уроков»",
                        color = Palette.beige,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        items(lessons.size) { index ->
            LessonEditRow(
                number = index + 1,
                slot = state.slots.getOrNull(index),
                name = lessons[index],
                onNameChange = { lessons[index] = it },
                onRemove = { lessons.removeAt(index) },
            )
        }
        item {
            if (lessons.size < ScheduleState.MAX_LESSONS) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Palette.green,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { lessons.add("Новый урок") },
                ) {
                    Text(
                        text = "+ Добавить урок",
                        color = Palette.brown,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 12.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            } else {
                Text(
                    text = "Максимум уроков в дне: ${ScheduleState.MAX_LESSONS}",
                    color = Palette.beige,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
        if (!state.showSeventh && lessons.size == ScheduleState.MAX_LESSONS) {
            item {
                Text(
                    text = "Седьмой урок скрыт в настройках и не отображается в виджете",
                    color = Palette.beige,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
        item {
            TextButton(onClick = {
                onResetDay(dayIndex)
                lessons.clear()
                lessons.addAll(ScheduleState.DEFAULT_DAYS[dayIndex])
            }) {
                Text(
                    text = "Сбросить этот день",
                    color = Palette.beige,
                    fontSize = 13.sp,
                )
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun LessonEditRow(
    number: Int,
    slot: Slot?,
    name: String,
    onNameChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.width(44.dp)) {
                Text(
                    text = number.toString(),
                    color = Palette.brown,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (slot != null) {
                    Text(
                        text = slot.label().split("–").first(),
                        color = Palette.beige,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = slot.label().split("–").last(),
                        color = Palette.beige,
                        fontSize = 11.sp,
                    )
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(color = Palette.brown, fontSize = 14.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Palette.brown,
                    unfocusedBorderColor = Palette.green,
                    cursorColor = Palette.brown,
                    focusedTextColor = Palette.brown,
                    unfocusedTextColor = Palette.brown,
                ),
            )
            IconButton(onClick = onRemove) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = "Удалить урок",
                    tint = Palette.beige,
                )
            }
        }
    }
}
