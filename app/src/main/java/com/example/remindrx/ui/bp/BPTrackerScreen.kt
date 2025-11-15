package com.example.remindrx.ui.bp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.repository.BPRepository
import com.example.remindrx.ui.navigation.Screen
import com.example.remindrx.viewmodel.BPViewModel
import com.example.remindrx.viewmodel.BPViewModelFactory

@Composable
fun BPTrackerScreen(
    navController: androidx.navigation.NavHostController? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: BPViewModel = viewModel(
        factory = BPViewModelFactory(
            BPRepository(
                AppDatabase.getDatabase(context).bpReadingDao()
            )
        )
    )
    val bpReadings by viewModel.bpReadings.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController?.navigate(Screen.AddBP.route) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_bp_reading)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.bp_tracker),
                    style = MaterialTheme.typography.headlineMedium
                )
                IconButton(onClick = { navController?.navigate(Screen.BPTrendChart.route) }) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = stringResource(R.string.trend_chart),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (bpReadings.isEmpty()) {
                EmptyBPState()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bpReadings) { reading ->
                        BPReadingCard(
                            reading = reading,
                            onDelete = {
                                viewModel.deleteBPReading(reading.readingId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BPReadingCard(
    reading: com.example.remindrx.data.model.BPReading,
    onDelete: () -> Unit
) {
    val bpStatus = getBPStatus(reading.systolic, reading.diastolic)
    val statusColor = getBPStatusColor(bpStatus)
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete)) },
            text = { Text("Are you sure you want to delete this BP reading?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${reading.systolic}/${reading.diastolic}",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = bpStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = reading.position,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pulse: ${reading.pulse}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (reading.note != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = reading.note,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

fun getBPStatus(systolic: Int, diastolic: Int): String {
    return when {
        systolic < 90 || diastolic < 60 -> "Low"
        systolic < 120 && diastolic < 80 -> "Normal"
        systolic in 120..129 && diastolic < 80 -> "Elevated"
        (systolic in 130..139) && (diastolic in 80..89) -> "Hypertension Stage I"
        systolic >= 140 || diastolic >= 90 -> "Hypertension Stage II"
        systolic > 180 || diastolic > 120 -> "Hypertensive Crisis"
        else -> "Normal"
    }
}

@Composable
fun getBPStatusColor(status: String): androidx.compose.ui.graphics.Color {
    return when (status) {
        "Normal" -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Green
        "Low" -> androidx.compose.ui.graphics.Color(0xFF2196F3) // Blue
        "Elevated" -> androidx.compose.ui.graphics.Color(0xFFFF9800) // Orange
        "Hypertension Stage I" -> androidx.compose.ui.graphics.Color(0xFFFF5722) // Deep Orange
        "Hypertension Stage II" -> androidx.compose.ui.graphics.Color(0xFFF44336) // Red
        "Hypertensive Crisis" -> androidx.compose.ui.graphics.Color(0xFFD32F2F) // Dark Red
        else -> MaterialTheme.colorScheme.onSurface
    }
}

@Composable
fun EmptyBPState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.no_bp_readings),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

