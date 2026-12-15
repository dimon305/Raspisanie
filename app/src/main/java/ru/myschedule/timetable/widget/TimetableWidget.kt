package ru.myschedule.timetable.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ru.myschedule.timetable.MainActivity
import ru.myschedule.timetable.data.ScheduleRepository
import ru.myschedule.timetable.data.ScheduleState
import ru.myschedule.timetable.logic.DayUi
import ru.myschedule.timetable.logic.LessonRow
import ru.myschedule.timetable.logic.buildDayUi
import ru.myschedule.timetable.ui.theme.DesignStyles
import ru.myschedule.timetable.ui.theme.SchedulePalette
import ru.myschedule.timetable.ui.theme.paletteFor
import java.time.LocalDate
import java.time.LocalTime

class TimetableWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(DpSize(160.dp,100.dp),DpSize(240.dp,170.dp),DpSize(320.dp,240.dp)))
    override suspend fun provideGlance(context:Context,id:GlanceId) {
        val state=ScheduleRepository(context).stateOnce()
        val ui=buildDayUi(state,LocalDate.now(),LocalTime.now())
        val p=paletteFor(state.design)
        provideContent {
            val size=LocalSize.current
            val compact=when(state.widgetSize){ScheduleState.SIZE_COMPACT->true;ScheduleState.SIZE_EXPANDED->false;else->size.width<230.dp}
            Box(GlanceModifier.fillMaxSize().background(ColorProvider(p.cream)).cornerRadius(radius(state.design)).clickable(actionStartActivity<MainActivity>())) {
                when(state.design) {
                    DesignStyles.GLASS -> GlassWidget(ui,p,compact)
                    DesignStyles.PREMIUM -> PremiumWidget(ui,p,compact)
                    DesignStyles.COLORFUL -> ColorWidget(ui,p,compact)
                    else -> SoftWidget(ui,p,compact)
                }
            }
        }
    }
}
private fun radius(style:String)=when(style){DesignStyles.GLASS->26.dp;DesignStyles.PREMIUM->8.dp;DesignStyles.COLORFUL->22.dp;else->18.dp}

