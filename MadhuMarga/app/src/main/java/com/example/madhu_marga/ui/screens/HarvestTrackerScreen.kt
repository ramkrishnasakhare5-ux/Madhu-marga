package com.example.madhu_marga.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madhu_marga.data.db.Harvest
import com.example.madhu_marga.ui.components.*
import com.example.madhu_marga.ui.theme.*
import com.example.madhu_marga.viewmodel.MadhuMargaViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HarvestTrackerScreen(
    viewModel: MadhuMargaViewModel,
    onBack: () -> Unit
) {
    val hives by viewModel.allHives.collectAsState()
    val allHarvests by viewModel.allHarvests.collectAsState()
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val lastYear = currentYear - 1

    val thisYearTotal by produceState(0.0, allHarvests) { value = viewModel.getYearlyHarvest(currentYear) }
    val lastYearTotal by produceState(0.0, allHarvests) { value = viewModel.getYearlyHarvest(lastYear) }

    Scaffold(
        topBar = {
            HoneyTopBar(title = "🍯 Harvest Tracker", subtitle = "Track your honey yields", onBack = onBack)
        },
        containerColor = HoneyPale
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Year-over-year stats
            item {
                SectionHeader("📈 Year-over-Year Comparison")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("📅", "$lastYear", "%.1f kg".format(lastYearTotal), HiveWood, Modifier.weight(1f))
                            StatCard("🍯", "$currentYear", "%.1f kg".format(thisYearTotal), HoneyAmber, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(14.dp))
                        val maxVal = maxOf(thisYearTotal, lastYearTotal, 1.0)
                        HoneyProgressBar("$lastYear harvest", (lastYearTotal / maxVal).toFloat(), HiveWood)
                        Spacer(Modifier.height(8.dp))
                        HoneyProgressBar("$currentYear harvest", (thisYearTotal / maxVal).toFloat(), HoneyAmber)
                        Spacer(Modifier.height(10.dp))
                        val diff = thisYearTotal - lastYearTotal
                        val (arrow, color) = if (diff >= 0) Pair("📈 +", NatureGreen) else Pair("📉 ", AlertRed)
                        Text(
                            "$arrow${"%.1f".format(diff)} kg compared to last year",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                        if (diff > 0) {
                            Text("Great improvement! Keep up the good work 🎉",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else if (diff < 0) {
                            Text("Review your colony health and nectar sources.",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }

            // Per hive breakdown
            if (hives.isNotEmpty()) {
                item { SectionHeader("🏠 Per-Hive Breakdown ($currentYear)") }
                items(hives) { hive ->
                    HiveHarvestCard(
                        hiveLabel = hive.hiveId,
                        hiveId = hive.id,
                        year = currentYear,
                        viewModel = viewModel,
                        allHarvests = allHarvests
                    )
                }
            }

            // Full harvest history
            if (allHarvests.isNotEmpty()) {
                item { SectionHeader("📋 All Harvest Records") }
                items(allHarvests, key = { it.id }) { harvest ->
                    val hiveName = hives.find { it.id == harvest.hiveDbId }?.hiveId ?: "Hive #${harvest.hiveDbId}"
                    HarvestRecordCard(harvest = harvest, hiveName = hiveName,
                        onDelete = { viewModel.deleteHarvest(harvest) })
                }
            } else {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🍯", fontSize = 48.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("No harvests logged yet", color = TextSecondary)
                            Text("Go to a hive and tap 'Log Harvest'", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun HiveHarvestCard(
    hiveLabel: String,
    hiveId: Int,
    year: Int,
    viewModel: MadhuMargaViewModel,
    allHarvests: List<Harvest>
) {
    val total by produceState(0.0, allHarvests) { value = viewModel.getHiveYearlyHarvest(hiveId, year) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🏠", fontSize = 24.sp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(hiveLabel, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text("%.2f kg this year".format(total), style = MaterialTheme.typography.bodySmall, color = HoneyDeep)
            }
            Surface(
                color = HoneyAmber.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("%.1f kg".format(total),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold, color = HoneyAmber)
            }
        }
    }
}

@Composable
fun HarvestRecordCard(harvest: Harvest, hiveName: String, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val qualityColor = when (harvest.quality) {
        "Premium" -> NatureGreen; "Standard" -> HoneyAmber; else -> HiveWood
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🍯", fontSize = 28.sp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("${harvest.quantityKg} kg", fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("$hiveName • ${sdf.format(Date(harvest.date))}",
                    style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Surface(color = qualityColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                    Text(harvest.quality,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold, color = qualityColor)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = AlertRed.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun AddHarvestScreen(
    hiveId: Int,
    viewModel: MadhuMargaViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val hives by viewModel.allHives.collectAsState()
    val hive = hives.find { it.id == hiveId }
    var quantityText by remember { mutableStateOf("") }
    var quality by remember { mutableStateOf("Standard") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            HoneyTopBar(
                title = "🍯 Log Harvest",
                subtitle = hive?.hiveId ?: "Hive #$hiveId",
                onBack = onBack
            )
        },
        containerColor = HoneyPale
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionHeader("📦 Harvest Details")

            OutlinedTextField(
                value = quantityText,
                onValueChange = { quantityText = it; error = "" },
                label = { Text("Quantity (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = error.isNotEmpty(),
                supportingText = if (error.isNotEmpty()) {{ Text(error, color = AlertRed) }} else null
            )

            SectionHeader("⭐ Honey Quality")
            SegmentedSelector(
                options = listOf("Mixed", "Standard", "Premium"),
                selected = quality,
                onSelect = { quality = it },
                colors = mapOf("Mixed" to HiveWood, "Standard" to HoneyAmber, "Premium" to NatureGreen)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    val qty = quantityText.toDoubleOrNull()
                    if (qty == null || qty <= 0) {
                        error = "Enter a valid quantity in kg"
                    } else {
                        viewModel.insertHarvest(
                            Harvest(hiveDbId = hiveId, quantityKg = qty, quality = quality, notes = notes.trim())
                        )
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NatureGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("💾 Save Harvest", fontWeight = FontWeight.Bold)
            }
        }
    }
}
