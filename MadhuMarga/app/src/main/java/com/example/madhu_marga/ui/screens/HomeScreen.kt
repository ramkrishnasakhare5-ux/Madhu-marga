package com.example.madhu_marga.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.madhu_marga.data.FloraCalendar
import com.example.madhu_marga.data.HiveDecisionEngine
import com.example.madhu_marga.data.Severity
import com.example.madhu_marga.ui.components.*
import com.example.madhu_marga.ui.theme.*
import com.example.madhu_marga.viewmodel.MadhuMargaViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: MadhuMargaViewModel,
    onNavigateToHives: () -> Unit,
    onNavigateToHarvest: () -> Unit,
    onNavigateToFlora: () -> Unit,
    onNavigateToHiveDetail: (Int) -> Unit
) {
    val hives by viewModel.allHives.collectAsState()
    val harvests by viewModel.allHarvests.collectAsState()
    val inspections by viewModel.allInspections.collectAsState()
    val flora = FloraCalendar.getCurrentMonthFlora()
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val totalHarvestThisYear by produceState(0.0, harvests) {
        value = viewModel.getYearlyHarvest(currentYear)
    }

    // Count critical alerts from latest inspections
    val criticalAlerts = inspections
        .groupBy { it.hiveDbId }
        .mapNotNull { (_, list) -> list.maxByOrNull { it.date } }
        .sumOf { insp ->
            HiveDecisionEngine.analyzeInspection(insp).count { it.severity == Severity.CRITICAL }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HoneyPale)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Bar
        Surface(color = HoneyAmber, shadowElevation = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Text("🐝 Madhu-Marga", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, color = BeeBlack)
                Text("Digital Beekeeper's Diary", style = MaterialTheme.typography.bodySmall,
                    color = BeeStripe)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {

            // Welcome banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = HoneyAmber),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🍯", fontSize = 48.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        val sdf = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
                        Text(sdf.format(Date()), style = MaterialTheme.typography.bodySmall, color = BeeStripe)
                        Text("Welcome, Beekeeper!", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold, color = BeeBlack)
                        Text("${hives.size} hive(s) registered", style = MaterialTheme.typography.bodySmall, color = BeeStripe)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Alert banner if critical
            if (criticalAlerts > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, AlertRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🚨", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("$criticalAlerts Critical Alert(s) Pending",
                                fontWeight = FontWeight.Bold, color = AlertRed)
                            Text("Check your hives immediately!", style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Stats row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("🏠", "Hives", "${hives.size}", HoneyAmber, Modifier.weight(1f))
                StatCard("📋", "Inspections", "${inspections.size}", HiveWood, Modifier.weight(1f))
                StatCard("🍯", "Harvest (kg)", "%.1f".format(totalHarvestThisYear), NatureGreen, Modifier.weight(1f))
            }

            Spacer(Modifier.height(20.dp))

            // Honey Flow Season Progress
            SectionHeader("🌸 Honey Flow Season")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val month = Calendar.getInstance().get(Calendar.MONTH)
                    val flowMonths = listOf(1, 2, 3, 8, 9) // Feb, Mar, Apr, Sep, Oct = peak flow
                    val isFlowSeason = month in flowMonths
                    val flowIntensity = when (flora.nectarFlow) {
                        "High" -> 0.85f; "Medium" -> 0.55f; else -> 0.25f
                    }
                    Text("Current Month: ${flora.month}", style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Nectar Flow: ${flora.nectarFlow}", style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    HoneyProgressBar(
                        label = "Honey Flow Intensity",
                        value = flowIntensity,
                        color = if (isFlowSeason) HoneyAmber else HiveWood
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (isFlowSeason) "🌼 Peak flow season! Great time to inspect & harvest."
                        else "⏳ Off-peak season. Focus on colony health.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isFlowSeason) NatureGreen else TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Quick Actions
            SectionHeader("⚡ Quick Actions")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionButton("🏠\nMy Hives", HoneyAmber, Modifier.weight(1f), onNavigateToHives)
                QuickActionButton("🍯\nHarvest", NatureGreen, Modifier.weight(1f), onNavigateToHarvest)
                QuickActionButton("🌺\nFlora", SkyBlue, Modifier.weight(1f), onNavigateToFlora)
            }

            Spacer(Modifier.height(20.dp))

            // Recent Hives
            if (hives.isNotEmpty()) {
                SectionHeader("🐝 Recent Hives")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(hives.take(5)) { hive ->
                        Card(
                            modifier = Modifier
                                .width(140.dp)
                                .clickable { onNavigateToHiveDetail(hive.id) },
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("🏠", fontSize = 28.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(hive.hiveId, fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium, color = TextPrimary,
                                    maxLines = 1)
                                Text(hive.location, style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary, maxLines = 1)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Flora tip of the day
            SectionHeader("🌿 Today's Flora Tip")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NatureGreen.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(flora.tip, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text("Blooming: ${flora.flowers.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall, color = NatureGreen)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QuickActionButton(label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 13.sp, color = color, fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}


