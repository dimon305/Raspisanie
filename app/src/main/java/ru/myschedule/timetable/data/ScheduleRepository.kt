package ru.myschedule.timetable.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.time.LocalTime

private val Context.dataStore by preferencesDataStore(name = "schedule")

class ScheduleRepository(private val context: Context) {

    private object Keys {
        fun day(index: Int) = stringPreferencesKey("day_$index")
        val slots = stringPreferencesKey("slots")
        val showSeventh = booleanPreferencesKey("show_seventh")
        val widgetSize = stringPreferencesKey("widget_size")
        val design = stringPreferencesKey("design_style")
    }

    val state: Flow<ScheduleState> = context.dataStore.data.map { prefs -> decode(prefs) }

    suspend fun stateOnce(): ScheduleState = state.first()

    suspend fun setDay(dayIndex: Int, lessons: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.day(dayIndex)] = encodeList(lessons)
        }
    }

    suspend fun resetDay(dayIndex: Int) {
        setDay(dayIndex, ScheduleState.DEFAULT_DAYS[dayIndex])
    }

    suspend fun setSlotTime(slotIndex: Int, start: LocalTime?, end: LocalTime?) {
        context.dataStore.edit { prefs ->
            val current = decodeSlots(prefs[Keys.slots]).ifEmpty { ScheduleState.DEFAULT_SLOTS }
            if (slotIndex in current.indices) {
                val updated = current.mapIndexed { index, slot ->
                    if (index == slotIndex) {
                        Slot(start ?: slot.start, end ?: slot.end)
                    } else {
                        slot
                    }
                }
                prefs[Keys.slots] = encodeSlots(updated)
            }
        }
    }

    suspend fun setShowSeventh(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.showSeventh] = value }
    }

    suspend fun setWidgetSize(value: String) {
        context.dataStore.edit { prefs -> prefs[Keys.widgetSize] = value }
    }

    suspend fun setDesign(value: String) {
        val safeValue = when (value) {
            ScheduleState.DESIGN_GLASS,
            ScheduleState.DESIGN_PREMIUM,
            ScheduleState.DESIGN_COLORFUL -> value
            else -> ScheduleState.DESIGN_SOFT
        }
        context.dataStore.edit { prefs -> prefs[Keys.design] = safeValue }
    }

    private fun decode(prefs: Preferences): ScheduleState {
        val days = (0 until 5).map { index ->
            decodeList(prefs[Keys.day(index)]).ifEmpty { ScheduleState.DEFAULT_DAYS[index] }
        }
        val slots = decodeSlots(prefs[Keys.slots]).let { parsed ->
            if (parsed.size == ScheduleState.DEFAULT_SLOTS.size) parsed else ScheduleState.DEFAULT_SLOTS
        }
        val design = when (prefs[Keys.design]) {
            ScheduleState.DESIGN_GLASS,
            ScheduleState.DESIGN_PREMIUM,
            ScheduleState.DESIGN_COLORFUL -> prefs[Keys.design]!!
            else -> ScheduleState.DESIGN_SOFT
        }
        return ScheduleState(
            days = days,
            slots = slots,
            showSeventh = prefs[Keys.showSeventh] ?: true,
            widgetSize = prefs[Keys.widgetSize] ?: ScheduleState.SIZE_AUTO,
            design = design,
        )
    }

    private fun encodeList(values: List<String>): String {
        val array = JSONArray()
        values.forEach { array.put(it) }
        return array.toString()
    }

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { array.optString(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeSlots(slots: List<Slot>): String {
        val array = JSONArray()
        slots.forEach { slot ->
            array.put("${formatTime(slot.start)}|${formatTime(slot.end)}")
        }
        return array.toString()
    }

    private fun decodeSlots(raw: String?): List<Slot> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val parts = array.optString(index).split("|")
                if (parts.size == 2) {
                    Slot(LocalTime.parse(parts[0]), LocalTime.parse(parts[1]))
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
