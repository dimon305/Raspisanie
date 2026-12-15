package ru.myschedule.timetable.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

data class SchedulePalette(
    val cream: Color,
    val card: Color,
    val brown: Color,
    val beige: Color,
    val green: Color,
    val alternate: Color,
)

object DesignStyles {
    const val SOFT = "soft"
    const val GLASS = "glass"
    const val PREMIUM = "premium"
    const val COLORFUL = "colorful"

    data class Option(val id: String, val title: String, val subtitle: String)

    val options = listOf(
        Option(SOFT, "Soft Minimal", "Тёплый, спокойный и уютный"),
        Option(GLASS, "Liquid Glass", "Воздушные поверхности и холодные оттенки"),
        Option(PREMIUM, "Modern Premium", "Строгая типографика и чистая сетка"),
        Option(COLORFUL, "Colorful Modern", "Пастельные акценты и живые карточки"),
    )
}

object Palette {
    val cream = Color(0xFFFFF1DC)
    val card = Color(0xFFFFFFFF)
    val brown = Color(0xFF60452D)
    val beige = Color(0xFF987653)
    val green = Color(0xFFDDECCF)
}

fun paletteFor(design: String): SchedulePalette = when (design) {
    DesignStyles.GLASS -> SchedulePalette(
        cream = Color(0xFFEAF1F4),
        card = Color(0xFFF9FCFD),
        brown = Color(0xFF253B48),
        beige = Color(0xFF718B98),
        green = Color(0xFFD1E8EA),
        alternate = Color(0xFFE5F0F3),
    )
    DesignStyles.PREMIUM -> SchedulePalette(
        cream = Color(0xFFF2F0EA),
        card = Color(0xFFFFFEFA),
        brown = Color(0xFF292B2D),
        beige = Color(0xFF85847D),
        green = Color(0xFFE2DFD3),
        alternate = Color(0xFFF6F4EE),
    )
    DesignStyles.COLORFUL -> SchedulePalette(
        cream = Color(0xFFF8F0F4),
        card = Color(0xFFFFFFFF),
        brown = Color(0xFF493A52),
        beige = Color(0xFF907B9A),
        green = Color(0xFFE7DDF2),
        alternate = Color(0xFFFCE8DE),
    )
    else -> SchedulePalette(
        cream = Palette.cream,
        card = Palette.card,
        brown = Palette.brown,
        beige = Palette.beige,
        green = Palette.green,
        alternate = Color(0xFFFFFAF2),
    )
}

@Composable
fun AppTheme(
    design: String = DesignStyles.SOFT,
    content: @Composable () -> Unit,
) {
    val colors = paletteFor(design)
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = colors.brown,
            onPrimary = colors.card,
            primaryContainer = colors.green,
            onPrimaryContainer = colors.brown,
            secondary = colors.beige,
            onSecondary = colors.card,
            secondaryContainer = colors.green,
            onSecondaryContainer = colors.brown,
            background = colors.cream,
            onBackground = colors.brown,
            surface = colors.card,
            onSurface = colors.brown,
            surfaceVariant = colors.alternate,
            onSurfaceVariant = colors.brown,
            outline = colors.beige,
        ),
        content = content,
    )
}
