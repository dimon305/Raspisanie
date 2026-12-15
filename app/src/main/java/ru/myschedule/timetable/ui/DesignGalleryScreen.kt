package ru.myschedule.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.myschedule.timetable.ui.theme.*

@Composable fun DesignGalleryScreen(currentDesign:String,onBack:()->Unit,onSelectDesign:(String)->Unit){
 val p=paletteFor(currentDesign)
 Column(Modifier.fillMaxSize().background(p.cream).padding(17.dp)){
  Spacer(Modifier.height(16.dp));Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Оформление",color=p.brown,fontSize=25.sp,fontWeight=FontWeight.Bold);Text("Четыре разные компоновки",color=p.beige,fontSize=12.sp)};Text("Назад",color=p.brown,modifier=Modifier.background(p.card,RoundedCornerShape(12.dp)).clickable(onClick=onBack).padding(12.dp))}
  Spacer(Modifier.height(14.dp));LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)){
   items(DesignStyles.options){o->Surface(color=p.card,shape=RoundedCornerShape(19.dp),modifier=Modifier.fillMaxWidth().clickable{onSelectDesign(o.id)}){
    Column(Modifier.padding(14.dp)){Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(o.title,color=p.brown,fontSize=17.sp,fontWeight=FontWeight.Bold);Text(o.subtitle,color=p.beige,fontSize=11.sp)};if(currentDesign==o.id)Text("ВЫБРАН",color=p.brown,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.background(p.green,CircleShape).padding(8.dp))}
     Spacer(Modifier.height(10.dp));when(o.id){DesignStyles.GLASS->GlassCard();DesignStyles.PREMIUM->PremiumCard();DesignStyles.COLORFUL->ColorCard();else->SoftCard()}
     Spacer(Modifier.height(9.dp));Text(if(currentDesign==o.id)"Активный стиль" else "Выбрать →",color=p.brown,fontSize=12.sp,fontWeight=FontWeight.Bold)
    }
   }}
  }
 }
}
@Composable private fun SoftCard(){val p=paletteFor(DesignStyles.SOFT);Column(Modifier.fillMaxWidth().background(p.cream,RoundedCornerShape(17.dp)).padding(12.dp)){Text("СРЕДА · 17 ДЕКАБРЯ",color=p.beige,fontSize=9.sp);Text("Твой учебный день",color=p.brown,fontSize=18.sp,fontWeight=FontWeight.Bold);Text("До конца урока: 12 мин",color=p.brown,fontSize=11.sp);PreviewLine("1","Математика","09:00",p.card,p.brown);PreviewLine("2","Русский язык","09:50",p.green,p.brown)}}
@Composable private fun GlassCard(){val p=paletteFor(DesignStyles.GLASS);Row(Modifier.fillMaxWidth().background(p.cream,RoundedCornerShape(25.dp)).padding(10.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){Column(Modifier.weight(1f).background(p.card.copy(alpha=.8f),RoundedCornerShape(20.dp)).border(1.dp,p.brown.copy(alpha=.1f),RoundedCornerShape(20.dp)).padding(12.dp)){Text("SCHEDULE",color=p.beige,fontSize=8.sp);Text("Мой день",color=p.brown,fontSize=20.sp,fontWeight=FontWeight.SemiBold);Text("Математика",color=p.brown,fontSize=13.sp);Text("12 минут",color=p.beige,fontSize=10.sp)};Column(Modifier.width(90.dp).background(p.green.copy(alpha=.7f),RoundedCornerShape(18.dp)).padding(10.dp)){Text("09:00",color=p.brown);Text("09:50",color=p.beige);Text("10:40",color=p.beige);Text("11:40",color=p.beige)}}}
@Composable private fun PremiumCard(){val p=paletteFor(DesignStyles.PREMIUM);Column(Modifier.fillMaxWidth().background(p.cream,RoundedCornerShape(10.dp)).padding(13.dp)){Text("SCHEDULE / 01",color=p.beige,fontSize=9.sp);Text("Среда",color=p.brown,fontSize=24.sp,fontWeight=FontWeight.Light);Column(Modifier.fillMaxWidth().background(p.brown,RoundedCornerShape(7.dp)).padding(12.dp)){Text("ТЕКУЩИЙ УРОК",color=p.card.copy(alpha=.7f),fontSize=8.sp);Text("Математика",color=p.card,fontSize=16.sp,fontWeight=FontWeight.Medium)};Text("01  Математика                  09:00",color=p.brown,fontSize=10.sp);Text("02  Русский язык               09:50",color=p.beige,fontSize=10.sp)}}
@Composable private fun ColorCard(){val p=paletteFor(DesignStyles.COLORFUL);val cs=listOf(Color(0xFFE9B8A8),Color(0xFFC9DDBB),Color(0xFFC8D8ED));Column(Modifier.fillMaxWidth().background(p.cream,RoundedCornerShape(19.dp)).padding(10.dp)){Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){Column(Modifier.weight(1f).background(p.card,RoundedCornerShape(12.dp)).padding(9.dp)){Text("СРЕДА",color=p.beige,fontSize=9.sp);Text("17 декабря",color=p.brown,fontWeight=FontWeight.Bold)};Column(Modifier.weight(1f).background(p.green,RoundedCornerShape(12.dp)).padding(9.dp)){Text("СЕЙЧАС",color=p.beige,fontSize=9.sp);Text("12 минут",color=p.brown,fontWeight=FontWeight.Bold)}};cs.forEachIndexed{i,c->PreviewLine("0"+(i+1),listOf("Математика","Русский язык","Биология")[i],"09:00",c,p.brown)}}}
@Composable private fun PreviewLine(n:String,t:String,time:String,bg:Color,fg:Color){Row(Modifier.fillMaxWidth().padding(top=5.dp).background(bg,RoundedCornerShape(10.dp)).padding(9.dp),verticalAlignment=Alignment.CenterVertically){Text(n,color=fg,fontWeight=FontWeight.Bold);Spacer(Modifier.width(9.dp));Text(t,color=fg,fontSize=12.sp,modifier=Modifier.weight(1f));Text(time,color=fg.copy(alpha=.7f),fontSize=9.sp)}}
