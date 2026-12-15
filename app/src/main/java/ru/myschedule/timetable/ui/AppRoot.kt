package ru.myschedule.timetable.ui

import androidx.compose.runtime.Composable
import ru.myschedule.timetable.Screen
import ru.myschedule.timetable.data.ScheduleRepository
import ru.myschedule.timetable.data.ScheduleState

@Composable
fun AppRoot(
    state: ScheduleState,
    repository: ScheduleRepository,
    screen: Screen,
    onScreenChange: (Screen) -> Unit,
    onAction: (suspend () -> Unit) -> Unit,
) {
    when (screen) {
        Screen.Today -> TodayScreen(
            state = state,
            onOpenSettings = { onScreenChange(Screen.Settings) },
            onOpenDesigns = { onScreenChange(Screen.Designs) },
        )
        Screen.Designs -> DesignGalleryScreen(
            currentDesign = state.design,
            onBack = { onScreenChange(Screen.Today) },
            onSelectDesign = { design ->
                onAction { repository.setDesign(design) }
                onScreenChange(Screen.Today)
            },
        )
        Screen.Settings -> SettingsScreen(
            state = state,
            onBack = { onScreenChange(Screen.Today) },
            onOpenDay = { dayIndex -> onScreenChange(Screen.DayEdit(dayIndex)) },
            onWidgetSizeChange = { value -> onAction { repository.setWidgetSize(value) } },
            onShowSeventhChange = { value -> onAction { repository.setShowSeventh(value) } },
            onSlotTimeChange = { slotIndex, isStart, time ->
                onAction {
                    repository.setSlotTime(
                        slotIndex,
                        if (isStart) time else null,
                        if (isStart) null else time,
                    )
                }
            },
        )
        is Screen.DayEdit -> DayEditScreen(
            state = state,
            dayIndex = screen.dayIndex,
            onBack = { onScreenChange(Screen.Settings) },
            onLessonsChanged = { dayIndex, lessons -> onAction { repository.setDay(dayIndex, lessons) } },
            onResetDay = { dayIndex -> onAction { repository.resetDay(dayIndex) } },
        )
    }
}
