package com.example.madhu_marga.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madhu_marga.data.FloraCalendar
import com.example.madhu_marga.ui.components.HoneyProgressBar
import com.example.madhu_marga.ui.components.HoneyTopBar
import com.example.madhu_marga.ui.components.SectionHeader
import com.example.madhu_marga.ui.theme.*
import java.util.*

@Composable
fun FloraCalendarScreen(onBack: () -> Unit) {
    val currentMonthIndex = Calendar.getInstance().get(Calendar.MONTH)
    var selectedMonth by remember { mutableStateOf(currentMonthIndex) }
    val entry = FloraCalendar.calendar[selectedMonth]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HoneyPale)
    ) {
        HoneyTopBar(title = "🌺 Flora Calendar", subtitle = "India Nectar Flow Guide", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Month selector
            item {
                SectionHeader("📅 Select Month")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(FloraCalendar.calendar) { index, monthEntry ->
                        val isSelected = index == selectedMonth
                        val isCurrent = index == currentMonthIndex
                        val flowColor = when (monthEntry.nectarFlow) {
                            "High" -> NatureGreen; "Medium" -> HoneyAmber; else -> HiveWood
                        }
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) flowColor else CardBackground
                                )
                                .border(
                                    width = if (isCurrent) 2.dp else 0.dp,
                                    color = if (isCurrent) HoneyDeep else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedMonth = index }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                monthEntry.month.take(3),
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextPrimary,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                when (monthEntry.nectarFlow) {
                                    "High" -> "🌸"; "Medium" -> "🌼"; else -> "🍃"
                                },
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // Selected month details
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.month, style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold, color = TextPrimary)
                                if (selectedMonth == currentMonthIndex) {
                                    Surface(color = HoneyAmber.copy(0.2f), shape = RoundedCornerShape(6.dp)) {
                                        Text(" Current Month ",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = HoneyDeep, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            val flowEmoji = when (entry.nectarFlow) {
                                "High" -> "🟢"; "Medium" -> "🟡"; else -> "🔴"
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(flowEmoji, fontSize = 24.sp)
                                Text(entry.nectarFlow, style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary)
                                Text("Nectar Flow", style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        val flowValue = when (entry.nectarFlow) {
                            "High" -> 0.9f; "Medium" -> 0.55f; else -> 0.2f
                        }
                        val flowColor = when (entry.nectarFlow) {
                            "High" -> NatureGreen; "Medium" -> HoneyAmber; else -> AlertRed
                        }
                        HoneyProgressBar("Nectar Flow Intensity", flowValue, flowColor)
                    }
                }
            }

            // Blooming flowers
            item {
                SectionHeader("🌸 Blooming Flowers")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        entry.flowers.forEach { flower ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🌼", fontSize = 18.sp)
                                Spacer(Modifier.width(10.dp))
                                Text(flower, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }
                }
            }

            // Beekeeper tip
            item {
                SectionHeader("💡 Beekeeper's Tip")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = HoneyAmber.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Text("🐝", fontSize = 28.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(entry.tip, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }
            }

            // Annual overview
            item {
                SectionHeader("📊 Annual Nectar Flow Overview")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FloraCalendar.calendar.forEachIndexed { index, monthEntry ->
                            val flowValue = when (monthEntry.nectarFlow) {
                                "High" -> 0.9f; "Medium" -> 0.55f; else -> 0.2f
                            }
                            val flowColor = when (monthEntry.nectarFlow) {
                                "High" -> NatureGreen; "Medium" -> HoneyAmber; else -> AlertRed
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    monthEntry.month.take(3),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (index == currentMonthIndex) HoneyDeep else TextSecondary,
                                    fontWeight = if (index == currentMonthIndex) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.width(36.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(HoneyLight)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(flowValue)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(if (index == selectedMonth) flowColor else flowColor.copy(alpha = 0.5f))
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    monthEntry.nectarFlow.take(1),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = flowColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(12.dp)
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
