package com.example.madhu_marga.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.madhu_marga.data.db.Hive
import com.example.madhu_marga.ui.components.*
import com.example.madhu_marga.ui.theme.*
import com.example.madhu_marga.viewmodel.MadhuMargaViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HiveRegisterScreen(
    viewModel: MadhuMargaViewModel,
    onBack: () -> Unit,
    onHiveClick: (Int) -> Unit
) {
    val hives by viewModel.allHives.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            HoneyTopBar(
                title = "🏠 Hive Register",
                subtitle = "${hives.size} hive(s) registered",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = HoneyAmber,
                contentColor = BeeBlack
            ) {
                Icon(Icons.Default.Add, "Add Hive")
            }
        },
        containerColor = HoneyPale
    ) { padding ->
        if (hives.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏠", fontSize = 64.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("No hives yet!", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Tap + to register your first hive", color = TextSecondary)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(hives, key = { it.id }) { hive ->
                    HiveCard(hive = hive, onClick = { onHiveClick(hive.id) },
                        onDelete = { viewModel.deleteHive(hive) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddHiveDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { hiveId, location, notes ->
                viewModel.insertHive(Hive(hiveId = hiveId, location = location, notes = notes))
                showAddDialog = false
            }
        )
    }
}

@Composable
fun HiveCard(hive: Hive, onClick: () -> Unit, onDelete: () -> Unit) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🏠", fontSize = 36.sp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(hive.hiveId, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("📍 ${hive.location}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("Added: ${sdf.format(Date(hive.createdDate))}", style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary)
                if (hive.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(hive.notes, style = MaterialTheme.typography.bodySmall,
                        color = HoneyDeep, maxLines = 2)
                }
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(Icons.Default.Delete, "Delete", tint = AlertRed.copy(alpha = 0.6f))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Hive?") },
            text = { Text("Are you sure you want to delete hive '${hive.hiveId}'? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDeleteConfirm = false }) {
                    Text("Delete", color = AlertRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AddHiveDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var hiveId by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🏠 Register New Hive", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = hiveId,
                    onValueChange = { hiveId = it },
                    label = { Text("Hive ID (e.g., Hive-A1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (e.g., North Field)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (hiveId.isNotBlank() && location.isNotBlank()) {
                        onAdd(hiveId.trim(), location.trim(), notes.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber)
            ) { Text("Register", color = BeeBlack) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
