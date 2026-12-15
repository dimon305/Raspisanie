package ru.myschedule.timetable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import ru.myschedule.timetable.data.ScheduleRepository
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.ui.AppRoot
import ru.myschedule.timetable.ui.theme.AppTheme
import ru.myschedule.timetable.widget.WidgetUpdater

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val repository = remember { ScheduleRepository(applicationContext) }
            val state by repository.state.collectAsState(initial = ScheduleState.default())
            val scope = rememberCoroutineScope()
            var screen by remember { mutableStateOf<Screen>(Screen.Today) }

            val onAction: (suspend () -> Unit) -> Unit = { block ->
                scope.launch {
                    block()
                    WidgetUpdater.refresh(applicationContext)
                }
            }

            AppTheme(design = state.design) {
                AppRoot(
                    state = state,
                    repository = repository,
                    screen = screen,
                    onScreenChange = { screen = it },
                    onAction = onAction,
                )
            }
        }
    }
}

sealed interface Screen {
    data object Today : Screen
    data object Settings : Screen
    data object Designs : Screen
    data class DayEdit(val dayIndex: Int) : Screen
}
