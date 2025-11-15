package com.example.remindrx.ui.bp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.remindrx.R
import com.example.remindrx.data.database.AppDatabase
import com.example.remindrx.data.model.BPReading
import com.example.remindrx.data.repository.BPRepository
import com.example.remindrx.ui.components.CardWithShadow
import com.example.remindrx.viewmodel.BPViewModel
import com.example.remindrx.viewmodel.BPViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBPScreen(
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: BPViewModel = viewModel(
        factory = BPViewModelFactory(
            BPRepository(
                AppDatabase.getDatabase(context).bpReadingDao()
            )
        )
    )

    var systolic by remember { mutableStateOf("") }
    var diastolic by remember { mutableStateOf("") }
    var pulse by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("sitting") }
    var note by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_bp_reading)) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cancel))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // BP Values Card
            CardWithShadow {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Blood Pressure",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                stringResource(R.string.systolic),
                                style = MaterialTheme.typography.labelMedium
                            )
                            OutlinedTextField(
                                value = systolic,
                                onValueChange = { systolic = it },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = { Icon(Icons.Default.Favorite, null) },
                                singleLine = true
                            )
                        }
                        Text(
                            "/",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                stringResource(R.string.diastolic),
                                style = MaterialTheme.typography.labelMedium
                            )
                            OutlinedTextField(
                                value = diastolic,
                                onValueChange = { diastolic = it },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    }

                    OutlinedTextField(
                        value = pulse,
                        onValueChange = { pulse = it },
                        label = { Text(stringResource(R.string.pulse)) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = { Icon(Icons.Default.Favorite, null) },
                        singleLine = true
                    )
                }
            }

            // Position Selection
            CardWithShadow {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.position),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("sitting", "standing", "lying").forEach { pos ->
                            FilterChip(
                                selected = position == pos,
                                onClick = { position = pos },
                                label = { Text(pos.capitalize()) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Notes
            CardWithShadow {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.bp_note)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    leadingIcon = { Icon(Icons.Default.Info, null) }
                )
            }

            // Save Button
            Button(
                onClick = {
                    val reading = BPReading(
                        userId = "PRIMARY_USER",
                        systolic = systolic.toIntOrNull() ?: 0,
                        diastolic = diastolic.toIntOrNull() ?: 0,
                        pulse = pulse.toIntOrNull() ?: 0,
                        timestamp = System.currentTimeMillis(),
                        position = position,
                        note = note.ifBlank { null }
                    )
                    viewModel.addBPReading(reading)
                    onSave()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                enabled = systolic.isNotBlank() && diastolic.isNotBlank()
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.save))
            }
        }
    }
}

