package com.example.remindrx.ui.medicines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.model.DoseLog
import com.example.remindrx.data.repository.MedicineRepository
import com.example.remindrx.ui.components.CardWithShadow
import com.example.remindrx.viewmodel.MedicineViewModel
import com.example.remindrx.viewmodel.MedicineViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    medId: Long,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: MedicineViewModel = viewModel(
        factory = MedicineViewModelFactory(
            MedicineRepository(
                AppDatabase.getDatabase(context).medicineDao(),
                AppDatabase.getDatabase(context).scheduleDao(),
                AppDatabase.getDatabase(context).doseLogDao()
            )
        )
    )

    LaunchedEffect(medId) {
        viewModel.loadMedicine(medId)
    }

    val medicine by viewModel.selectedMedicine.collectAsState()
    val doseLogs by viewModel.doseLogs.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(medicine?.brandName ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cancel))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.logDose(medId, "taken")
                },
                containerColor = MaterialTheme.colorScheme.tertiary
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.log_dose))
            }
        }
    ) { padding ->
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text(stringResource(R.string.delete_medicine)) },
                text = { Text("Are you sure you want to delete this medicine?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteMedicine(medId, context)
                            showDeleteDialog = false
                            onBack()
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
        if (medicine != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                medicine?.let { med ->
                    item {
                        // Medicine Image - Top Section
                        CardWithShadow {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                                MaterialTheme.colorScheme.surface
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (med.imagePath != null) {
                                    AsyncImage(
                                        model = java.io.File(med.imagePath!!),
                                        contentDescription = med.brandName,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = null,
                                        modifier = Modifier.size(120.dp),
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        // Medicine Info
                        CardWithShadow {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    med.brandName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                med.genericName?.let { genericName ->
                                    Text(
                                        genericName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Divider()
                                InfoRow(
                                    icon = Icons.Default.Info,
                                    label = "Strength",
                                    value = "${med.strength} ${med.form}"
                                )
                                if (med.instructions != null) {
                                    InfoRow(
                                        icon = Icons.Default.Info,
                                        label = stringResource(R.string.instructions),
                                        value = med.instructions!!
                                    )
                                }
                                if (med.notes != null) {
                                    InfoRow(
                                        icon = Icons.Default.Info,
                                        label = stringResource(R.string.notes),
                                        value = med.notes!!
                                    )
                                }
                            }
                        }
                    }

                    item {
                        // Quick Actions
                        CardWithShadow {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.logDose(medId, "taken") },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.tertiary
                                        )
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(stringResource(R.string.taken))
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.logDose(medId, "skipped") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Close, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(stringResource(R.string.skipped))
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showDeleteDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(Icons.Default.Delete, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.delete_medicine))
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            "Dose History",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (doseLogs.isEmpty()) {
                        item {
                            CardWithShadow {
                                Text(
                                    "No dose logs yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(doseLogs) { log ->
                            DoseLogCard(log = log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun DoseLogCard(log: DoseLog) {
    CardWithShadow {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(log.timestamp)),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(log.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilterChip(
                selected = false,
                onClick = { },
                label = { Text(log.status.capitalize()) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = if (log.status == "taken") {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                )
            )
        }
    }
}

