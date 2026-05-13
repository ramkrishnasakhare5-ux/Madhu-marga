package com.example.madhu_marga.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madhu_marga.data.HiveDecisionEngine
import com.example.madhu_marga.data.Severity
import com.example.madhu_marga.data.db.Hive
import com.example.madhu_marga.data.db.Inspection
import com.example.madhu_marga.ui.components.*
import com.example.madhu_marga.ui.theme.*
import com.example.madhu_marga.viewmodel.MadhuMargaViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HiveDetailScreen(
    hiveId: Int,
    viewModel: MadhuMargaViewModel,
    onBack: () -> Unit,
    onAddInspection: (Int) -> Unit,
    onAddHarvest: (Int) -> Unit
) {
    val hives by viewModel.allHives.collectAsState()
    val hive = hives.find { it.id == hiveId }
    val inspections by viewModel.getInspectionsForHive(hiveId).collectAsState(initial = emptyList())
    val harvests by viewModel.getHarvestsForHive(hiveId).collectAsState(initial = emptyList())
    val latestInspection = inspections.firstOrNull()
    val alerts = latestInspection?.let { HiveDecisionEngine.analyzeInspection(it) } ?: emptyList()
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val lastYear = currentYear - 1
    val thisYearHarvest by produceState(0.0, harvests) { value = viewModel.getHiveYearlyHarvest(hiveId, currentYear) }
    val lastYearHarvest by produceState(0.0, harvests) { value = viewModel.getHiveYearlyHarvest(hiveId, lastYear) }

    if (hive == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Hive not found")
        }
        return
    }

    Scaffold(
        topBar = {
            HoneyTopBar(title = "🏠 ${hive.hiveId}", subtitle = "📍 ${hive.location}", onBack = onBack)
        },
        containerColor = HoneyPale
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Action Buttons
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onAddInspection(hiveId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber)
                    ) { Text("📋 Log Inspection", color = BeeBlack) }
                    Button(
                        onClick = { onAddHarvest(hiveId) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NatureGreen)
                    ) { Text("🍯 Log Harvest", color = androidx.compose.ui.graphics.Color.White) }
                }
            }

            // Latest Status
            if (latestInspection != null) {
                item {
                    SectionHeader("📊 Latest Status")
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            Text("Last inspection: ${sdf.format(Date(latestInspection.date))}",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                StatusChip("👑 Queen", if (latestInspection.queenSeen) "Seen" else "Not Seen",
                                    if (latestInspection.queenSeen) AlertGreen else AlertRed)
                                StatusChip("🐝 Activity", latestInspection.activityLevel,
                                    when(latestInspection.activityLevel) { "High" -> AlertGreen; "Medium" -> AlertOrange; else -> AlertRed })
                                StatusChip("🍯 Honey", latestInspection.honeyStores, HoneyAmber)
                            }
                            Spacer(Modifier.height(10.dp))
                            // Honey flow progress
                            val honeyProgress = when (latestInspection.honeyStores) {
                                "Good" -> 0.85f; "Moderate" -> 0.5f; else -> 0.2f
                            }
                            HoneyProgressBar("Honey Flow Level", honeyProgress)
                            Spacer(Modifier.height(8.dp))
                            // Recommendations
                            val harvestRec = HiveDecisionEngine.getHarvestRecommendation(
                                latestInspection.honeyStores, latestInspection.activityLevel)
                            val splitRec = HiveDecisionEngine.getSplitRecommendation(
                                latestInspection.activityLevel, latestInspection.queenSeen, latestInspection.broodPattern)
                            Text(harvestRec, style = MaterialTheme.typography.bodySmall,
                                color = NatureGreen, fontWeight = FontWeight.Medium)
                            Text(splitRec, style = MaterialTheme.typography.bodySmall,
                                color = HoneyDeep, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // AI Alerts
                item {
                    SectionHeader("🤖 AI Intervention Alerts")
                }
                items(alerts) { alert ->
                    AlertCard(alert)
                }
            }

            // Year-over-year harvest comparison
            item {
                SectionHeader("📈 Harvest Comparison")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("📅", "$lastYear", "%.1f kg".format(lastYearHarvest), HiveWood, Modifier.weight(1f))
                            StatCard("🍯", "$currentYear", "%.1f kg".format(thisYearHarvest), HoneyAmber, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(12.dp))
                        if (thisYearHarvest > 0 || lastYearHarvest > 0) {
                            val maxVal = maxOf(thisYearHarvest, lastYearHarvest, 1.0)
                            HoneyProgressBar("$lastYear", (lastYearHarvest / maxVal).toFloat(), HiveWood)
                            Spacer(Modifier.height(6.dp))
                            HoneyProgressBar("$currentYear", (thisYearHarvest / maxVal).toFloat(), HoneyAmber)
                            Spacer(Modifier.height(8.dp))
                            val diff = thisYearHarvest - lastYearHarvest
                            val arrow = if (diff >= 0) "📈 +" else "📉 "
                            Text("$arrow${"%.1f".format(diff)} kg vs last year",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (diff >= 0) NatureGreen else AlertRed,
                                fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("No harvest data yet. Log your first harvest!", color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Inspection History
            if (inspections.isNotEmpty()) {
                item { SectionHeader("📋 Inspection History") }
                items(inspections.take(5)) { inspection ->
                    InspectionHistoryCard(inspection = inspection,
                        onDelete = { viewModel.deleteInspection(inspection) })
                }
            }

            // Harvest History
            if (harvests.isNotEmpty()) {
                item { SectionHeader("🍯 Harvest History") }
                items(harvests.take(5)) { harvest ->
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🍯", fontSize = 28.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${harvest.quantityKg} kg — ${harvest.quality}",
                                    fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(sdf.format(Date(harvest.date)), style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary)
                            }
                            IconButton(onClick = { viewModel.deleteHarvest(harvest) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = AlertRed.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun StatusChip(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
            Text(value, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun InspectionHistoryCard(inspection: Inspection, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("📋", fontSize = 24.sp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(sdf.format(Date(inspection.date)), fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActivityBadge(inspection.activityLevel)
                    if (inspection.queenSeen) {
                        Surface(color = NatureGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(20.dp)) {
                            Text("👑 Queen", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall, color = NatureGreen)
                        }
                    }
                    if (inspection.mitesSeen) {
                        Surface(color = AlertRed.copy(alpha = 0.15f), shape = RoundedCornerShape(20.dp)) {
                            Text("🦠 Mites", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall, color = AlertRed)
                        }
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = AlertRed.copy(alpha = 0.5f))
            }
        }
    }
}
