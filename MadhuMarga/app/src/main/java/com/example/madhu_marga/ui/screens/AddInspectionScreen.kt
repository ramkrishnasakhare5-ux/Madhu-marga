package com.example.madhu_marga.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.madhu_marga.data.db.Inspection
import com.example.madhu_marga.ui.components.HoneyTopBar
import com.example.madhu_marga.ui.components.SectionHeader
import com.example.madhu_marga.ui.theme.*
import com.example.madhu_marga.viewmodel.MadhuMargaViewModel

@Composable
fun AddInspectionScreen(
    hiveId: Int,
    viewModel: MadhuMargaViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val hives by viewModel.allHives.collectAsState()
    val hive = hives.find { it.id == hiveId }

    var queenSeen by remember { mutableStateOf(false) }
    var pestsSeen by remember { mutableStateOf(false) }
    var mitesSeen by remember { mutableStateOf(false) }
    var activityLevel by remember { mutableStateOf("Medium") }
    var honeyStores by remember { mutableStateOf("Moderate") }
    var broodPattern by remember { mutableStateOf("Good") }
    var notes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            HoneyTopBar(
                title = "📋 Log Inspection",
                subtitle = hive?.hiveId ?: "Hive #$hiveId",
                onBack = onBack
            )
        },
        containerColor = HoneyPale
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Queen & Pest Checklist
            SectionHeader("☑️ Hive Checklist")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CheckRow(label = "👑 Queen seen?", checked = queenSeen, onCheckedChange = { queenSeen = it })
                    HorizontalDivider(color = HoneyLight)
                    CheckRow(label = "🐛 Pests seen? (Beetles/Wax Moth)", checked = pestsSeen, onCheckedChange = { pestsSeen = it })
                    HorizontalDivider(color = HoneyLight)
                    CheckRow(label = "🦠 Varroa mites seen?", checked = mitesSeen, onCheckedChange = { mitesSeen = it })
                }
            }

            // Activity Level
            SectionHeader("🐝 Bee Activity Level")
            SegmentedSelector(
                options = listOf("Low", "Medium", "High"),
                selected = activityLevel,
                onSelect = { activityLevel = it },
                colors = mapOf("Low" to AlertRed, "Medium" to AlertOrange, "High" to AlertGreen)
            )

            // Honey Stores
            SectionHeader("🍯 Honey Stores")
            SegmentedSelector(
                options = listOf("Low", "Moderate", "Good"),
                selected = honeyStores,
                onSelect = { honeyStores = it },
                colors = mapOf("Low" to AlertRed, "Moderate" to AlertOrange, "Good" to AlertGreen)
            )

            // Brood Pattern
            SectionHeader("🥚 Brood Pattern")
            SegmentedSelector(
                options = listOf("None", "Spotty", "Good"),
                selected = broodPattern,
                onSelect = { broodPattern = it },
                colors = mapOf("None" to AlertRed, "Spotty" to AlertOrange, "Good" to AlertGreen)
            )

            // Notes
            SectionHeader("📝 Notes")
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Additional observations...") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                shape = RoundedCornerShape(12.dp)
            )

            // Warning for low activity
            if (activityLevel == "Low") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🚨", modifier = Modifier.padding(end = 10.dp))
                        Column {
                            Text("Intervention Alert Will Be Generated",
                                fontWeight = FontWeight.Bold, color = AlertRed,
                                style = MaterialTheme.typography.bodyMedium)
                            Text("Low activity detected — you'll receive actionable guidance after saving.",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }

            // Save Button
            Button(
                onClick = {
                    val inspection = Inspection(
                        hiveDbId = hiveId,
                        queenSeen = queenSeen,
                        pestsSeen = pestsSeen,
                        activityLevel = activityLevel,
                        honeyStores = honeyStores,
                        broodPattern = broodPattern,
                        mitesSeen = mitesSeen,
                        notes = notes.trim()
                    )
                    viewModel.insertInspection(inspection)
                    onSaved()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("💾 Save Inspection", fontWeight = FontWeight.Bold, color = BeeBlack)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun CheckRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary,
            modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = BeeBlack,
                checkedTrackColor = HoneyAmber
            )
        )
    }
}

@Composable
fun SegmentedSelector(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    colors: Map<String, androidx.compose.ui.graphics.Color> = emptyMap()
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = HoneyLight),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val color = colors[option] ?: HoneyAmber
                Button(
                    onClick = { onSelect(option) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) color else androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = if (isSelected) androidx.compose.ui.graphics.Color.White else TextSecondary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = if (isSelected) 2.dp else 0.dp
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(option, style = MaterialTheme.typography.bodySmall, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}
