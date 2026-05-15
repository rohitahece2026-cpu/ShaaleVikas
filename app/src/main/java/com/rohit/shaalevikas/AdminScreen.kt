package com.rohit.shaalevikas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(onBack: () -> Unit) {
    val db = FirebaseFirestore.getInstance()

    var needs by remember { mutableStateOf<List<Need>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Need?>(null) }

    // Live listener
    LaunchedEffect(Unit) {
        db.collection("needs")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    needs = snapshot.documents.map { doc ->
                        Need(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            costEstimate = (doc.getLong("costEstimate") ?: 0L).toInt(),
                            amountPledged = (doc.getLong("amountPledged") ?: 0L).toInt(),
                            status = doc.getString("status") ?: "active"
                        )
                    }
                }
            }
    }

    // Add Need dialog
    if (showAddDialog) {
        AddNeedDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, description, cost, status ->
                db.collection("needs").add(
                    hashMapOf(
                        "title" to title,
                        "description" to description,
                        "costEstimate" to cost,
                        "amountPledged" to 0,
                        "status" to status,
                        "createdAt" to Timestamp.now()
                    )
                )
                showAddDialog = false
            }
        )
    }

    // Delete confirmation dialog
    deleteTarget?.let { need ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Need") },
            text = { Text("Are you sure you want to delete \"${need.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    db.collection("needs").document(need.id).delete()
                    deleteTarget = null
                }) { Text("Delete", color = Color(0xFFD85A30)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Panel", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Manage school needs", fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f))
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("< Back", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F6E56),
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF1D9E75)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Need",
                    tint = Color.White)
            }
        }
    ) { innerPadding ->
        if (needs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No needs yet. Tap + to add one.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(needs) { need ->
                    AdminNeedCard(
                        need = need,
                        onDelete = { deleteTarget = need },
                        onToggleStatus = {
                            val newStatus = if (need.status == "fulfilled") "active" else "fulfilled"
                            db.collection("needs").document(need.id)
                                .update("status", newStatus)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AdminNeedCard(need: Need, onDelete: () -> Unit, onToggleStatus: () -> Unit) {
    val progress = if (need.costEstimate > 0)
        need.amountPledged.toFloat() / need.costEstimate.toFloat()
    else 0f

    val statusColor = when (need.status) {
        "urgent"    -> Color(0xFFD85A30)
        "fulfilled" -> Color(0xFF639922)
        else        -> Color(0xFF1D9E75)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    need.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete",
                        tint = Color(0xFFD85A30))
                }
            }

            Text(
                need.description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Rs. ${need.amountPledged} / ${need.costEstimate}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("${(progress * 100).toInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = statusColor)
            }

            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = statusColor,
                trackColor = Color(0xFFE0E0E0)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Toggle fulfilled button
            OutlinedButton(
                onClick = onToggleStatus,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = statusColor)
            ) {
                Text(if (need.status == "fulfilled") "Mark as Active" else "Mark as Fulfilled")
            }
        }
    }
}

@Composable
fun AddNeedDialog(onDismiss: () -> Unit, onSave: (String, String, Int, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("active") }
    val statusOptions = listOf("active", "urgent", "fulfilled")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Need", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g. Repair leaking roof") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Describe the need...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it.filter { c -> c.isDigit() } },
                    label = { Text("Cost Estimate (Rs.)") },
                    placeholder = { Text("e.g. 15000") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                // Status selector
                Text("Status", fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    statusOptions.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = { status = option },
                            label = { Text(option.replaceFirstChar { it.uppercase() },
                                fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF1D9E75),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank() && cost.isNotBlank()) {
                        onSave(title, description, cost.toInt(), status)
                    }
                },
                enabled = title.isNotBlank() && cost.isNotBlank()
            ) {
                Text("Save", color = Color(0xFF1D9E75), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}