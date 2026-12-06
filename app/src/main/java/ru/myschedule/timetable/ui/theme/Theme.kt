package ru.myschedule.timetable.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Palette {
    val cream = Color(0xFFFFF1DC)
    val card = Color(0xFFFFFFFF)
    val brown = Color(0xFF60452D)
    val beige = Color(0xFF987653)
    val green = Color(0xFFDDECCF)
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.brown,
            onPrimary = Palette.cream,
            primaryContainer = Palette.green,
            onPrimaryContainer = Palette.brown,
            secondary = Palette.beige,
            onSecondary = Palette.card,
            secondaryContainer = Palette.green,
            onSecondaryContainer = Palette.brown,
            background = Palette.cream,
            onBackground = Palette.brown,
            surface = Palette.card,
            onSurface = Palette.brown,
            surfaceVariant = Palette.green,
            onSurfaceVariant = Palette.brown,
            outline = Palette.beige,
        ),
        content = content,
    )
}
