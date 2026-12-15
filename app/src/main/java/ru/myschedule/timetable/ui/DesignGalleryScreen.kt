package ru.myschedule.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.myschedule.timetable.ui.theme.DesignStyles
import ru.myschedule.timetable.ui.theme.SchedulePalette
import ru.myschedule.timetable.ui.theme.paletteFor

@Composable
fun DesignGalleryScreen(
    currentDesign: String,
    onBack: () -> Unit,
    onSelectDesign: (String) -> Unit,
) {
    val activePalette = paletteFor(currentDesign)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(activePalette.cream)
            .padding(horizontal = 17.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Выбери стиль", color = activePalette.brown, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Четыре варианта приложения и виджета", color = activePalette.beige, fontSize = 12.sp)
            }
            Text(
                text = "Назад",
                color = activePalette.brown,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .background(activePalette.card, RoundedCornerShape(13.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 13.dp, vertical = 10.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(DesignStyles.options) { option ->
                DesignPreviewCard(
                    id = option.id,
                    title = option.title,
                    subtitle = option.subtitle,
                    selected = currentDesign == option.id,
                    onClick = { onSelectDesign(option.id) },
                )
            }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun DesignPreviewCard(
    id: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = paletteFor(id)
    val radius = when (id) {
        DesignStyles.PREMIUM -> 13.dp
        DesignStyles.GLASS -> 25.dp
        DesignStyles.COLORFUL -> 21.dp
        else -> 19.dp
    }
    val borderColor = if (id == DesignStyles.GLASS) p.brown.copy(alpha = 0.14f) else p.green

    Surface(
        shape = RoundedCornerShape(25.dp),
        color = p.card,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = p.brown, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = p.beige, fontSize = 11.sp)
                }
                if (selected) {
                    Text(
                        "Выбран",
                        color = p.brown,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(p.green, RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(Modifier.height(11.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(p.cream, RoundedCornerShape(radius))
                        .padding(10.dp),
                ) {
                    Text("СРЕДА · СЕГОДНЯ", color = p.beige, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Математика", color = p.brown, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("09:00 — 09:40", color = p.beige, fontSize = 10.sp)
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.green, RoundedCornerShape(if (id == DesignStyles.PREMIUM) 7.dp else 13.dp))
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(p.brown, if (id == DesignStyles.PREMIUM) RoundedCornerShape(6.dp) else CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("2", color = p.card, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(7.dp))
                        Text("ИЗО", color = p.brown, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Column(
                    modifier = Modifier
                        .width(112.dp)
                        .background(
                            if (id == DesignStyles.GLASS) p.card.copy(alpha = 0.82f) else p.cream,
                            RoundedCornerShape(radius),
                        )
                        .then(
                            if (id == DesignStyles.GLASS) Modifier.border(1.dp, borderColor, RoundedCornerShape(radius))
                            else Modifier
                        )
                        .padding(9.dp),
                ) {
                    Text("ВИДЖЕТ", color = p.beige, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Сейчас", color = p.beige, fontSize = 9.sp)
                    Text("Математика", color = p.brown, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(p.green, CircleShape),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text("До конца 12 мин", color = p.beige, fontSize = 8.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (selected) "Применить ещё раз" else "Выбрать этот стиль  →",
                color = p.brown,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(p.green, RoundedCornerShape(14.dp))
                    .clickable(onClick = onClick)
                    .padding(vertical = 11.dp),
            )
        }
    }
}
