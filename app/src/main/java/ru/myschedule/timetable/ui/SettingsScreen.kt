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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.myschedule.timetable.R
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.data.Slot
import ru.myschedule.timetable.data.formatTime
import ru.myschedule.timetable.logic.RU_DAY_NAMES
import ru.myschedule.timetable.ui.theme.Palette
import java.time.LocalTime

private data class TimeEditRequest(val slotIndex: Int, val isStart: Boolean)

@Composable
fun SettingsScreen(
    state: ScheduleState,
    onBack: () -> Unit,
    onOpenDay: (Int) -> Unit,
    onWidgetSizeChange: (String) -> Unit,
    onShowSeventhChange: (Boolean) -> Unit,
    onSlotTimeChange: (Int, Boolean, LocalTime) -> Unit,
) {
    var timeEdit by remember { mutableStateOf<TimeEditRequest?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.cream)
            .systemBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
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
                Text(
                    text = "Настройки",
                    color = Palette.brown,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        item {
            SectionCard(title = "Размер виджета") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SizeChip("Авто", ScheduleState.SIZE_AUTO, state.widgetSize, onWidgetSizeChange, Modifier.weight(1f))
                    SizeChip("Компактный", ScheduleState.SIZE_COMPACT, state.widgetSize, onWidgetSizeChange, Modifier.weight(1f))
                    SizeChip("Расширенный", ScheduleState.SIZE_EXPANDED, state.widgetSize, onWidgetSizeChange, Modifier.weight(1f))
                }
            }
        }
        item {
            SectionCard(title = "Уроки") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Седьмой урок", color = Palette.brown, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Показывать седьмой урок в расписании",
                            color = Palette.beige,
                            fontSize = 12.sp,
                        )
                    }
                    Switch(
                        checked = state.showSeventh,
                        onCheckedChange = onShowSeventhChange,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Palette.green,
                            checkedBorderColor = Palette.beige,
                            checkedThumbColor = Palette.brown,
                            uncheckedTrackColor = Palette.card,
                            uncheckedBorderColor = Palette.beige,
                            uncheckedThumbColor = Palette.beige,
                        ),
                    )
                }
            }
        }
        item {
            SectionCard(title = "Время уроков") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.slots.forEachIndexed { index, slot ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Урок ${index + 1}",
                                color = Palette.brown,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f),
                            )
                            TimeButton(time = slot.start) { timeEdit = TimeEditRequest(index, true) }
                            Text(text = "–", color = Palette.beige, fontSize = 14.sp)
                            TimeButton(time = slot.end) { timeEdit = TimeEditRequest(index, false) }
                        }
                    }
                }
            }
        }
        item {
            SectionCard(title = "Расписание по дням") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0 until 5).forEach { dayIndex ->
                        val lessons = state.days.getOrElse(dayIndex) { emptyList() }
                        val count = lessons.countIndexed(state)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Palette.green,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDay(dayIndex) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = RU_DAY_NAMES[dayIndex],
                                        color = Palette.brown,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = if (count == 0) "Уроков нет" else "Уроков: $count",
                                        color = Palette.brown.copy(alpha = 0.6f),
                                        fontSize = 12.sp,
                                    )
                                }
                                Text(text = "›", color = Palette.brown, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    timeEdit?.let { request ->
        val slot: Slot? = state.slots.getOrNull(request.slotIndex)
        val initial = if (request.isStart) slot?.start else slot?.end
        if (initial != null) {
            EditTimeDialog(
                title = if (request.isStart) "Начало урока ${request.slotIndex + 1}" else "Конец урока ${request.slotIndex + 1}",
                initial = initial,
                onDismiss = { timeEdit = null },
                onConfirm = { newTime ->
                    onSlotTimeChange(request.slotIndex, request.isStart, newTime)
                    timeEdit = null
                },
            )
        }
    }
}

private fun List<String>.countIndexed(state: ScheduleState): Int =
    mapIndexedNotNull { index, name -> if (index < state.lessonLimit && name.isNotBlank()) name else null }.size

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = title.uppercase(),
                color = Palette.beige,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SizeChip(
    label: String,
    value: String,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = selected == value
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Palette.green else Palette.cream,
        modifier = modifier.clickable { onSelect(value) },
    ) {
        Text(
            text = label,
            color = Palette.brown,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun TimeButton(time: LocalTime, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Palette.green,
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = formatTime(time),
            color = Palette.brown,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun EditTimeDialog(
    title: String,
    initial: LocalTime,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
) {
    val pickerState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, color = Palette.brown, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = { TimePicker(state = pickerState) },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(pickerState.hour, pickerState.minute)) }) {
                Text("Готово", color = Palette.brown)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Palette.beige)
            }
        },
    )
}
