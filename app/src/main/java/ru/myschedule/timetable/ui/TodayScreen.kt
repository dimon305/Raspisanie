package ru.myschedule.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.logic.*
import ru.myschedule.timetable.ui.theme.*
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Composable
fun TodayScreen(state: ScheduleState, onOpenSettings: () -> Unit, onOpenDesigns: () -> Unit) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) { while (true) { val t=LocalDateTime.now(); now=t; delay(Duration.between(t,t.plusMinutes(1).truncatedTo(ChronoUnit.MINUTES)).toMillis()+150) } }
    val ui=buildDayUi(state,now.toLocalDate(),now.toLocalTime())
    val p=paletteFor(state.design)
    when(state.design) {
        DesignStyles.GLASS -> Glass(ui,p,onOpenSettings,onOpenDesigns)
        DesignStyles.PREMIUM -> Premium(ui,p,onOpenSettings,onOpenDesigns)
        DesignStyles.COLORFUL -> Colorful(ui,p,onOpenSettings,onOpenDesigns)
        else -> Soft(ui,p,onOpenSettings,onOpenDesigns)
    }
}
@Composable private fun Actions(title:String,sub:String,p:SchedulePalette,settings:()->Unit,styles:()->Unit) {
    Row(verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title,color=p.brown,fontSize=23.sp,fontWeight=FontWeight.Bold); Text(sub,color=p.beige,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp) }
        TextButton(onClick=styles) { Text("Стили",color=p.brown) }; TextButton(onClick=settings) { Text("⚙",color=p.brown,fontSize=17.sp) }
    }
}
@Composable private fun Soft(ui:DayUi,p:SchedulePalette,settings:()->Unit,styles:()->Unit) {
    Column(Modifier.fillMaxSize().background(p.cream).padding(17.dp)) {
        Spacer(Modifier.height(8.dp)); Actions("Моё расписание","ТВОЙ УЧЕБНЫЙ ДЕНЬ",p,settings,styles); Spacer(Modifier.height(14.dp))
        Surface(color=p.green,shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) {
            Text(ui.dayTitle,color=p.brown,fontSize=21.sp,fontWeight=FontWeight.Bold); Text(ui.dateText,color=p.beige,fontSize=12.sp); Spacer(Modifier.height(10.dp)); Text(if(ui.isSchoolDay)ui.statusLine else "Сегодня уроков нет",color=p.brown,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
        } }
        Spacer(Modifier.height(12.dp))
        if(ui.isSchoolDay) LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)) { itemsIndexed(ui.lessons){i,l-> LessonTile(l,p,0); ui.breaksByPosition[i]?.let{BreakLine(it,p)} } } else Empty(ui,p)
    }
}
@Composable private fun Glass(ui:DayUi,p:SchedulePalette,settings:()->Unit,styles:()->Unit) {
    Column(Modifier.fillMaxSize().background(p.cream).padding(15.dp)) {
        Spacer(Modifier.height(8.dp)); Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)){Text("SCHEDULE",color=p.beige,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text("Мой день",color=p.brown,fontSize=28.sp,fontWeight=FontWeight.SemiBold)}
            TextButton(onClick=styles){Text("Вид",color=p.brown)};TextButton(onClick=settings){Text("•••",color=p.brown)}
        }
        Spacer(Modifier.height(14.dp))
        Surface(color=p.card.copy(alpha=.78f),shape=RoundedCornerShape(30.dp),modifier=Modifier.fillMaxWidth().border(1.dp,p.brown.copy(alpha=.1f),RoundedCornerShape(30.dp)),shadowElevation=7.dp) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically){Text(ui.dayTitle.uppercase(),color=p.beige,fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));Text(ui.dateText,color=p.beige,fontSize=12.sp)}
                Spacer(Modifier.height(17.dp)); Text(if(!ui.isSchoolDay)"Свободный день" else ui.lessons.firstOrNull{it.isCurrent}?.name ?: ui.lessons.firstOrNull{it.isNext}?.name ?: "Учебный день",color=p.brown,fontSize=25.sp,fontWeight=FontWeight.SemiBold)
                Text(if(ui.isSchoolDay)ui.statusLine else "Можно отдохнуть",color=p.beige,fontSize=13.sp); Spacer(Modifier.height(15.dp)); Box(Modifier.fillMaxWidth().height(5.dp).background(p.green,CircleShape))
            }
        }
        Spacer(Modifier.height(15.dp))
        if(ui.isSchoolDay) LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)) { itemsIndexed(ui.lessons){i,l->LessonTile(l,p,1);ui.breaksByPosition[i]?.let{BreakLine(it,p)} } } else Empty(ui,p)
    }
}
@Composable private fun Premium(ui:DayUi,p:SchedulePalette,settings:()->Unit,styles:()->Unit) {
    Column(Modifier.fillMaxSize().background(p.cream).padding(horizontal=20.dp)) {
        Spacer(Modifier.height(14.dp)); Row(verticalAlignment=Alignment.CenterVertically){Text("SCHEDULE / 01",color=p.beige,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));TextButton(onClick=styles){Text("Стили",color=p.brown)};TextButton(onClick=settings){Text("Настройки",color=p.brown)}}
        Spacer(Modifier.height(18.dp));Text(ui.dayTitle,color=p.brown,fontSize=31.sp,fontWeight=FontWeight.Light);Text(ui.dateText.uppercase(),color=p.beige,fontSize=11.sp,letterSpacing=2.sp)
        Spacer(Modifier.height(18.dp))
        Surface(color=p.brown,shape=RoundedCornerShape(10.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp)){
            Text("ТЕКУЩИЙ СТАТУС",color=p.card.copy(alpha=.7f),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
            Text(if(!ui.isSchoolDay)"Выходной" else ui.lessons.firstOrNull{it.isCurrent}?.name ?: ui.lessons.firstOrNull{it.isNext}?.name ?: "Занятия завершены",color=p.card,fontSize=23.sp,fontWeight=FontWeight.Medium)
            Text(if(ui.isSchoolDay)ui.statusLine else "В расписании нет уроков",color=p.card.copy(alpha=.75f),fontSize=12.sp)
        }}
        Spacer(Modifier.height(20.dp));Text("ПЛАН ДНЯ  ·  "+ui.lessons.size+" УРОКОВ",color=p.brown,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
        if(ui.isSchoolDay) LazyColumn(Modifier.weight(1f)){itemsIndexed(ui.lessons){i,l->LessonTile(l,p,2);ui.breaksByPosition[i]?.let{BreakLine(it,p)};if(i!=ui.lessons.lastIndex)HorizontalDivider(color=p.beige.copy(alpha=.2f))}} else Empty(ui,p)
    }
}
@Composable private fun Colorful(ui:DayUi,p:SchedulePalette,settings:()->Unit,styles:()->Unit) {
    val colors=listOf(Color(0xFFE9B8A8),Color(0xFFC9DDBB),Color(0xFFC8D8ED),Color(0xFFE8D59D),Color(0xFFD8C5E8),Color(0xFFBFDCD6))
    Column(Modifier.fillMaxSize().background(p.cream).padding(15.dp)){
        Spacer(Modifier.height(8.dp));Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("ПРИВЕТ!",color=p.beige,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text("Твой план ✦",color=p.brown,fontSize=26.sp,fontWeight=FontWeight.ExtraBold)};TextButton(onClick=styles){Text("Темы",color=p.brown)};TextButton(onClick=settings){Text("⚙",color=p.brown)}}
        Spacer(Modifier.height(12.dp));Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Surface(color=p.card,shape=RoundedCornerShape(15.dp),modifier=Modifier.weight(1f)){Column(Modifier.padding(12.dp)){Text(ui.dayTitle.take(3).uppercase(),color=p.beige,fontSize=10.sp,fontWeight=FontWeight.Bold);Text(ui.dateText,color=p.brown,fontSize=15.sp,fontWeight=FontWeight.Bold)}}
            Surface(color=p.green,shape=RoundedCornerShape(15.dp),modifier=Modifier.weight(1f)){Column(Modifier.padding(12.dp)){Text("СЕЙЧАС",color=p.beige,fontSize=9.sp,fontWeight=FontWeight.Bold);Text(if(ui.isSchoolDay)ui.statusLine else "Отдых",color=p.brown,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=2)}}
        }
        Spacer(Modifier.height(13.dp))
        if(ui.isSchoolDay) LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){itemsIndexed(ui.lessons){i,l->
            Surface(color=if(l.isCurrent)p.green else colors[i%colors.size],shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()){Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically){
                Text((i+1).toString().padStart(2,'0'),color=p.brown,fontSize=18.sp,fontWeight=FontWeight.ExtraBold,modifier=Modifier.width(34.dp))
                Column(Modifier.weight(1f)){Text(l.name,color=p.brown,fontSize=14.sp,fontWeight=FontWeight.Bold);Text(l.time,color=p.brown.copy(alpha=.65f),fontSize=11.sp)}
                StateTag(l,p)
            }}
            ui.breaksByPosition[i]?.let{BreakLine(it,p)}
        }} else Empty(ui,p)
    }
}
@Composable private fun LessonTile(l:LessonRow,p:SchedulePalette,kind:Int){
    val shape=when(kind){1->RoundedCornerShape(22.dp);2->RoundedCornerShape(4.dp);else->RoundedCornerShape(16.dp)}
    val bg=if(l.isCurrent)p.green else p.card
    Surface(color=bg,shape=shape,modifier=Modifier.fillMaxWidth().then(if(kind==1)Modifier.border(1.dp,p.brown.copy(alpha=.08f),shape) else Modifier)){
        Row(Modifier.padding(horizontal=13.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically){
            if(kind==1) Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.width(48.dp)){Text(l.time.substringBefore("–"),color=p.brown,fontSize=12.sp,fontWeight=FontWeight.SemiBold);Text(l.time.substringAfter("–"),color=p.beige,fontSize=10.sp)}
            else Text(l.number.toString().padStart(2,'0'),color=p.beige,fontSize=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.width(34.dp))
            Column(Modifier.weight(1f)){Text(l.name,color=p.brown,fontSize=14.sp,fontWeight=if(l.isCurrent)FontWeight.Bold else FontWeight.Medium);if(kind!=1)Text(l.time,color=p.beige,fontSize=11.sp)}
            StateTag(l,p)
        }
    }
}
@Composable private fun StateTag(l:LessonRow,p:SchedulePalette){val s=when{l.isCurrent->"Сейчас";l.isNext->"Далее";else->""};if(s.isNotEmpty())Surface(color=p.card.copy(alpha=.85f),shape=CircleShape){Text(s,color=p.brown,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=8.dp,vertical=5.dp))}}
@Composable private fun BreakLine(b:BreakRow,p:SchedulePalette){Text(b.label(),color=p.beige,fontSize=10.sp,modifier=Modifier.padding(start=44.dp,top=2.dp,bottom=3.dp))}
@Composable private fun Empty(ui:DayUi,p:SchedulePalette){Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Surface(color=p.card,shape=RoundedCornerShape(22.dp)){Column(Modifier.padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("—",color=p.beige,fontSize=28.sp);Text("Сегодня уроков нет",color=p.brown,fontSize=16.sp,fontWeight=FontWeight.SemiBold);Text(ui.dateText,color=p.beige,fontSize=12.sp)}}}}