@Composable private fun SoftWidget(ui:DayUi,p:SchedulePalette,compact:Boolean) {
    Column(GlanceModifier.fillMaxSize().padding(11.dp)) {
        Text(ui.dayTitle,style=TextStyle(color=ColorProvider(p.brown),fontSize=14.sp,fontWeight=FontWeight.Bold))
        Text(ui.dateText,style=TextStyle(color=ColorProvider(p.beige),fontSize=9.sp))
        Spacer(GlanceModifier.height(6.dp))
        if(!ui.isSchoolDay) Empty(p) else if(compact) Focus(ui,p) else {
            Text(ui.statusLine,style=TextStyle(color=ColorProvider(p.brown),fontSize=10.sp,fontWeight=FontWeight.Medium))
            Spacer(GlanceModifier.height(5.dp)); Lines(ui,p,12.sp)
        }
    }
}
@Composable private fun GlassWidget(ui:DayUi,p:SchedulePalette,compact:Boolean) {
    Column(GlanceModifier.fillMaxSize().padding(10.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("MY DAY",style=TextStyle(color=ColorProvider(p.beige),fontSize=8.sp,fontWeight=FontWeight.Bold),modifier=GlanceModifier.defaultWeight())
            Text(ui.dateText,style=TextStyle(color=ColorProvider(p.beige),fontSize=9.sp))
        }
        Spacer(GlanceModifier.height(6.dp))
        Column(GlanceModifier.fillMaxWidth().background(ColorProvider(p.card.copy(alpha=.82f))).cornerRadius(17.dp).padding(10.dp)) {
            Text(ui.dayTitle,style=TextStyle(color=ColorProvider(p.brown),fontSize=11.sp))
            if(!ui.isSchoolDay) Text("Свободный день",style=TextStyle(color=ColorProvider(p.brown),fontSize=16.sp,fontWeight=FontWeight.Bold))
            else { val f=focusLesson(ui); Text(f.name,style=TextStyle(color=ColorProvider(p.brown),fontSize=16.sp,fontWeight=FontWeight.Bold),maxLines=2); Text(ui.statusLine,style=TextStyle(color=ColorProvider(p.beige),fontSize=9.sp)) }
        }
        if(!compact&&ui.isSchoolDay){Spacer(GlanceModifier.height(5.dp));Lines(ui,p,11.sp)}
    }
}
@Composable private fun PremiumWidget(ui:DayUi,p:SchedulePalette,compact:Boolean) {
    Column(GlanceModifier.fillMaxSize().padding(11.dp)) {
        Text("SCHEDULE / "+ui.dateText.uppercase(),style=TextStyle(color=ColorProvider(p.beige),fontSize=8.sp,fontWeight=FontWeight.Bold))
        Spacer(GlanceModifier.height(6.dp))
        Column(GlanceModifier.fillMaxWidth().background(ColorProvider(p.brown)).cornerRadius(8.dp).padding(11.dp)) {
            Text(ui.dayTitle,style=TextStyle(color=ColorProvider(p.card.copy(alpha=.7f)),fontSize=9.sp))
            if(!ui.isSchoolDay) Text("Выходной",style=TextStyle(color=ColorProvider(p.card),fontSize=16.sp,fontWeight=FontWeight.Bold))
            else {val f=focusLesson(ui);Text(f.name,style=TextStyle(color=ColorProvider(p.card),fontSize=15.sp,fontWeight=FontWeight.Bold),maxLines=1);Text(ui.statusLine,style=TextStyle(color=ColorProvider(p.card.copy(alpha=.75f)),fontSize=9.sp))}
        }
        if(!compact&&ui.isSchoolDay){Spacer(GlanceModifier.height(5.dp));Lines(ui,p,10.sp)}
    }
}
@Composable private fun ColorWidget(ui:DayUi,p:SchedulePalette,compact:Boolean) {
    Column(GlanceModifier.fillMaxSize().padding(10.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically){Text("✦ "+ui.dayTitle,style=colorStyle(p,13.sp),modifier=GlanceModifier.defaultWeight());Text(ui.dateText,style=TextStyle(color=ColorProvider(p.beige),fontSize=8.sp))}
        Spacer(GlanceModifier.height(6.dp))
        if(!ui.isSchoolDay) Empty(p) else if(compact) Focus(ui,p) else {
            ui.lessons.take(4).forEachIndexed{i,l->
                Row(GlanceModifier.fillMaxWidth().padding(vertical=2.dp).background(ColorProvider(if(l.isCurrent)p.green else if(i%2==0)p.alternate else p.card)).cornerRadius(10.dp).padding(horizontal=8.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
                    Text(l.number.toString().padStart(2,'0'),style=TextStyle(color=ColorProvider(p.brown),fontSize=10.sp,fontWeight=FontWeight.Bold),modifier=GlanceModifier.width(22.dp))
                    Text(l.name,style=TextStyle(color=ColorProvider(p.brown),fontSize=10.sp,fontWeight=FontWeight.Medium),modifier=GlanceModifier.defaultWeight(),maxLines=1)
                    Text(l.time.substringBefore("–"),style=TextStyle(color=ColorProvider(p.beige),fontSize=8.sp))
                }
            }
        }
    }
}
private fun colorStyle(p:SchedulePalette,size:androidx.compose.ui.unit.TextUnit)=TextStyle(color=ColorProvider(p.brown),fontSize=size,fontWeight=FontWeight.Bold)
private fun focusLesson(ui:DayUi)=ui.lessons.firstOrNull{it.isCurrent}?:ui.lessons.firstOrNull{it.isNext}?:ui.lessons.last()
@Composable private fun Focus(ui:DayUi,p:SchedulePalette) {
    val f=focusLesson(ui)
    Text(if(f.isCurrent)"СЕЙЧАС" else if(f.isNext)"ДАЛЕЕ" else "ПОСЛЕДНИЙ УРОК",style=TextStyle(color=ColorProvider(p.beige),fontSize=8.sp,fontWeight=FontWeight.Bold))
    Text(f.name,style=TextStyle(color=ColorProvider(p.brown),fontSize=16.sp,fontWeight=FontWeight.Bold),maxLines=2)
    Text(f.time,style=TextStyle(color=ColorProvider(p.beige),fontSize=10.sp))
    Spacer(GlanceModifier.height(4.dp));Text(ui.statusLine,style=TextStyle(color=ColorProvider(p.brown),fontSize=9.sp),maxLines=1)
}
@Composable private fun Lines(ui:DayUi,p:SchedulePalette,size:androidx.compose.ui.unit.TextUnit) {
    ui.lessons.take(5).forEach{l->
        Row(GlanceModifier.fillMaxWidth().padding(vertical=2.dp),verticalAlignment=Alignment.CenterVertically){
            Text(l.number.toString().padStart(2,'0'),style=TextStyle(color=ColorProvider(p.beige),fontSize=9.sp),modifier=GlanceModifier.width(20.dp))
            Text(l.name,style=TextStyle(color=ColorProvider(p.brown),fontSize=size,fontWeight=if(l.isCurrent)FontWeight.Bold else FontWeight.Normal),modifier=GlanceModifier.defaultWeight(),maxLines=1)
            Text(if(l.isCurrent)"●" else l.time.substringBefore("–"),style=TextStyle(color=ColorProvider(p.beige),fontSize=8.sp))
        }
    }
    if(ui.lessons.size>5)Text("+ ещё "+(ui.lessons.size-5),style=TextStyle(color=ColorProvider(p.beige),fontSize=8.sp))
}
@Composable private fun Empty(p:SchedulePalette){Box(GlanceModifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Сегодня уроков нет",style=TextStyle(color=ColorProvider(p.brown),fontSize=13.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center))}}
